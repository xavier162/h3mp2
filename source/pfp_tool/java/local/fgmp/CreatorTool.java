package local.fgmp;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The creator badge's keys (creator.js). Everything that touches the headset's secure storage runs on a thread of its
 * own, because that can take tens of milliseconds.
 *
 *   call("start\t<file>")  if <file> exists (two lines: base64 PKCS#8 key, base64 certificate), moves that key into
 *                          Android's key storage, where nothing can read it back out, and deletes the file. Then
 *                          looks whether this headset has the key
 *   call("state")          "wait", "yes", "no" or "error\t<why>"
 *   call("nonce")          24 random bytes, base64
 *   call("sign\t<n>\t<text>")  signs on a thread: "started"
 *   call("signed\t<n>")    "wait", "ok\t<signature>" or "error\t<why>"; an answer is given once
 *   call("verify\t<public key>\t<signature>\t<text>")  "ok", "bad" or "error\t<why>"
 */
public final class CreatorTool {
    static final String NAME = "h3vrmp.creator";
    static volatile String state = "wait";
    static final ConcurrentHashMap<String, String> signed = new ConcurrentHashMap<>();

    public static String call(String cmd) {
        try {
            final String[] a = cmd.split("\t");
            if (a[0].equals("start")) { state = "wait"; run(new Runnable() { public void run() { state = start(new File(a[1])); } }); return "started"; }
            if (a[0].equals("state")) return state;
            if (a[0].equals("nonce")) { byte[] b = new byte[24]; new SecureRandom().nextBytes(b); return Base64.getEncoder().encodeToString(b); }
            if (a[0].equals("sign") && a.length == 3) {
                if (signed.size() > 32) return "error\ttoo many";
                signed.put(a[1], "wait");
                run(new Runnable() { public void run() { signed.put(a[1], sign(a[2])); } });
                return "started";
            }
            if (a[0].equals("signed") && a.length == 2) { String r = signed.get(a[1]); if (r == null) return "error\tunknown"; if (!r.equals("wait")) signed.remove(a[1]); return r; }
            if (a[0].equals("verify") && a.length == 4) {
                PublicKey k = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(a[1])));
                Signature v = Signature.getInstance("SHA256withECDSA");
                v.initVerify(k);
                v.update(a[3].getBytes("UTF-8"));
                return v.verify(Base64.getDecoder().decode(a[2])) ? "ok" : "bad";
            }
            return "error\tunknown command";
        } catch (java.security.SignatureException | IllegalArgumentException e) { return "bad";
        } catch (Throwable e) { return "error\t" + PfpTool.why(e); }
    }

    static void run(Runnable r) { Thread t = new Thread(r, "fgmp-creator"); t.setDaemon(true); t.start(); }

    static KeyStore store() throws Exception { KeyStore s = KeyStore.getInstance("AndroidKeyStore"); s.load(null); return s; }

    static String start(File f) {
        try {
            KeyStore s = store();
            if (f.isFile() && f.length() < 8192) {
                byte[] b = new byte[(int) f.length()];
                try (FileInputStream in = new FileInputStream(f)) { int o = 0; for (int k; o < b.length && (k = in.read(b, o, b.length - o)) > 0; ) o += k; }
                String[] l = new String(b, "US-ASCII").trim().split("\\s+");
                PrivateKey k = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(l[0])));
                Certificate c = CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(Base64.getDecoder().decode(l[1])));
                s.setEntry(NAME, new KeyStore.PrivateKeyEntry(k, new Certificate[]{c}), new android.security.keystore.KeyProtection.Builder(
                        android.security.keystore.KeyProperties.PURPOSE_SIGN).setDigests(android.security.keystore.KeyProperties.DIGEST_SHA256).build());
                if (!f.delete()) return "error\tthe key file could not be deleted";
            }
            return s.containsAlias(NAME) ? "yes" : "no";
        } catch (Throwable e) { return "error\t" + PfpTool.why(e); }
    }

    static String sign(String text) {
        try {
            Signature g = Signature.getInstance("SHA256withECDSA");
            g.initSign((PrivateKey) store().getKey(NAME, null));
            g.update(text.getBytes("UTF-8"));
            return "ok\t" + Base64.getEncoder().encodeToString(g.sign());
        } catch (Throwable e) { return "error\t" + PfpTool.why(e); }
    }
}
