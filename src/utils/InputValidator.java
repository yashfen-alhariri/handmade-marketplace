package utils;

import java.util.regex.Pattern;

/**
 * InputValidator class
 * Requirement 9: Validate input data before using it in the program
 * Especially important when interacting with the database to prevent SQL injection
 */
public class InputValidator {
    
    // Regular expression patterns for validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    
    private static final Pattern SQL_INJECTION_PATTERN = 
        Pattern.compile("('.*(--|;|/\\*|\\*/|xp_|sp_|union|select|insert|update|delete|drop|create).*)", 
        Pattern.CASE_INSENSITIVE);
    
    /**
     * Validate email format
     * Requirement 9: Email validation
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        email = email.trim();
        
        // Basic checks
        if (email.length() < 5 || email.length() > 100) {
            return false;
        }
        
        if (!email.contains("@") || !email.contains(".")) {
            return false;
        }
        
        if (email.contains(" ")) {
            return false;
        }
        
        // Regex pattern check
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validate username format
     * Username must be 3-20 characters, alphanumeric and underscores only
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        username = username.trim();
        return USERNAME_PATTERN.matcher(username).matches();
    }
    
    /**
     * Validate password strength
     * Requirement 9: Password validation
     * Password must be at least 6 characters and contain both letters and numbers
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        boolean hasDigit = false;
        boolean hasLetter = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            
            if (hasDigit && hasLetter) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Validate password strength (strict version)
     * Password must be at least 8 characters and contain:
     * - At least one uppercase letter
     * - At least one lowercase letter
     * - At least one digit
     * - At least one special character
     */
    public static boolean isValidPasswordStrict(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
    
    /**
     * Validate price
     * Requirement 9: Price validation
     * Price must be a positive number
     */
    public static boolean isValidPrice(double price) {
        return price > 0 && price < 1000000; // Reasonable upper limit
    }
    
    /**
     * Validate price from string input
     */
    public static boolean isValidPrice(String priceStr) {
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return false;
        }
        
        try {
            double price = Double.parseDouble(priceStr.trim());
            return isValidPrice(price);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validate stock quantity
     * Requirement 9: Stock quantity validation
     * Stock must be a non-negative integer
     */
    public static boolean isValidStock(int stock) {
        return stock >= 0 && stock < 1000000;
    }
    
    /**
     * Validate stock from string input
     */
    public static boolean isValidStock(String stockStr) {
        if (stockStr == null || stockStr.trim().isEmpty()) {
            return false;
        }
        
        try {
            int stock = Integer.parseInt(stockStr.trim());
            return isValidStock(stock);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validate quantity (for orders)
     * Quantity must be a positive integer
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity > 0 && quantity <= 1000;
    }
    
    /**
     * Validate product name
     * Product name must be 2-100 characters
     */
    public static boolean isValidProductName(String name) {
        if (name == null) {
            return false;
        }
        
        name = name.trim();
        return name.length() >= 2 && name.length() <= 100;
    }
    
    /**
     * Validate category name
     * Category must be 2-50 characters
     */
    public static boolean isValidCategory(String category) {
        if (category == null) {
            return false;
        }
        
        category = category.trim();
        return category.length() >= 2 && category.length() <= 50;
    }
    
    /**
     * Validate user role
     * Role must be one of: customer, creator, admin
     */
    public static boolean isValidRole(String role) {
        if (role == null) {
            return false;
        }
        
        role = role.trim().toLowerCase();
        return role.equals("customer") || role.equals("creator") || role.equals("admin");
    }
    
    /**
     * Check for potential SQL injection attempts
     * Requirement 9: Prevent SQL injection
     * Note: PreparedStatements are the primary defense, this is secondary
     */
    public static boolean containsSQLInjection(String input) {
        if (input == null) {
            return false;
        }
        
        return SQL_INJECTION_PATTERN.matcher(input).find();
    }
    
    /**
     * Sanitize string input
     * Remove potentially dangerous characters
     */
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        
        // Remove any potential SQL injection patterns
        input = input.replaceAll("--", "");
        input = input.replaceAll(";", "");
        input = input.replaceAll("/\\*", "");
        input = input.replaceAll("\\*/", "");
        
        // Trim whitespace
        return input.trim();
    }
    
    /**
     * Validate integer from string input
     */
    public static boolean isValidInteger(String intStr) {
        if (intStr == null || intStr.trim().isEmpty()) {
            return false;
        }
        
        try {
            Integer.parseInt(intStr.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validate double from string input
     */
    public static boolean isValidDouble(String doubleStr) {
        if (doubleStr == null || doubleStr.trim().isEmpty()) {
            return false;
        }
        
        try {
            Double.parseDouble(doubleStr.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validate that string is not empty
     */
    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
    
    /**
     * Get validation error message for email
     */
    public static String getEmailErrorMessage() {
        return "Invalid email format. Example: name@example.com";
    }
    
    /**
     * Get validation error message for username
     */
    public static String getUsernameErrorMessage() {
        return "Username must be 3-20 characters, alphanumeric and underscores only";
    }
    
    /**
     * Get validation error message for password
     */
    public static String getPasswordErrorMessage() {
        return "Password must be at least 6 characters with letters and numbers";
    }
    
    /**
     * Get validation error message for price
     */
    public static String getPriceErrorMessage() {
        return "Price must be a positive number";
    }
    
    /**
     * Get validation error message for stock
     */
    public static String getStockErrorMessage() {
        return "Stock must be a non-negative integer";
    }
    
    // ========================================
    // TEST MAIN METHOD
    // ========================================
    
    public static void main(String[] args) {
        // Test email validation
        System.out.println("Email Tests:");
        System.out.println("test@example.com: " + isValidEmail("test@example.com"));
        System.out.println("invalid.email: " + isValidEmail("invalid.email"));
        System.out.println("test @example.com: " + isValidEmail("test @example.com"));
        
        // Test password validation
        System.out.println("\nPassword Tests:");
        System.out.println("pass123: " + isValidPassword("pass123"));
        System.out.println("short: " + isValidPassword("short"));
        System.out.println("nodigits: " + isValidPassword("nodigits"));
        
        // Test price validation
        System.out.println("\nPrice Tests:");
        System.out.println("25.99: " + isValidPrice("25.99"));
        System.out.println("-10: " + isValidPrice("-10"));
        System.out.println("abc: " + isValidPrice("abc"));
        
        // Test SQL injection detection
        System.out.println("\nSQL Injection Tests:");
        System.out.println("normal text: " + containsSQLInjection("normal text"));
        System.out.println("'; DROP TABLE users--: " + containsSQLInjection("'; DROP TABLE users--"));
    }
}
