package coe817.project.client;

import coe817.project.common.BankConfig;

/**
 * Console-only demo: connect, register, login, deposit, withdraw, balance.
 * Use for validation without GUI. Run after starting the server.
 */
public class ConsoleDemo {
    public static void main(String[] args) {
        
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : BankConfig.PORT;
        ATMClient client = new ATMClient(host, port, new ConsoleUI());
        
        if (!client.connect()) {
            System.err.println("FAIL: Could not connect to server.");
            System.exit(1);
        }
        
        if (!client.register("demoUser", "demoPass")) {
            System.err.println("FAIL: Register failed (user may exist - try login)");
        }
        
        if (!client.login("demoUser", "demoPass")) {
            System.err.println("FAIL: Login failed.");
            client.disconnect();
            System.exit(1);
        }
        String b1 = client.balance();
        System.out.println("Balance after login: " + b1);
        
        String d = client.deposit(100.0);
        System.out.println("Deposit $100: " + d);
        
        String b2 = client.balance();
        System.out.println("Balance after deposit: " + b2);
        
        String w = client.withdraw(50.0);
        System.out.println("Withdraw $50: " + w);
        
        String b3 = client.balance();
        System.out.println("Balance after withdraw: " + b3);
        client.disconnect();
        System.out.println("Demo OK.");
    }

    static class ConsoleUI implements ClientUI {
        @Override
        public void message(String text) {
            System.out.println("[UI] " + text);
        }
    }
}
