package local.fgmp;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AutomaticGainControl;
import android.media.audiofx.NoiseSuppressor;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.nio.ByteBuffer;

/**
 * Microphone helper of the H3VRMP Multiplayer mod's voice chat (0.14.0). Loaded from the mod's own folder
 * (pfp_tool.dex, beside PfpTool) with InMemoryDexClassLoader; it does nothing until called, always from the game thread.
 *
 *   call("perm")          "granted", "ask" (never asked, or asked again is allowed), "asking", "denied" (asked, refused),
 *                         "blocked" (refused for good: only the Quest's settings can allow it) or "undeclared" (the
 *                         game's APK has no RECORD_AUDIO: an older APK)
 *   call("ask")           shows Android's "allow microphone" question once (a fragment without a view gets the answer)
 *   call("start\t<rate>\t<opts>")  opens the microphone: mono 16-bit PCM at <rate>, Android's voice-call input (echo
 *                         cancelling, noise suppression and gain control where the device has them); opts "raw" = plain
 *                         microphone input. "ok\t<rate>\t<buffer bytes>\t<effects>" or "error\t<why>"
 *   call("stop")          closes the microphone
 *   call("fx")            which voice effects the device has
 *   read(ByteBuffer)      copies what was recorded since the last read into the direct buffer (never waits); the byte
 *                         count, 0 when nothing new, or a negative AudioRecord error (-100: not recording)
 */
public final class VoiceTool {
    static final String PERM = "android.permission.RECORD_AUDIO";
    static final int REQ = 0x4656;
    static AudioRecord rec;
    static AcousticEchoCanceler aec;
    static NoiseSuppressor ns;
    static AutomaticGainControl agc;
    static volatile String asked = "";        // "", "asking", "granted", "denied"

    public static String call(String cmd) {
        try {
            String[] a = cmd.split("\t");
            if (a[0].equals("perm")) return perm();
            if (a[0].equals("ask")) return ask();
            if (a[0].equals("start") && a.length >= 2) return start(Integer.parseInt(a[1]), a.length > 2 ? a[2] : "");
            if (a[0].equals("stop")) { stop(); return "ok"; }
            if (a[0].equals("fx")) return "aec=" + AcousticEchoCanceler.isAvailable() + " ns=" + NoiseSuppressor.isAvailable() + " agc=" + AutomaticGainControl.isAvailable();
            if (a[0].equals("state")) { AudioRecord r = rec; return r == null ? "off" : r.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING ? "recording" : "stopped"; }
            return "error\tunknown command";
        } catch (Throwable e) { return "error\t" + PfpTool.why(e); }
    }

    static Context context() throws Exception {
        Activity a = PfpTool.activity();
        if (a != null) return a;
        return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
    }

    static boolean granted() throws Exception { return context().checkSelfPermission(PERM) == PackageManager.PERMISSION_GRANTED; }

    static String perm() throws Exception {
        if (granted()) { asked = "granted"; return "granted"; }
        Context c = context();
        PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), PackageManager.GET_PERMISSIONS);
        boolean declared = false;
        if (pi.requestedPermissions != null) for (String p : pi.requestedPermissions) if (PERM.equals(p)) declared = true;
        if (!declared) return "undeclared";
        String s = asked;
        if (s.equals("asking")) return "asking";
        if (!s.equals("denied")) return "ask";
        // After a refusal Android lets the game ask again only while it "should show a rationale"; when that is false
        // the player chose not to be asked again (or refused twice): only the Quest's app settings can allow it now.
        Activity act = PfpTool.activity();
        return act != null && act.shouldShowRequestPermissionRationale(PERM) ? "denied" : "blocked";
    }

    static String ask() throws Exception {
        if (granted()) { asked = "granted"; return "granted"; }
        final Activity act = PfpTool.activity();
        if (act == null) return "error\tno game activity";
        asked = "asking";
        new Handler(Looper.getMainLooper()).post(() -> {
            try { act.getFragmentManager().beginTransaction().add(new Asker(), "fgmp-voice-permission").commitAllowingStateLoss(); }
            catch (Throwable e) { asked = "denied"; }
        });
        return "asking";
    }

    /** A fragment without a view: it asks for the microphone and gets the answer (the game's activity does not pass it on). */
    public static final class Asker extends Fragment {
        boolean started;

        @Override public void onCreate(Bundle saved) {
            super.onCreate(saved);
            setRetainInstance(true);
            if (started) return;
            started = true;
            try { requestPermissions(new String[] {PERM}, REQ); } catch (Throwable e) { asked = "denied"; remove(); }
        }

        @Override public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
            if (req != REQ) return;
            asked = res != null && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED ? "granted" : "denied";
            remove();
        }

        void remove() { try { getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss(); } catch (Throwable ignored) { } }
    }

    static String start(int rate, String opts) throws Exception {
        stop();
        if (!granted()) return "error\tno microphone permission";
        int min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (min <= 0) return "error\tthe microphone does not take " + rate + " Hz (" + min + ")";
        int size = Math.max(min * 2, rate * 2);                    // about a second: the game may stall while loading
        AudioRecord r = null;
        String used = "";
        int[] sources = opts.contains("raw") ? new int[] {MediaRecorder.AudioSource.MIC} : new int[] {MediaRecorder.AudioSource.VOICE_COMMUNICATION, MediaRecorder.AudioSource.MIC};
        for (int src : sources) {
            try {
                r = new AudioRecord(src, rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, size);
                if (r.getState() == AudioRecord.STATE_INITIALIZED) { used = src == MediaRecorder.AudioSource.MIC ? "mic" : "voice"; break; }
                r.release(); r = null;
            } catch (Throwable e) { if (r != null) try { r.release(); } catch (Throwable ignored) { } r = null; }
        }
        if (r == null) return "error\tthe microphone did not open";
        StringBuilder fx = new StringBuilder(used);
        int sid = r.getAudioSessionId();
        try { if (AcousticEchoCanceler.isAvailable()) { aec = AcousticEchoCanceler.create(sid); if (aec != null && aec.setEnabled(true) == 0) fx.append(" aec"); } } catch (Throwable ignored) { }
        try { if (NoiseSuppressor.isAvailable()) { ns = NoiseSuppressor.create(sid); if (ns != null && ns.setEnabled(true) == 0) fx.append(" ns"); } } catch (Throwable ignored) { }
        try { if (!opts.contains("noagc") && AutomaticGainControl.isAvailable()) { agc = AutomaticGainControl.create(sid); if (agc != null && agc.setEnabled(true) == 0) fx.append(" agc"); } } catch (Throwable ignored) { }
        try { r.startRecording(); } catch (Throwable e) { r.release(); release(); return "error\tthe microphone did not start: " + PfpTool.why(e); }
        if (r.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) { r.release(); release(); return "error\tthe microphone is in use"; }
        rec = r;
        return "ok\t" + r.getSampleRate() + "\t" + size + "\t" + fx;
    }

    static void release() {
        if (aec != null) try { aec.release(); } catch (Throwable ignored) { }
        if (ns != null) try { ns.release(); } catch (Throwable ignored) { }
        if (agc != null) try { agc.release(); } catch (Throwable ignored) { }
        aec = null; ns = null; agc = null;
    }

    static void stop() {
        AudioRecord r = rec; rec = null;
        if (r != null) { try { r.stop(); } catch (Throwable ignored) { } try { r.release(); } catch (Throwable ignored) { } }
        release();
    }

    public static int read(ByteBuffer buf) {
        AudioRecord r = rec;
        if (r == null) return -100;
        try { return r.read(buf, buf.capacity() & ~1, AudioRecord.READ_NON_BLOCKING); } catch (Throwable e) { return -101; }
    }
}
