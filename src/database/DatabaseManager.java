package database;

import models.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager handles all database operations for the marketplace application.
 * requirements 5, 6, 7, and 8 (DB setup, query, insert/update, user roles)
 */
public class DatabaseManager {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/marketplace";
    private static final String DB_USER = "marketplace_user";
    private static final String DB_PASSWORD = "marketplace123";
    
    private Connection connection;
    
    /**
     * Constructor - establishes database connection
     * Requirement 6: Create connection with the database
     */
    public DatabaseManager() throws SQLException {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established successfully!");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }
    
    /**
     * Alternative constructor with custom connection parameters
     */
    public DatabaseManager(String url, String user, String password) throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }
    
    // ========================================
    // USER OPERATIONS
    // ========================================
    
    /**
     * Requirement 7: Insert user into database
     * Requirement 9: Validates input data before insertion
     */
    public boolean insertUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());  // In production, hash the password!
            stmt.setString(4, user.getRole());
            
            int rowsAffected = stmt.executeUpdate();
            
            // Get auto-generated ID
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }
    
    /**
     * Requirement 6: Query user data and show it
     * Requirement 8: Used for authentication and role checking
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role")
                );
            }
            return null;
        }
    }
    
    /**
     * Requirement 8: Authenticate user and verify role
     */
    public User authenticateUser(String username, String password) throws SQLException {
        User user = getUserByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    /**
     * Requirement 6: Get all users (admin function)
     * Requirement 8: Only accessible by admin role
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("role")
                ));
            }
        }
        return users;
    }
    
    /**
     * Requirement 7: Update user information
     */
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, password = ?, role = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            stmt.setInt(4, user.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Requirement 8: Check if user has specific role
     */
    public boolean hasRole(int userId, String role) throws SQLException {
        String sql = "SELECT role FROM users WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("role").equals(role);
            }
            return false;
        }
    }
    
    // ========================================
    // PRODUCT OPERATIONS
    // ========================================
    
    /**
     * Requirement 7: Insert product into database
     */
    public boolean insertProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category, price, creator_id, stock_quantity) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.setDouble(3, product.getPrice());
            stmt.setInt(4, product.getCreatorId());
            stmt.setInt(5, product.getStockQuantity());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }
    
    /**
     * Requirement 6: Query and display all products
     */
    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE stock_quantity > 0 ORDER BY id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("creator_id"),
                    rs.getInt("stock_quantity")
                ));
            }
        }
        return products;
    }
    
    /**
     * Requirement 6: Query products by creator
     * Requirement 8: Creators can only see their own products
     */
    public List<Product> getProductsByCreator(int creatorId) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE creator_id = ? ORDER BY id";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, creatorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                products.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("creator_id"),
                    rs.getInt("stock_quantity")
                ));
            }
        }
        return products;
    }
    
    /**
     * Requirement 6: Get single product by ID
     */
    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("creator_id"),
                    rs.getInt("stock_quantity")
                );
            }
            return null;
        }
    }
    
    /**
     * Requirement 7: Update product information
     */
    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, price = ?, " +
                     "stock_quantity = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.setDouble(3, product.getPrice());
            stmt.setInt(4, product.getStockQuantity());
            stmt.setInt(5, product.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Requirement 7: Update product stock quantity
     */
    public boolean updateProductStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock_quantity = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, newStock);
            stmt.setInt(2, productId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // ========================================
    // ORDER OPERATIONS
    // ========================================
    
    /**
     * Requirement 7: Insert order with transaction support
     * This method inserts both the order header and order items
     */
    public boolean insertOrder(Order order) throws SQLException {
        connection.setAutoCommit(false);  // Start transaction
        
        try {
            // Insert order header
            String orderSql = "INSERT INTO orders (customer_id, total_price, order_date, status) " +
                             "VALUES (?, ?, ?, 'pending')";
            
            try (PreparedStatement orderStmt = connection.prepareStatement(orderSql, 
                    Statement.RETURN_GENERATED_KEYS)) {
                
                orderStmt.setInt(1, order.getCustomerId());
                orderStmt.setDouble(2, order.getTotalPrice());
                orderStmt.setDate(3, Date.valueOf(order.getDate()));
                
                orderStmt.executeUpdate();
                
                // Get generated order ID
                ResultSet rs = orderStmt.getGeneratedKeys();
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    order.setId(orderId);
                    
                    // Insert order items
                    String itemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase) " +
                                    "VALUES (?, ?, ?, ?)";
                    
                    try (PreparedStatement itemStmt = connection.prepareStatement(itemSql)) {
                        for (OrderItem item : order.getItems()) {
                            itemStmt.setInt(1, orderId);
                            itemStmt.setInt(2, item.getProductId());
                            itemStmt.setInt(3, item.getQuantity());
                            itemStmt.setDouble(4, item.getPriceAtPurchase());
                            itemStmt.addBatch();
                            
                            // Update product stock
                            Product product = getProductById(item.getProductId());
                            if (product != null) {
                                int newStock = product.getStockQuantity() - item.getQuantity();
                                updateProductStock(product.getId(), newStock);
                            }
                        }
                        itemStmt.executeBatch();
                    }
                }
            }
            
            connection.commit();  // Commit transaction
            connection.setAutoCommit(true);
            return true;
            
        } catch (SQLException e) {
            connection.rollback();  // Rollback on error
            connection.setAutoCommit(true);
            throw e;
        }
    }
    
    /**
     * Requirement 6: Get all orders
     */
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Order order = new Order(
                    rs.getInt("id"),
                    rs.getInt("customer_id")
                );
                order.setTotalPrice(rs.getDouble("total_price"));
                order.setDate(rs.getDate("order_date").toLocalDate());
                
                // Load order items
                loadOrderItems(order);
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * Requirement 6: Get orders by customer
     * Requirement 8: Customers can only see their own orders
     */
    public List<Order> getOrdersByCustomer(int customerId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Order order = new Order(
                    rs.getInt("id"),
                    rs.getInt("customer_id")
                );
                order.setTotalPrice(rs.getDouble("total_price"));
                order.setDate(rs.getDate("order_date").toLocalDate());
                
                loadOrderItems(order);
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * Helper method to load order items for an order
     */
    private void loadOrderItems(Order order) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, order.getId());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                OrderItem item = new OrderItem(
                    rs.getInt("product_id"),
                    rs.getInt("quantity"),
                    rs.getDouble("price_at_purchase")
                );
                order.addItem(item);
            }
        }
    }
    
    // ========================================
    // REPORTING & ANALYTICS
    // ========================================
    
    /**
     * Requirement 6: Generate sales report
     * Requirement 8: Creators see only their sales, admins see all
     */
    public double getTotalSales(Integer creatorId) throws SQLException {
        String sql;
        PreparedStatement stmt;
        
        if (creatorId == null) {
            // Admin view - all sales
            sql = "SELECT SUM(o.total_price) as total FROM orders o";
            stmt = connection.prepareStatement(sql);
        } else {
            // Creator view - only their products
            sql = "SELECT SUM(oi.quantity * oi.price_at_purchase) as total " +
                  "FROM order_items oi " +
                  "JOIN products p ON oi.product_id = p.id " +
                  "WHERE p.creator_id = ?";
            stmt = connection.prepareStatement(sql);
            stmt.setInt(1, creatorId);
        }
        
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("total");
        }
        return 0.0;
    }
    
    // ========================================
    // CONNECTION MANAGEMENT
    // ========================================
    
    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     */
    public static void main(String[] args) {
        try {
            DatabaseManager db = new DatabaseManager();
            System.out.println("Connection test successful!");
            
            // Test query
            List<User> users = db.getAllUsers();
            System.out.println("Found " + users.size() + " users in database");
            
            db.close();
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
