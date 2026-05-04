package coe817.project.common;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Derives encryption key and MAC key from Master Secret (project requirement).
 */
public class KeyDerivation {

    private static final String ENC_LABEL = "COE817BankEncKey1";
    private static final String MAC_LABEL = "COE817BankMacKey1";
    private static final int KEY_BYTES = 16;

    /**
     * Derive two keys from Master Secret: one for encryption, one for MAC.
     * Uses simple KDF: SHA-256(MasterSecret || label) then take first 16 bytes.
     */
    public static SecretKey deriveEncKey(byte[] masterSecret) throws Exception {
        return bytesToKey(kdf(masterSecret, ENC_LABEL));
    }

    public static SecretKey deriveMacKey(byte[] masterSecret) throws Exception {
        return bytesToKey(kdf(masterSecret, MAC_LABEL));
    }

    private static byte[] kdf(byte[] masterSecret, String label) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(masterSecret);
        md.update(label.getBytes(StandardCharsets.UTF_8));
        byte[] out = md.digest();
        byte[] key = new byte[KEY_BYTES];
        System.arraycopy(out, 0, key, 0, KEY_BYTES);
        return key;
    }

    private static SecretKey bytesToKey(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, "AES");
    }

    /** Generate a fresh Master Secret (e.g. 32 bytes). */
    public static byte[] generateMasterSecret() {
        byte[] ms = new byte[32];
        new SecureRandom().nextBytes(ms);
        return ms;
    }
}
