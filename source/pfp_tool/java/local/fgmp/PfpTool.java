package local.fgmp;

import android.app.Activity;
import android.app.Fragment;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Picture helper of the H3VRMP Multiplayer mod (0.12.0). The mod loads this from its own folder (pfp_tool.dex) with
 * InMemoryDexClassLoader when a picture is needed: nothing of it is in the APK, and it does nothing until called.
 *
 *   call("pick\t<out>\t<maxFrames>")           Android's file picker for a PNG/JPEG/GIF/WebP; the picture becomes <out>
 *   call("convert\t<src>\t<out>\t<maxFrames>") the same for an image file (a mod's icon.png)
 *
 * Both return at once and work in the background; they end by writing <out>.status: "ok\t<frames>\t<fps>",
 * "cancelled" or "error\t<why>" ("picking" / "converting" / "working\t<stage>" while busy).
 *
 * <out> is a .fgpfp: 'F' 'G' frameCount fps, then frameCount 64x64 RGB565 frames stacked upwards (frame 0 at the bottom,
 * rows bottom-up like Unity textures, 8192 bytes each, little-endian). A GIF gives up to maxFrames frames spread over
 * its length, with fps chosen to keep that length; anything else (and a GIF with maxFrames 1) gives one frame, fps 0.
 * The image is cropped to its centre square, box-averaged to 64x64 over a dark background (transparency) and
 * ordered-dithered to 16-bit colour. GIFs are decoded here (no android.graphics.Movie). Only basic Bitmap calls are
 * used, so the same code works on the Quest and in Venture (PC), whose Android classes are partial; both give the
 * same bytes. Only the sender ever decodes an image: receivers get the finished frames.
 */
public final class PfpTool {
    static final int SIZE = 64, FRAME = SIZE * SIZE * 2, MAX_BYTES = 16 << 20, REQ = 0x4650;
    static final int BACKGROUND = 0xFF1E1E24;
    static final ExecutorService work = Executors.newSingleThreadExecutor();
    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    public static String call(String cmd) {
        try {
            String[] a = cmd.split("\t");
            if (a[0].equals("ping")) return "pong\t1";
            if (a[0].equals("convert") && a.length == 4) {
                final String src = a[1], out = a[2]; final int max = Integer.parseInt(a[3]);
                status(out, "working");
                work.execute(() -> {
                    try { status(out, "working\trun"); byte[] img = readAll(new FileInputStream(new File(src))); status(out, "working\tread"); finish(out, img, max); }
                    catch (Throwable e) { status(out, "error\t" + why(e)); }
                });
                return "started";
            }
            if (a[0].equals("pick") && a.length == 3) {
                final String out = a[1]; final int max = Integer.parseInt(a[2]);
                final Activity act = activity();
                if (act == null) return "error\tno game activity";
                status(out, "picking");
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        Picker p = new Picker(); Bundle b = new Bundle(); b.putString("out", out); b.putInt("max", max); p.setArguments(b);
                        act.getFragmentManager().beginTransaction().add(p, "fgmp-pfp-pick").commitAllowingStateLoss();
                    } catch (Throwable e) { status(out, "error\t" + why(e)); }
                });
                return "started";
            }
            return "error\tunknown command";
        } catch (Throwable e) { return "error\t" + why(e); }
    }

    // The game's activity: UnityPlayer.currentActivity, through the app's class loader (this class has its own, whose
    // parent is the boot loader). Context.getClassLoader() is the APK's loader; the Application object's own class may
    // be a framework class (boot loader), so that one is not used (tested 2026-12-11).
    static Activity activity() throws Exception {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) cl = ((android.content.Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null)).getClassLoader();
        return (Activity) Class.forName("com.unity3d.player.UnityPlayer", false, cl).getField("currentActivity").get(null);
    }

    /** A fragment without a view: it starts the picker and gets its answer (the game's activity does not pass it on). */
    public static final class Picker extends Fragment {
        boolean started;

        @Override public void onCreate(Bundle saved) {
            super.onCreate(saved);
            setRetainInstance(true);
            if (started) return;
            started = true;
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"image/png", "image/jpeg", "image/gif", "image/webp"});
            try { startActivityForResult(i, REQ); } catch (Throwable e) { done("error\tno file picker: " + why(e)); }
        }

        @Override public void onActivityResult(int req, int res, Intent data) {
            if (req != REQ) return;
            final String out = getArguments().getString("out"); final int max = getArguments().getInt("max");
            if (res != Activity.RESULT_OK || data == null || data.getData() == null) { done("cancelled"); return; }
            final Uri uri = data.getData();
            final ContentResolver cr = getActivity().getContentResolver();
            status(out, "converting");
            work.execute(() -> { try (InputStream in = cr.openInputStream(uri)) { finish(out, readAll(in), max); } catch (Throwable e) { status(out, "error\t" + why(e)); } });
            remove();
        }

        void done(String s) { status(getArguments().getString("out"), s); remove(); }

        void remove() { try { getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss(); } catch (Throwable ignored) { } }
    }

    // Where the worker is, in the status file ("working<TAB>stage"): shows where a decoder stops (Venture on PC).
    static volatile String cur;
    static void stage(String s) { String o = cur; if (o != null) status(o, "working\t" + s); }

    static void finish(String out, byte[] img, int max) throws Exception {
        cur = out; byte[] fg;
        try { fg = encode(img, Math.max(1, Math.min(12, max))); stage("write"); } finally { cur = null; }
        File f = new File(out), tmp = new File(out + ".tmp");
        try (FileOutputStream o = new FileOutputStream(tmp)) { o.write(fg); }
        if (!tmp.renameTo(f)) { f.delete(); if (!tmp.renameTo(f)) { tmp.delete(); throw new IOException("could not save the picture"); } }
        status(out, "ok\t" + fg[2] + "\t" + fg[3]);
    }

    static byte[] encode(byte[] b, int max) throws IOException {
        if (b.length > 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F') {     // every GIF, also stills and icons
            int[] g = gifInfo(b);
            if (g != null && g[0] >= 1) {
                stage("gif");
                byte[] r = gifFrames(b, max, g);     // null: too big or unreadable here, then Android's decoder (first frame)
                if (r != null) return r;
            }
        }
        Bitmap bm = null;
        try {                                        // decode at 1/2^n size when the picture is big (not on Venture)
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            stage("size");
            BitmapFactory.decodeByteArray(b, 0, b.length, o);
            if (o.outWidth <= 0 || o.outHeight <= 0) throw new IOException("not a picture Android can read");
            if ((long) o.outWidth * o.outHeight > 120_000_000L) throw new IOException("picture too large");
            int s = 1;
            while (Math.min(o.outWidth, o.outHeight) / (s * 2) >= SIZE * 2) s *= 2;
            BitmapFactory.Options d = new BitmapFactory.Options();
            d.inSampleSize = s;
            stage("decode");
            bm = BitmapFactory.decodeByteArray(b, 0, b.length, d);
        } catch (LinkageError e) {
            stage("decode (plain)");
            bm = BitmapFactory.decodeByteArray(b, 0, b.length);
        }
        if (bm == null || bm.getWidth() <= 0 || bm.getHeight() <= 0) throw new IOException("could not read the picture");
        if ((long) bm.getWidth() * bm.getHeight() > 120_000_000L) { free(bm); throw new IOException("picture too large"); }
        byte[] out = header(1, 0);
        stage("frame");
        frame(of(bm), out, 0);
        free(bm);
        return out;
    }

    // Animated GIF, decoded here: android.graphics.Movie is deprecated and missing on Venture (PC), whose own GIF
    // decoding also gave wrong pixels (2026-12-11). Up to `max` frames, evenly spread over the animation's length
    // (the frame shown at each time, like a browser). Disposal 2 clears to transparent, 3 restores the frame before.
    static byte[] gifFrames(byte[] b, int max, int[] g) {
        int W = u16(b, 6), H = u16(b, 8), flags = b[10] & 255, p = 13;
        if (W <= 0 || H <= 0 || (long) W * H > 4_000_000L) return null;
        int[] gct = null;
        if ((flags & 0x80) != 0) { int m = 1 << ((flags & 7) + 1); if (p + 3 * m > b.length) return null; gct = palette(b, p, m); p += 3 * m; }
        int n = Math.min(max, g[0]), total = Math.max(1, g[1]);
        int fps = n > 1 ? Math.max(1, Math.min(15, Math.round(n * 1000f / Math.max(100, total)))) : 0;
        byte[] out = header(n, fps);
        int[] canvas = new int[W * H], saved = null;
        Pixels view = of(canvas, W, H);
        int disposal = 0, transp = -1, delay = 0, k = 0, t = 0, prevDisposal = 0, px0 = 0, py0 = 0, pw = 0, ph = 0;
        while (p < b.length && k < n) {
            int c = b[p++] & 255;
            if (c == 0x3B) break;
            if (c == 0x21) {
                if (p >= b.length) break;
                int label = b[p++] & 255;
                if (label == 0xF9 && p + 5 < b.length && (b[p] & 255) >= 4) {
                    int f = b[p + 1] & 255; disposal = (f >> 2) & 7; delay = u16(b, p + 2) * 10; transp = (f & 1) != 0 ? b[p + 4] & 255 : -1;
                }
                p = skip(b, p);
                continue;
            }
            if (c != 0x2C || p + 10 > b.length) break;
            int fx = u16(b, p), fy = u16(b, p + 2), fw = u16(b, p + 4), fh = u16(b, p + 6), ff = b[p + 8] & 255; p += 9;
            int[] pal = gct;
            if ((ff & 0x80) != 0) { int m = 1 << ((ff & 7) + 1); if (p + 3 * m >= b.length) break; pal = palette(b, p, m); p += 3 * m; }
            if ((long) fw * fh > 4_000_000L) break;
            int minCode = b[p++] & 255;
            if (prevDisposal == 2) clear(canvas, W, H, px0, py0, pw, ph);
            else if (prevDisposal == 3 && saved != null) System.arraycopy(saved, 0, canvas, 0, canvas.length);
            if (disposal == 3) { if (saved == null) saved = new int[canvas.length]; System.arraycopy(canvas, 0, saved, 0, canvas.length); }
            byte[] idx = new byte[fw * fh];
            p = lzw(b, p, minCode, idx);
            if (pal != null) draw(canvas, W, H, idx, fx, fy, fw, fh, (ff & 0x40) != 0, pal, transp);
            int d = delay < 20 ? 100 : delay;
            while (k < n && (long) k * total / n < t + d) { stage("gif frame " + k); frame(view, out, k); k++; }
            t += d;
            prevDisposal = disposal; px0 = fx; py0 = fy; pw = fw; ph = fh;
            disposal = 0; transp = -1; delay = 0;
        }
        if (k == 0) return null;
        for (; k < n; k++) frame(view, out, k);      // the data ended early: repeat the last frame
        return out;
    }

    static int u16(byte[] b, int p) { return (b[p] & 255) | ((b[p + 1] & 255) << 8); }

    static int[] palette(byte[] b, int p, int m) {
        int[] pal = new int[m];
        for (int i = 0; i < m; i++, p += 3) pal[i] = 0xFF000000 | ((b[p] & 255) << 16) | ((b[p + 1] & 255) << 8) | (b[p + 2] & 255);
        return pal;
    }

    static void clear(int[] cv, int W, int H, int x0, int y0, int w, int h) {
        for (int y = Math.max(0, y0); y < Math.min(H, y0 + h); y++)
            for (int x = Math.max(0, x0); x < Math.min(W, x0 + w); x++) cv[y * W + x] = 0;
    }

    // One frame's colour indexes onto the canvas (interlaced rows: every 8th from 0, every 8th from 4, every 4th
    // from 2, every 2nd from 1). Pixels outside the canvas and the transparent index are skipped.
    static void draw(int[] cv, int W, int H, byte[] idx, int fx, int fy, int fw, int fh, boolean interlaced, int[] pal, int transp) {
        int pass = 0, step = interlaced ? 8 : 1, y = 0;
        for (int i = 0; i < fh; i++) {
            int row = y;
            if (interlaced) {
                y += step;
                while (y >= fh && pass < 3) { pass++; y = pass == 1 ? 4 : pass == 2 ? 2 : 1; step = pass == 1 ? 8 : pass == 2 ? 4 : 2; }
            } else y++;
            int cy = fy + row;
            if (cy < 0 || cy >= H) continue;
            for (int x = 0, cx = fx; x < fw && cx < W; x++, cx++) {
                int v = idx[i * fw + x] & 255;
                if (v != transp && v < pal.length) cv[cy * W + cx] = pal[v];
            }
        }
    }

    // LZW image data (sub-blocks) into colour indexes; damaged data just stops early. Returns the position after the
    // data's sub-blocks.
    static int lzw(byte[] b, int p, int minCode, byte[] out) {
        if (minCode < 2 || minCode > 11) return skip(b, p);
        int clear = 1 << minCode, eoi = clear + 1, avail = clear + 2, size = minCode + 1, mask = (1 << size) - 1, old = -1, first = 0;
        short[] prefix = new short[4096]; byte[] suffix = new byte[4096], stack = new byte[4097];
        for (int i = 0; i < clear && i < 256; i++) suffix[i] = (byte) i;
        int bits = 0, datum = 0, left = 0, op = 0;
        boolean ended = false;
        decode:
        while (op < out.length) {
            while (bits < size) {
                if (left == 0) {
                    if (p >= b.length) { ended = true; break decode; }
                    left = b[p++] & 255;
                    if (left == 0) { ended = true; break decode; }
                }
                if (p >= b.length) { ended = true; break decode; }
                datum |= (b[p++] & 255) << bits; bits += 8; left--;
            }
            int code = datum & mask; datum >>>= size; bits -= size;
            if (code == clear) { size = minCode + 1; mask = (1 << size) - 1; avail = clear + 2; old = -1; continue; }
            if (code == eoi) break;
            if (old == -1) { if (code >= clear) break; out[op++] = suffix[code]; old = first = code; continue; }
            if (code > avail) break;
            int in = code, sp = 0;
            if (code == avail) { stack[sp++] = (byte) first; code = old; }
            while (code >= clear) {
                if (sp >= 4096) break decode;
                stack[sp++] = suffix[code]; code = prefix[code];
            }
            first = suffix[code] & 255; stack[sp++] = (byte) first;
            if (avail < 4096) {
                prefix[avail] = (short) old; suffix[avail] = (byte) first; avail++;
                if ((avail & mask) == 0 && avail < 4096) { size++; mask += avail; }
            }
            old = in;
            while (sp > 0 && op < out.length) out[op++] = stack[--sp];
        }
        if (ended) return p;
        return skip(b, Math.min(b.length, p + left));
    }

    // Where frame() reads pixels from: a decoded Bitmap, or the GIF canvas
    interface Pixels { int width(); int height(); void row(int[] row, int x0, int y, int n); }
    static Pixels of(final Bitmap bm) {
        return new Pixels() {
            public int width() { return bm.getWidth(); }
            public int height() { return bm.getHeight(); }
            public void row(int[] r, int x0, int y, int n) { rowOf(bm, r, x0, y, n); }
        };
    }
    static Pixels of(final int[] px, final int w, final int h) {
        return new Pixels() {
            public int width() { return w; }
            public int height() { return h; }
            public void row(int[] r, int x0, int y, int n) { System.arraycopy(px, y * w + x0, r, 0, n); }
        };
    }

    static void free(Bitmap bm) { try { bm.recycle(); } catch (LinkageError | RuntimeException ignored) { } }

    static byte[] header(int n, int fps) { byte[] out = new byte[4 + n * FRAME]; out[0] = 'F'; out[1] = 'G'; out[2] = (byte) n; out[3] = (byte) fps; return out; }

    // One frame: the centre square, averaged down to 64x64 (box filter, one source row at a time, so a big picture
    // needs no big buffers), over the background colour, dithered to RGB565. Only getPixels is used: no Canvas or
    // scaling calls (Venture on PC lacks some of them).
    static void frame(Pixels src, byte[] out, int k) {
        int w = src.width(), h = src.height(), side = Math.min(w, h), x0 = (w - side) / 2, y0 = (h - side) / 2;
        int bgR = (BACKGROUND >> 16) & 255, bgG = (BACKGROUND >> 8) & 255, bgB = BACKGROUND & 255;
        int[] row = new int[side], px = new int[SIZE * SIZE], sx0 = new int[SIZE + 1];
        for (int i = 0; i <= SIZE; i++) sx0[i] = (int) ((long) i * side / SIZE);
        long[] acc = new long[SIZE * 3];
        for (int oy = 0; oy < SIZE; oy++) {
            int ya = (int) ((long) oy * side / SIZE), yb = Math.max(ya + 1, (int) ((long) (oy + 1) * side / SIZE));
            java.util.Arrays.fill(acc, 0);
            for (int sy = ya; sy < yb; sy++) {
                src.row(row, x0, y0 + sy, side);
                for (int ox = 0; ox < SIZE; ox++) {
                    int xa = sx0[ox], xb = Math.max(xa + 1, sx0[ox + 1]);
                    long r = 0, gg = 0, bl = 0;
                    for (int sx = xa; sx < xb; sx++) {
                        int c = row[sx], a = c >>> 24, ia = 255 - a;
                        r += ((c >> 16) & 255) * a + bgR * ia; gg += ((c >> 8) & 255) * a + bgG * ia; bl += (c & 255) * a + bgB * ia;
                    }
                    acc[ox * 3] += r; acc[ox * 3 + 1] += gg; acc[ox * 3 + 2] += bl;
                }
            }
            for (int ox = 0; ox < SIZE; ox++) {
                int xa = sx0[ox], xb = Math.max(xa + 1, sx0[ox + 1]);
                long cnt = (long) (xb - xa) * (yb - ya) * 255;
                int r = (int) ((acc[ox * 3] + cnt / 2) / cnt), gg = (int) ((acc[ox * 3 + 1] + cnt / 2) / cnt), bl = (int) ((acc[ox * 3 + 2] + cnt / 2) / cnt);
                px[oy * SIZE + ox] = 0xFF000000 | (r << 16) | (gg << 8) | bl;
            }
        }
        int base = 4 + k * FRAME;
        for (int y = 0; y < SIZE; y++) {
            int rw = (SIZE - 1 - y) * SIZE;               // texture rows go upwards, bitmap rows downwards
            for (int x = 0; x < SIZE; x++) {
                int c = px[rw + x], t = BAYER[(y & 3) * 4 + (x & 3)];
                int r = clamp(((c >> 16) & 255) + (t >> 1) - 4), g = clamp(((c >> 8) & 255) + (t >> 2) - 2), bl = clamp((c & 255) + (t >> 1) - 4);
                int v = ((r >> 3) << 11) | ((g >> 2) << 5) | (bl >> 3), o = base + (y * SIZE + x) * 2;
                out[o] = (byte) v;
                out[o + 1] = (byte) (v >> 8);
            }
        }
    }

    // One row of pixels (ARGB). Venture (PC) has no Bitmap.getPixels, only getPixel.
    static volatile boolean noGetPixels;
    static void rowOf(Bitmap src, int[] row, int x0, int y, int n) {
        if (!noGetPixels) { try { src.getPixels(row, 0, n, x0, y, n, 1); return; } catch (NoSuchMethodError e) { noGetPixels = true; } }
        for (int i = 0; i < n; i++) row[i] = src.getPixel(x0 + i, y);
    }

    static int clamp(int v) { return v < 0 ? 0 : v > 255 ? 255 : v; }

    // {frames, total delay in ms} from the GIF's own blocks (delays under 20 ms count as 100 ms, like browsers)
    static int[] gifInfo(byte[] b) {
        if (b.length < 13) return null;
        int p = 13, flags = b[10] & 255, frames = 0, total = 0, delay = 0;
        if ((flags & 0x80) != 0) p += 3 * (1 << ((flags & 7) + 1));
        while (p < b.length) {
            int t = b[p++] & 255;
            if (t == 0x3B) break;
            if (t == 0x21) {
                if (p >= b.length) break;
                int label = b[p++] & 255;
                if (label == 0xF9 && p + 3 < b.length && (b[p] & 255) >= 4) delay = ((b[p + 2] & 255) | ((b[p + 3] & 255) << 8)) * 10;
                p = skip(b, p);
                continue;
            }
            if (t == 0x2C) {
                if (p + 9 > b.length) break;
                int f = b[p + 8] & 255;
                p += 9;
                if ((f & 0x80) != 0) p += 3 * (1 << ((f & 7) + 1));
                p++;
                p = skip(b, p);
                frames++;
                total += delay < 20 ? 100 : delay;
                delay = 0;
                continue;
            }
            break;
        }
        return new int[] {frames, total};
    }

    static int skip(byte[] b, int p) { while (p < b.length) { int n = b[p++] & 255; if (n == 0) break; p += n; } return p; }

    static byte[] readAll(InputStream in) throws IOException {
        try (InputStream i = in) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[65536];
            int k;
            while ((k = i.read(buf)) != -1) { if (b.size() + k > MAX_BYTES) throw new IOException("picture over 16 MB"); b.write(buf, 0, k); }
            return b.toByteArray();
        }
    }

    static void status(String out, String s) {
        try {
            File t = new File(out + ".status.tmp");
            try (FileOutputStream o = new FileOutputStream(t)) { o.write(s.getBytes("UTF-8")); }
            // Venture (PC) runs on Windows files: renameTo does not replace an existing file there, so the old
            // status is removed first (a reader sees no file for a moment, which means "still busy").
            File f = new File(out + ".status");
            if (!t.renameTo(f)) { f.delete(); if (!t.renameTo(f)) t.delete(); }
        } catch (Throwable ignored) { }
    }

    static String why(Throwable e) { String m = e.getMessage(); return (e.getClass().getSimpleName() + (m != null ? ": " + m : "")).replaceAll("[\\t\\r\\n]", " "); }
}
