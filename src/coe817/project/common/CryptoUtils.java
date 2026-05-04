package coe817.project.common;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

/**
 * Cryptographic utilities for COE817 Secure Banking Project.
 * AES/CBC with random IV (Lab 2 style), HMAC-SHA256 for integrity.
 */
public class CryptoUtils {

    public static final String AES = "AES";
    public static final String AES_CBC = "AES/CBC/PKCS5Padding";
    public static final String HMAC_SHA256 = "HmacSHA256";
    public static final int IV_LEN = 16;
    public static final int AES_KEY_SIZE = 128;
    public static final int MAC_LEN = 32;

    public static byte[] generateNonce() {
        byte[] nonce = new byte[16];
        new SecureRandom().nextBytes(nonce);
        return nonce;
    }

    public static SecretKey generateAESKey() throws GeneralSecurityException {
        KeyGenerator kg = KeyGenerator.getInstance(AES);
        kg.init(AES_KEY_SIZE);
        return kg.generateKey();
    }

    public static SecretKey bytesToAESKey(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, AES);
    }

    /** Encrypt with AES/CBC; returns IV || ciphertext (so receiver can decrypt). */
    public static byte[] encryptAES(SecretKey key, byte[] plaintext) throws GeneralSecurityException {
        byte[] iv = new byte[IV_LEN];
        new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance(AES_CBC);
        c.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] ct = c.doFinal(plaintext);
        return concat(iv, ct);
    }

    /** Decrypt data in format IV || ciphertext. */
    public static byte[] decryptAES(SecretKey key, byte[] ivAndCiphertext) throws GeneralSecurityException {
        byte[] iv = new byte[IV_LEN];
        byte[] ct = new byte[ivAndCiphertext.length - IV_LEN];
        
        System.arraycopy(ivAndCiphertext, 0, iv, 0, IV_LEN);
        System.arraycopy(ivAndCiphertext, IV_LEN, ct, 0, ct.length);
        
        Cipher c = Cipher.getInstance(AES_CBC);
        c.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        return c.doFinal(ct);
    }

    /** Compute HMAC-SHA256 over data with the given key. */
    public static byte[] computeMAC(SecretKey macKey, byte[] data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        mac.init(macKey);
        return mac.doFinal(data);
    }

    /** Verify MAC: compute MAC over data and compare with expected. */
    public static boolean verifyMAC(SecretKey macKey, byte[] data, byte[] expectedMac) throws GeneralSecurityException {
        if (expectedMac == null || expectedMac.length != MAC_LEN) return false;
        byte[] computed = computeMAC(macKey, data);
        return MessageDigest.isEqual(computed, expectedMac);
    }

    /** Derive a key from password for pre-shared bootstrap (e.g. SHA-256 then truncate to 16 bytes). */
    public static byte[] deriveBootstrapKey(String username, String password) throws GeneralSecurityException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update((username + "|" + password).getBytes(StandardCharsets.UTF_8));
        byte[] hash = md.digest();
        byte[] key = new byte[16];
        System.arraycopy(hash, 0, key, 0, 16);
        return key;
    }

    public static byte[] concat(byte[] a, byte[] b) {
        byte[] c = new byte[a.length + b.length];
        System.arraycopy(a, 0, c, 0, a.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }
}
