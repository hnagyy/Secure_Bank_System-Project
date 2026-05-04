package coe817.project.server;

import coe817.project.common.*;
import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Handles one ATM client: register, login, mutual auth, and secured transactions.
 */
public class ClientSessionHandler implements Runnable {
    private final Socket socket;
    private final AccountStore accountStore;
    private final AuditLogger auditLogger;
    private final BankServerUI serverUI;

    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private byte[] kShared;
    private byte[] masterSecret;
    private SecretKey encKey;
    private SecretKey macKey;
    private byte[] nonceServer;
    private byte[] nonceClient;

    public ClientSessionHandler(Socket socket, AccountStore accountStore, AuditLogger auditLogger, BankServerUI serverUI) {
        this.socket = socket;
        this.accountStore = accountStore;
        this.auditLogger = auditLogger;
        this.serverUI = serverUI;
    }

    @Override
    public void run() {
        try (ObjectOutputStream o = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream i = new ObjectInputStream(socket.getInputStream())) {
            out = o;
            in = i;
            while (true) {
                ProtocolMessage msg = (ProtocolMessage) in.readObject();
                if (msg == null) break;
                if (!dispatch(msg)) break;
            }
        } catch (EOFException e) {
            log("Client disconnected: " + (username != null ? username : socket.getRemoteSocketAddress()));
        } catch (Exception e) {
            log("Session error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (serverUI != null) serverUI.decrementConnections();
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    private boolean dispatch(ProtocolMessage msg) throws Exception {
        switch (msg.getType()) {
            case REGISTER:
                handleRegister(msg);
                return true;

            case LOGIN:
                handleLogin(msg);
                return true;
            
                case AUTH_RESPONSE:
                handleAuthResponse(msg);
                return true;
            
                case DEPOSIT:
            case WITHDRAW:
            case BALANCE_INQUIRY:
                handleTransaction(msg);
                return true;
            default:
                return true;
        }
    }

    private void handleRegister(ProtocolMessage msg) throws Exception {
        String raw = new String(msg.getPayload(), StandardCharsets.UTF_8);
        String[] parts = raw.split("\t", 2);
        
        String user = parts[0];
        String passwordHashB64 = parts.length > 1 ? parts[1] : "";
        
        if (accountStore.register(user, passwordHashB64)) {
            send(new ProtocolMessage(ProtocolMessage.Type.REGISTER_OK, "OK".getBytes(StandardCharsets.UTF_8), null));
            log("Registered: " + user);
        } 
        else {
            send(new ProtocolMessage(ProtocolMessage.Type.REGISTER_FAIL, "Username exists".getBytes(StandardCharsets.UTF_8), null));
        }
    }

    private void handleLogin(ProtocolMessage msg) throws Exception {
        String raw = new String(msg.getPayload(), StandardCharsets.UTF_8);
        String[] parts = raw.split("\t", 2);
        username = parts[0];
        String passwordHashB64 = parts.length > 1 ? parts[1] : "";
        if (!accountStore.verifyPassword(username, passwordHashB64)) {
            send(new ProtocolMessage(ProtocolMessage.Type.LOGIN_FAIL, "Bad credentials".getBytes(StandardCharsets.UTF_8), null));
            return;
        }
        kShared = Base64.getDecoder().decode(passwordHashB64);
        if (kShared.length != 16) {
            byte[] key16 = new byte[16];
            System.arraycopy(kShared, 0, key16, 0, Math.min(16, kShared.length));
            kShared = key16;
        }
        nonceServer = CryptoUtils.generateNonce();
        send(new ProtocolMessage(ProtocolMessage.Type.AUTH_CHALLENGE, nonceServer, username));
        log("Login challenge sent for: " + username);
    }

    private void handleAuthResponse(ProtocolMessage msg) throws Exception {
        if (kShared == null || username == null) {
            send(new ProtocolMessage(ProtocolMessage.Type.LOGIN_FAIL, "No login in progress".getBytes(StandardCharsets.UTF_8), null));
            return;
        }
        SecretKey k = CryptoUtils.bytesToAESKey(kShared);
        byte[] dec = CryptoUtils.decryptAES(k, msg.getPayload());
        if (dec.length < 32) {
            send(new ProtocolMessage(ProtocolMessage.Type.LOGIN_FAIL, "Invalid auth response".getBytes(StandardCharsets.UTF_8), null));
            return;
        }
        byte[] receivedNs = new byte[16];
        System.arraycopy(dec, 0, receivedNs, 0, 16);
        if (!java.util.Arrays.equals(receivedNs, nonceServer)) {
            send(new ProtocolMessage(ProtocolMessage.Type.LOGIN_FAIL, "Nonce mismatch".getBytes(StandardCharsets.UTF_8), null));
            return;
        }
        nonceClient = new byte[16];
        System.arraycopy(dec, 16, nonceClient, 0, 16);
        masterSecret = KeyDerivation.generateMasterSecret();
        byte[] confirmPayload = new byte[16 + 32];
        System.arraycopy(nonceClient, 0, confirmPayload, 0, 16);
        System.arraycopy(masterSecret, 0, confirmPayload, 16, 32);
        byte[] encConfirm = CryptoUtils.encryptAES(k, confirmPayload);
        send(new ProtocolMessage(ProtocolMessage.Type.AUTH_CONFIRM, encConfirm, username));
        encKey = KeyDerivation.deriveEncKey(masterSecret);
        macKey = KeyDerivation.deriveMacKey(masterSecret);
        send(new ProtocolMessage(ProtocolMessage.Type.LOGIN_OK, "OK".getBytes(StandardCharsets.UTF_8), username));
        log("Authenticated: " + username);
    }

    private void handleTransaction(ProtocolMessage msg) throws Exception {
        if (encKey == null || macKey == null || username == null) {
            sendError("Not authenticated");
            return;
        }
        if (msg.getMac() == null || !CryptoUtils.verifyMAC(macKey, msg.getPayload(), msg.getMac())) {
            sendError("MAC verification failed");
            return;
        }
        byte[] plain = CryptoUtils.decryptAES(encKey, msg.getPayload());
        String body = new String(plain, StandardCharsets.UTF_8);
        ProtocolMessage.Type type = msg.getType();
        String action;
        String responsePayload;
        
        if (type == ProtocolMessage.Type.DEPOSIT) {
            double amount = Double.parseDouble(body.trim());
            if (amount <= 0) { sendError("Invalid amount"); return; }
            accountStore.deposit(username, amount);
            auditLogger.log(username, "DEPOSIT " + amount);
            action = "DEPOSIT " + amount;
            responsePayload = "OK\t" + accountStore.getBalance(username);
        } 
        else if (type == ProtocolMessage.Type.WITHDRAW) {
            double amount = Double.parseDouble(body.trim());
            if (amount <= 0) { sendError("Invalid amount"); return; }
            if (!accountStore.withdraw(username, amount)) {
                sendError("Insufficient funds or invalid amount");
                return;
            }
            auditLogger.log(username, "WITHDRAW " + amount);
            action = "WITHDRAW " + amount;
            responsePayload = "OK\t" + accountStore.getBalance(username);
        } else if (type == ProtocolMessage.Type.BALANCE_INQUIRY) {
            Double bal = accountStore.getBalance(username);
            auditLogger.log(username, "BALANCE_INQUIRY");
            action = "BALANCE_INQUIRY";
            responsePayload = "OK\t" + (bal != null ? bal : "0");
        } else {
            sendError("Unknown request");
            return;
        }
        log(action + " for " + username);
        byte[] respPlain = responsePayload.getBytes(StandardCharsets.UTF_8);
        byte[] respEnc = CryptoUtils.encryptAES(encKey, respPlain);
        byte[] respMac = CryptoUtils.computeMAC(macKey, respEnc);
        send(new ProtocolMessage(ProtocolMessage.Type.TX_RESPONSE, respEnc, respMac, username));
    }

    private void sendError(String text) throws Exception {
        send(new ProtocolMessage(ProtocolMessage.Type.ERROR, text.getBytes(StandardCharsets.UTF_8), null));
    }

    private void send(ProtocolMessage msg) throws IOException {
        out.writeObject(msg);
        out.flush();
    }

    private void log(String line) {
        if (serverUI != null) serverUI.append(line);
        System.out.println("[Session] " + line);
    }
}
