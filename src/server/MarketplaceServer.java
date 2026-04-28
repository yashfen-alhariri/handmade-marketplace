package server;

import database.DatabaseManager;
import models.*;
import utils.InputValidator;

import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MarketplaceServer
 * Requirement 3: Uses threads to handle multiple clients
 * Requirement 4: Uses sockets for client-server communication
 */
public class MarketplaceServer {
    
    private static final int PORT = 8080;
    private static final int MAX_CLIENTS = 10;
    
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private DatabaseManager database;
    private boolean running;
    
    public MarketplaceServer() {
        try {
            // Requirement 3: Create thread pool for handling multiple clients
            threadPool = Executors.newFixedThreadPool(MAX_CLIENTS);
            
            // Initialize database connection
            database = new DatabaseManager();
            
            System.out.println("Marketplace Server initialized");
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Start the server
     * Requirement 4: Socket communication
     */
    public void start() {
        try {
            // Create server socket
            serverSocket = new ServerSocket(PORT);
            running = true;
            
            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for client connections...");
            
            // Accept client connections in a loop
            while (running) {
                try {
                    // Accept incoming connection
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + 
                                     clientSocket.getInetAddress().getHostAddress());
                    
                    // Requirement 3: Handle each client in a separate thread
                    ServerThread clientThread = new ServerThread(clientSocket, database);
                    threadPool.execute(clientThread);
                    
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }
    
    /**
     * Stop the server
     */
    public void stop() {
        running = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            if (threadPool != null) {
                threadPool.shutdown();
            }
            
            if (database != null) {
                database.close();
            }
            
            System.out.println("Server stopped");
            
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    /**
     * Main method to run the server
     */
    public static void main(String[] args) {
        MarketplaceServer server = new MarketplaceServer();
        
        // Add shutdown hook to gracefully stop server
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.stop();
        }));
        
        // Start server
        server.start();
    }
}


/**
 * ServerThread class
 * Requirement 3: Each client connection runs in its own thread
 * Handles client requests and communicates with database
 */
class ServerThread implements Runnable {
    
    private Socket clientSocket;
    private DatabaseManager database;
    private BufferedReader in;
    private PrintWriter out;
    private User currentUser;
    
    public ServerThread(Socket socket, DatabaseManager db) {
        this.clientSocket = socket;
        this.database = db;
    }
    
    @Override
    public void run() {
        try {
            // Setup input/output streams
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            
            out.println("Welcome to Marketplace Server");
            out.println("Commands: LOGIN, REGISTER, PRODUCTS, ORDER, LOGOUT, QUIT");
            
            String command;
            boolean connected = true;
            
            // Process client commands
            while (connected && (command = in.readLine()) != null) {
                String[] parts = command.split(" ", 2);
                String action = parts[0].toUpperCase();
                
                switch (action) {
                    case "LOGIN":
                        handleLogin(parts);
                        break;
                        
                    case "REGISTER":
                        handleRegister(parts);
                        break;
                        
                    case "PRODUCTS":
                        handleProducts();
                        break;
                        
                    case "PRODUCT":
                        handleProductDetails(parts);
                        break;
                        
                    case "ADD_PRODUCT":
                        handleAddProduct(parts);
                        break;
                        
                    case "ORDER":
                        handleOrder(parts);
                        break;
                        
                    case "MY_ORDERS":
                        handleMyOrders();
                        break;
                        
                    case "MY_PRODUCTS":
                        handleMyProducts();
                        break;
                        
                    case "SALES":
                        handleSales();
                        break;
                        
                    case "LOGOUT":
                        handleLogout();
                        break;
                        
                    case "QUIT":
                        connected = false;
                        out.println("Goodbye!");
                        break;
                        
                    default:
                        out.println("ERROR: Unknown command");
                }
            }
            
        } catch (IOException e) {
            System.err.println("Client connection error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }
    
    /**
     * Handle user login
     * Format: LOGIN username password
     */
    private void handleLogin(String[] parts) {
        if (parts.length < 2) {
            out.println("ERROR: Usage: LOGIN username password");
            return;
        }
        
        String[] credentials = parts[1].split(" ");
        if (credentials.length < 2) {
            out.println("ERROR: Missing username or password");
            return;
        }
        
        String username = credentials[0];
        String password = credentials[1];
        
        // Requirement 9: Validate input
        if (!InputValidator.isValidUsername(username)) {
            out.println("ERROR: " + InputValidator.getUsernameErrorMessage());
            return;
        }
        
        try {
            // Requirement 6: Query database for authentication
            currentUser = database.authenticateUser(username, password);
            
            if (currentUser != null) {
                out.println("SUCCESS: Logged in as " + currentUser.getUsername() + 
                          " (Role: " + currentUser.getRole() + ")");
            } else {
                out.println("ERROR: Invalid username or password");
            }
            
        } catch (SQLException e) {
            out.println("ERROR: Database error: " + e.getMessage());
        }
    }
    
    /**
     * Handle user registration
     * Format: REGISTER username email password role
     */
    private void handleRegister(String[] parts) {
        if (parts.length < 2) {
            out.println("ERROR: Usage: REGISTER username email password role");
            return;
        }
        
        String[] data = parts[1].split(" ");
        if (data.length < 4) {
            out.println("ERROR: Missing registration data");
            return;
        }
        
        String username = data[0];
        String email = data[1];
        String password = data[2];
        String role = data[3];
        
        // Requirement 9: Validate all inputs
        if (!InputValidator.isValidUsername(username)) {
            out.println("ERROR: " + InputValidator.getUsernameErrorMessage());
            return;
        }
        
        if (!InputValidator.isValidEmail(email)) {
            out.println("ERROR: " + InputValidator.getEmailErrorMessage());
            return;
        }
        
        if (!InputValidator.isValidPassword(password)) {
            out.println("ERROR: " + InputValidator.getPasswordErrorMessage());
            return;
        }
        
        if (!InputValidator.isValidRole(role)) {
            out.println("ERROR: Invalid role. Use: customer, creator, or admin");
            return;
        }
        
        try {
            // Requirement 7: Insert new user into database
            User newUser = new User(username, email, password, role);
            boolean success = database.insertUser(newUser);
            
            if (success) {
                out.println("SUCCESS: Account created with ID " + newUser.getId());
            } else {
                out.println("ERROR: Failed to create account");
            }
            
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                out.println("ERROR: Username already exists");
            } else {
                out.println("ERROR: Database error: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handle product listing
     */
    private void handleProducts() {
        try {
            // Requirement 6: Query and display products
            var products = database.getAllProducts();
            
            out.println("PRODUCTS: " + products.size());
            for (Product p : products) {
                out.println(p.getId() + "|" + p.getName() + "|" + p.getCategory() + 
                          "|" + p.getPrice() + "|" + p.getStockQuantity());
            }
            out.println("END");
            
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle getting product details
     * Format: PRODUCT id
     */
    private void handleProductDetails(String[] parts) {
        if (parts.length < 2) {
            out.println("ERROR: Usage: PRODUCT id");
            return;
        }
        
        try {
            int productId = Integer.parseInt(parts[1]);
            Product product = database.getProductById(productId);
            
            if (product != null) {
                out.println("PRODUCT: " + product.getId() + "|" + product.getName() + 
                          "|" + product.getCategory() + "|" + product.getPrice() + 
                          "|" + product.getStockQuantity());
            } else {
                out.println("ERROR: Product not found");
            }
            
        } catch (NumberFormatException e) {
            out.println("ERROR: Invalid product ID");
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle adding a new product (creator only)
     * Format: ADD_PRODUCT name category price stock
     */
    private void handleAddProduct(String[] parts) {
        if (currentUser == null) {
            out.println("ERROR: Please login first");
            return;
        }
        
        // Requirement 8: Check user role
        if (!currentUser.isCreator() && !currentUser.isAdmin()) {
            out.println("ERROR: Only creators can add products");
            return;
        }
        
        if (parts.length < 2) {
            out.println("ERROR: Usage: ADD_PRODUCT name category price stock");
            return;
        }
        
        String[] data = parts[1].split("\\|");
        if (data.length < 4) {
            out.println("ERROR: Missing product data");
            return;
        }
        
        try {
            String name = data[0];
            String category = data[1];
            double price = Double.parseDouble(data[2]);
            int stock = Integer.parseInt(data[3]);
            
            // Requirement 9: Validate inputs
            if (!InputValidator.isValidProductName(name)) {
                out.println("ERROR: Invalid product name");
                return;
            }
            
            if (!InputValidator.isValidPrice(price)) {
                out.println("ERROR: " + InputValidator.getPriceErrorMessage());
                return;
            }
            
            if (!InputValidator.isValidStock(stock)) {
                out.println("ERROR: " + InputValidator.getStockErrorMessage());
                return;
            }
            
            // Requirement 7: Insert product into database
            Product product = new Product(name, category, price, currentUser.getId(), stock);
            boolean success = database.insertProduct(product);
            
            if (success) {
                out.println("SUCCESS: Product added with ID " + product.getId());
            } else {
                out.println("ERROR: Failed to add product");
            }
            
        } catch (NumberFormatException e) {
            out.println("ERROR: Invalid price or stock value");
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle placing an order
     * Format: ORDER productId1:quantity1,productId2:quantity2,...
     */
    private void handleOrder(String[] parts) {
        if (currentUser == null) {
            out.println("ERROR: Please login first");
            return;
        }
        
        if (parts.length < 2) {
            out.println("ERROR: Usage: ORDER productId1:quantity1,productId2:quantity2");
            return;
        }
        
        try {
            Order order = new Order(currentUser.getId());
            String[] items = parts[1].split(",");
            
            for (String item : items) {
                String[] itemData = item.split(":");
                if (itemData.length != 2) continue;
                
                int productId = Integer.parseInt(itemData[0]);
                int quantity = Integer.parseInt(itemData[1]);
                
                // Validate quantity
                if (!InputValidator.isValidQuantity(quantity)) {
                    out.println("ERROR: Invalid quantity for product " + productId);
                    return;
                }
                
                Product product = database.getProductById(productId);
                if (product == null) {
                    out.println("ERROR: Product " + productId + " not found");
                    return;
                }
                
                if (!product.hasStock(quantity)) {
                    out.println("ERROR: Insufficient stock for product " + productId);
                    return;
                }
                
                order.addProduct(product, quantity);
            }
            
            // Requirement 7: Insert order into database
            boolean success = database.insertOrder(order);
            
            if (success) {
                out.println("SUCCESS: Order placed with ID " + order.getId() + 
                          " | Total: €" + order.getTotalPrice());
            } else {
                out.println("ERROR: Failed to place order");
            }
            
        } catch (NumberFormatException e) {
            out.println("ERROR: Invalid product ID or quantity");
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle getting user's orders (customer view)
     */
    private void handleMyOrders() {
        if (currentUser == null) {
            out.println("ERROR: Please login first");
            return;
        }
        
        try {
            // Requirement 8: Customers see only their own orders
            var orders = database.getOrdersByCustomer(currentUser.getId());
            
            out.println("ORDERS: " + orders.size());
            for (Order order : orders) {
                out.println(order.getId() + "|" + order.getTotalPrice() + "|" + 
                          order.getDate() + "|" + order.getItemCount());
            }
            out.println("END");
            
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle getting creator's products
     */
    private void handleMyProducts() {
        if (currentUser == null) {
            out.println("ERROR: Please login first");
            return;
        }
        
        if (!currentUser.isCreator() && !currentUser.isAdmin()) {
            out.println("ERROR: Only creators can view their products");
            return;
        }
        
        try {
            // Requirement 8: Creators see only their own products
            var products = database.getProductsByCreator(currentUser.getId());
            
            out.println("PRODUCTS: " + products.size());
            for (Product p : products) {
                out.println(p.getId() + "|" + p.getName() + "|" + p.getCategory() + 
                          "|" + p.getPrice() + "|" + p.getStockQuantity());
            }
            out.println("END");
            
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle sales report (creator view)
     */
    private void handleSales() {
        if (currentUser == null) {
            out.println("ERROR: Please login first");
            return;
        }
        
        if (!currentUser.isCreator() && !currentUser.isAdmin()) {
            out.println("ERROR: Only creators can view sales");
            return;
        }
        
        try {
            // Requirement 8: Different access for creators vs admins
            Integer creatorId = currentUser.isAdmin() ? null : currentUser.getId();
            double totalSales = database.getTotalSales(creatorId);
            
            out.println("SALES: €" + totalSales);
            
        } catch (SQLException e) {
            out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Handle logout
     */
    private void handleLogout() {
        if (currentUser != null) {
            out.println("SUCCESS: Logged out " + currentUser.getUsername());
            currentUser = null;
        } else {
            out.println("ERROR: Not logged in");
        }
    }
    
    /**
     * Cleanup resources
     */
    private void cleanup() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null) clientSocket.close();
            
            System.out.println("Client disconnected");
            
        } catch (IOException e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }
    }
}
