package client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * MarketplaceClient
 * Simple command-line client for testing the server
 * Requirement 4: Socket communication (client side)
 */
public class MarketplaceClient {
    
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    private boolean connected;
    
    public MarketplaceClient() {
        scanner = new Scanner(System.in);
    }
    
    /**
     * Connect to the server
     */
    public boolean connect() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            
            // Read welcome message
            String response;
            while ((response = in.readLine()) != null) {
                System.out.println(response);
                if (response.startsWith("Commands:")) {
                    break;
                }
            }
            
            return true;
            
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Main client loop
     */
    public void run() {
        if (!connect()) {
            return;
        }
        
        System.out.println("\n=== Marketplace Client ===");
        printHelp();
        
        while (connected) {
            System.out.print("\n> ");
            String command = scanner.nextLine().trim();
            
            if (command.isEmpty()) {
                continue;
            }
            
            if (command.equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }
            
            // Send command to server
            out.println(command);
            
            // Read response
            try {
                String response;
                while ((response = in.readLine()) != null) {
                    System.out.println(response);
                    
                    if (response.equals("END") || 
                        response.startsWith("SUCCESS") || 
                        response.startsWith("ERROR") ||
                        response.equals("Goodbye!")) {
                        break;
                    }
                }
                
                if (command.equalsIgnoreCase("QUIT")) {
                    connected = false;
                }
                
            } catch (IOException e) {
                System.err.println("Connection error: " + e.getMessage());
                connected = false;
            }
        }
        
        disconnect();
    }
    
    /**
     * Print help message
     */
    private void printHelp() {
        System.out.println("\nAvailable Commands:");
        System.out.println("  REGISTER <username> <email> <password> <role>");
        System.out.println("    - role can be: customer, creator, admin");
        System.out.println("    - Example: REGISTER john john@test.com pass123 customer");
        System.out.println();
        System.out.println("  LOGIN <username> <password>");
        System.out.println("    - Example: LOGIN john pass123");
        System.out.println();
        System.out.println("  PRODUCTS");
        System.out.println("    - List all available products");
        System.out.println();
        System.out.println("  PRODUCT <id>");
        System.out.println("    - Get details of a specific product");
        System.out.println();
        System.out.println("  ADD_PRODUCT <name>|<category>|<price>|<stock>");
        System.out.println("    - Add a new product (creator only)");
        System.out.println("    - Example: ADD_PRODUCT Scarf|Accessories|25.99|10");
        System.out.println();
        System.out.println("  ORDER <productId>:<quantity>,<productId>:<quantity>,...");
        System.out.println("    - Place an order");
        System.out.println("    - Example: ORDER 1:2,3:1");
        System.out.println();
        System.out.println("  MY_ORDERS");
        System.out.println("    - View your orders (customer)");
        System.out.println();
        System.out.println("  MY_PRODUCTS");
        System.out.println("    - View your products (creator)");
        System.out.println();
        System.out.println("  SALES");
        System.out.println("    - View sales report (creator/admin)");
        System.out.println();
        System.out.println("  LOGOUT");
        System.out.println("    - Logout from current session");
        System.out.println();
        System.out.println("  QUIT");
        System.out.println("    - Disconnect from server");
        System.out.println();
        System.out.println("  HELP");
        System.out.println("    - Show this help message");
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            
            System.out.println("Disconnected from server");
            
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        MarketplaceClient client = new MarketplaceClient();
        client.run();
    }
}
