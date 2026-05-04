package coe817.project.server;

import coe817.project.common.CryptoUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/**
 *
 * Encrypted audit log: each line is IV||ciphertext (AES/CBC) of "customerId\taction\ttimestamp".
 */
public class AuditLogger {
    private final Path logPath;
    private final SecretKey logKey;

    public AuditLogger(String dataDir) throws Exception {
        this.logPath = Paths.get(dataDir, "audit.log.enc");
        byte[] keyBytes = new byte[16];
        Path keyPath = Paths.get(dataDir, "audit.key");
        if (Files.exists(keyPath)) {
            keyBytes = Base64.getDecoder().decode(Files.readString(keyPath).trim());
        } else {
            new SecureRandom().nextBytes(keyBytes);
            Files.createDirectories(keyPath.getParent());
            Files.writeString(keyPath, Base64.getEncoder().encodeToString(keyBytes));
        }
        this.logKey = new SecretKeySpec(keyBytes, "AES");
    }

    public void log(String customerId, String action) throws Exception {
        String line = customerId + "\t" + action + "\t" + Instant.now().toString();
        byte[] plain = line.getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = CryptoUtils.encryptAES(logKey, plain);
        String b64 = Base64.getEncoder().encodeToString(encrypted);
        Files.createDirectories(logPath.getParent());
        Files.write(logPath, (b64 + "\n").getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
