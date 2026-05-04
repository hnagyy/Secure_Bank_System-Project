package coe817.project.server;

import coe817.project.common.BankConfig;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Multithreaded bank server: one thread per ATM connection.
 */
public class BankServer {
    public static final String DATA_DIR = "data";

    public static void main(String[] args) {
        try {
            javax.swing.UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            // use default look and feel
        }
        String dataDir = args.length > 0 ? args[0] : DATA_DIR;
        try {
            AccountStore accountStore = new AccountStore(dataDir);
            AuditLogger auditLogger = new AuditLogger(dataDir);
            BankServerUI ui = new BankServerUI();
            ui.showUI();
            ui.append("Bank Server starting on port " + BankConfig.PORT + "...");
            try (ServerSocket server = new ServerSocket(BankConfig.PORT)) {
                ui.append("Listening for ATM connections.");
                while (true) {
                    Socket client = server.accept();
                    ui.incrementConnections();
                    ui.append("New ATM connected: " + client.getRemoteSocketAddress());
                    new Thread(new ClientSessionHandler(client, accountStore, auditLogger, ui)).start();
                }
            }
        } catch (Exception e) {
            System.err.println("Server failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
