package coe817.project.client;

import coe817.project.common.*;
import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * ATM client: connects to bank server, runs register/login/auth, then secured transactions.
 */
public class ATMClient {
    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private SecretKey encKey;
    private SecretKey macKey;
    private String username;
    private final ClientUI ui;

    public ATMClient(String host, int port, ClientUI ui) {
        this.host = host;
        this.port = port;
        this.ui = ui;
    }

    /** Connect to server. */
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            ui.message("Connection failed: " + e.getMessage());
            return false;
        }
    }

    /** Hash password to 16-byte key and Base64 for storage/transmit. */
    public static String passwordToHashBase64(String password) throws Exception {
        byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                .digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] key16 = new byte[16];
        System.arraycopy(hash, 0, key16, 0, 16);
        return Base64.getEncoder().encodeToString(key16);
    }

    public boolean register(String user, String password) {
        try {
            String hashB64 = passwordToHashBase64(password);
            String payload = user + "\t" + hashB64;
            send(new ProtocolMessage(ProtocolMessage.Type.REGISTER, payload.getBytes(StandardCharsets.UTF_8), null));
            ProtocolMessage resp = read();
            if (resp.getType() == ProtocolMessage.Type.REGISTER_OK) return true;
            ui.message("Register failed: " + new String(resp.getPayload(), StandardCharsets.UTF_8));
            return false;
        } catch (Exception e) {
            ui.message("Register error: " + e.getMessage());
            return false;
        }
    }

    public boolean login(String user, String password) {
        try {
            username = user;
            String hashB64 = passwordToHashBase64(password);
            String payload = user + "\t" + hashB64;
            send(new ProtocolMessage(ProtocolMessage.Type.LOGIN, payload.getBytes(StandardCharsets.UTF_8), null));
            ProtocolMessage resp = read();
            if (resp.getType() == ProtocolMessage.Type.LOGIN_FAIL) {
                ui.message("Login failed: " + new String(resp.getPayload(), StandardCharsets.UTF_8));
                return false;
            }
            if (resp.getType() != ProtocolMessage.Type.AUTH_CHALLENGE) {
                ui.message("Unexpected: " + resp.getType());
                return false;
            }
            byte[] nonceServer = resp.getPayload();
            byte[] key16 = Base64.getDecoder().decode(hashB64);
            if (key16.length > 16) {
                byte[] k = new byte[16];
                System.arraycopy(key16, 0, k, 0, 16);
                key16 = k;
            } else if (key16.length < 16) {
                byte[] k = new byte[16];
                System.arraycopy(key16, 0, k, 0, key16.length);
                key16 = k;
            }
            SecretKey kShared = CryptoUtils.bytesToAESKey(key16);
            byte[] nonceClient = CryptoUtils.generateNonce();
            byte[] authPayload = CryptoUtils.concat(nonceServer, nonceClient);
            byte[] encAuth = CryptoUtils.encryptAES(kShared, authPayload);
            send(new ProtocolMessage(ProtocolMessage.Type.AUTH_RESPONSE, encAuth, username));
            resp = read();
            if (resp.getType() == ProtocolMessage.Type.LOGIN_FAIL) {
                ui.message("Auth failed: " + new String(resp.getPayload(), StandardCharsets.UTF_8));
                return false;
            }
            if (resp.getType() == ProtocolMessage.Type.AUTH_CONFIRM) {
                byte[] dec = CryptoUtils.decryptAES(kShared, resp.getPayload());
                byte[] nonceBack = new byte[16];
                System.arraycopy(dec, 0, nonceBack, 0, 16);
                if (!java.util.Arrays.equals(nonceBack, nonceClient)) {
                    ui.message("Auth confirm nonce mismatch");
                    return false;
                }
                byte[] masterSecret = new byte[32];
                System.arraycopy(dec, 16, masterSecret, 0, 32);
                encKey = KeyDerivation.deriveEncKey(masterSecret);
                macKey = KeyDerivation.deriveMacKey(masterSecret);
            }
            resp = read();
            if (resp.getType() == ProtocolMessage.Type.LOGIN_OK) {
                ui.message("Logged in as " + username);
                return true;
            }
            ui.message("Login incomplete");
            return false;
        } catch (Exception e) {
            ui.message("Login error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public String deposit(double amount) {
        return securedTx(ProtocolMessage.Type.DEPOSIT, String.valueOf(amount));
    }

    public String withdraw(double amount) {
        return securedTx(ProtocolMessage.Type.WITHDRAW, String.valueOf(amount));
    }

    public String balance() {
        return securedTx(ProtocolMessage.Type.BALANCE_INQUIRY, "");
    }

    private String securedTx(ProtocolMessage.Type type, String body) {
        if (encKey == null || macKey == null) return "Not logged in.";
        try {
            byte[] plain = body.getBytes(StandardCharsets.UTF_8);
            byte[] enc = CryptoUtils.encryptAES(encKey, plain);
            byte[] mac = CryptoUtils.computeMAC(macKey, enc);
            send(new ProtocolMessage(type, enc, mac, username));
            ProtocolMessage resp = read();
            if (resp.getType() == ProtocolMessage.Type.ERROR)
                return "Error: " + new String(resp.getPayload(), StandardCharsets.UTF_8);
            if (resp.getType() != ProtocolMessage.Type.TX_RESPONSE) return "Unexpected response.";
            if (!CryptoUtils.verifyMAC(macKey, resp.getPayload(), resp.getMac())) return "MAC verification failed.";
            byte[] dec = CryptoUtils.decryptAES(encKey, resp.getPayload());
            return new String(dec, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private void send(ProtocolMessage msg) throws IOException {
        out.writeObject(msg);
        out.flush();
    }

    private ProtocolMessage read() throws IOException, ClassNotFoundException {
        return (ProtocolMessage) in.readObject();
    }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isLoggedIn() {
        return encKey != null && username != null;
    }
}
