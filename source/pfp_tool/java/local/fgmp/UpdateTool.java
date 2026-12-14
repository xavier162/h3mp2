package local.fgmp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Update helper of the H3VRMP Multiplayer mod (0.15.3). Loaded from the mod's own folder (pfp_tool.dex, beside
 * PfpTool) with InMemoryDexClassLoader; it does nothing until called, always from the game thread. Downloads run on
 * their own thread, so the game never waits for the network.
 *
 *   call("get\t<url>\t<file>\t<max bytes>")  starts downloading <url> (https:// only; file:// for tests) into <file>
 *                         (written as <file>.part, renamed when complete). "started" or "error\t<why>"
 *   call("status")        "idle", "busy\t<bytes>\t<total or -1>", "done\t<bytes>\t<sha-256 hex>" or "error\t<why>"
 *   call("cancel")        stops a download
 *   call("verify\t<public key>\t<file>")  checks a signed update file: its first line is "FGUPD1 <signature>", the
 *                         rest is the text that was signed. Key = base64 X.509 (SubjectPublicKeyInfo) EC P-256 key,
 *                         signature = base64 DER ECDSA over SHA-256. "ok\t<offset of the signed text>", "bad" or
 *                         "error\t<why>"
 */
public final class UpdateTool {
    static volatile String state = "idle";
    static volatile long got, total = -1;
    static volatile boolean stop;
    static volatile Thread worker;

    public static String call(String cmd) {
        try {
            String[] a = cmd.split("\t");
            if (a[0].equals("get") && a.length >= 4) return get(a[1], a[2], Long.parseLong(a[3]));
            if (a[0].equals("status")) { String s = state; return s.equals("busy") ? "busy\t" + got + "\t" + total : s; }
            if (a[0].equals("cancel")) { stop = true; return "ok"; }
            if (a[0].equals("verify") && a.length >= 3) return verify(a[1], a[2]);
            return "error\tunknown command";
        } catch (Throwable e) { return "error\t" + PfpTool.why(e); }
    }

    static String get(final String url, final String file, final long max) {
        Thread w = worker;
        if (w != null && w.isAlive()) return "error\ta download is already running";
        if (!url.startsWith("https://") && !url.startsWith("file:///")) return "error\tonly https:// links";
        stop = false; got = 0; total = -1; state = "busy";
        w = new Thread(new Runnable() { public void run() { state = fetch(url, file, max); } }, "fgmp-update");
        w.setDaemon(true); worker = w; w.start();
        return "started";
    }

    static String fetch(String url, String file, long max) {
        File part = new File(file + ".part"), dest = new File(file);
        try {
            URLConnection c = new URL(url).openConnection();
            c.setConnectTimeout(15000); c.setReadTimeout(20000); c.setUseCaches(false);
            c.setRequestProperty("User-Agent", "H3VRMPMultiplayer");
            c.setRequestProperty("Cache-Control", "no-cache");
            if (c instanceof HttpURLConnection) {
                HttpURLConnection h = (HttpURLConnection) c;
                h.setInstanceFollowRedirects(true);
                int code = h.getResponseCode();
                if (code != 200) return "error\tthe server answered " + code;
                // a redirect may only go to another https:// address (HttpURLConnection never switches protocol itself)
                if (!h.getURL().getProtocol().equals("https")) return "error\tredirected away from https";
            }
            long len = c.getContentLength();
            if (len > max) return "error\ttoo big (" + len + " bytes)";
            total = len;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            long n = 0;
            try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(part)) {
                byte[] b = new byte[16384];
                for (int k; (k = in.read(b)) > 0; ) {
                    if (stop) return "error\tcancelled";
                    n += k; if (n > max) return "error\ttoo big";
                    md.update(b, 0, k); out.write(b, 0, k); got = n;
                }
            }
            if (len >= 0 && n != len) return "error\tdownload cut off (" + n + " of " + len + " bytes)";
            if (dest.exists() && !dest.delete()) return "error\tcould not replace " + dest.getName();
            if (!part.renameTo(dest)) return "error\tcould not save " + dest.getName();
            StringBuilder s = new StringBuilder();
            for (byte x : md.digest()) s.append(String.format("%02x", x & 255));
            return "done\t" + n + "\t" + s;
        } catch (Throwable e) {
            return "error\t" + PfpTool.why(e);
        } finally {
            if (part.exists()) part.delete();
        }
    }

    static String verify(String key, String file) throws Exception {
        File f = new File(file);
        if (f.length() > 65536) return "error\tupdate file too big";
        byte[] all = new byte[(int) f.length()];
        try (FileInputStream in = new FileInputStream(f)) { int o = 0; for (int k; o < all.length && (k = in.read(all, o, all.length - o)) > 0; ) o += k; if (o != all.length) return "error\tshort read"; }
        int nl = -1; for (int i = 0; i < all.length && i < 512; i++) if (all[i] == '\n') { nl = i; break; }
        if (nl < 8) return "bad";
        String head = new String(all, 0, nl, "US-ASCII").trim();
        if (!head.startsWith("FGUPD1 ")) return "bad";
        byte[] sig = Base64.getDecoder().decode(head.substring(7).trim());
        PublicKey pk = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(key)));
        Signature v = Signature.getInstance("SHA256withECDSA");
        v.initVerify(pk);
        v.update(all, nl + 1, all.length - nl - 1);
        return v.verify(sig) ? "ok\t" + (nl + 1) : "bad";
    }
}
