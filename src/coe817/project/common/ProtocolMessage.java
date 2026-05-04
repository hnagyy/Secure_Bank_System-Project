package coe817.project.common;

import java.io.Serializable;

/**
 * Banking protocol message format for COE817 Secure Banking Project.
 * Supports registration, login, mutual auth, and secured transactions.
 */
public class ProtocolMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        // Registration and login
        REGISTER,
        REGISTER_OK,
        REGISTER_FAIL,
        LOGIN,
        LOGIN_OK,
        LOGIN_FAIL,
        // Mutual authentication (pre-shared key bootstrap)
        AUTH_CHALLENGE,      // Server -> ATM: nonce_server
        AUTH_RESPONSE,       // ATM -> Server: E(K_shared, nonce_server || nonce_client)
        AUTH_CONFIRM,        // Server -> ATM: E(K_shared, nonce_client) + MasterSecret
        // Transaction (encrypted with encKey, MAC with macKey)
        DEPOSIT,
        WITHDRAW,
        BALANCE_INQUIRY,
        TX_RESPONSE,         // Encrypted result + MAC
        ERROR
    }

    private Type type;
    private byte[] payload;
    private byte[] mac;       // For secured transaction messages
    private String username;  // When applicable

    public ProtocolMessage(Type type, byte[] payload, byte[] mac, String username) {
        this.type = type;
        this.payload = payload != null ? payload : new byte[0];
        this.mac = mac;
        this.username = username;
    }

    public ProtocolMessage(Type type, byte[] payload, String username) {
        this(type, payload, null, username);
    }

    public Type getType() { return type; }
    public byte[] getPayload() { return payload; }
    public byte[] getMac() { return mac; }
    public String getUsername() { return username; }
}
