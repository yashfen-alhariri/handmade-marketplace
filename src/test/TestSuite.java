package test;

import models.*;
import utils.InputValidator;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

/**
 * Unit Test Suite
 * Requirement 2: Create at least one test case for each constructor 
 * and at least 3 test cases that check functionality
 */
public class TestSuite {
    
    private User testUser;
    private Product testProduct;
    private Order testOrder;
    
    @Before
    public void setUp() {
        // Setup test data before each test
        testUser = new User(1, "testuser", "test@example.com", "pass123", "customer");
        testProduct = new Product(1, "Test Product", "Test Category", 25.99, 1, 10);
        testOrder = new Order(1, 1);
    }
    
    // ========================================
    // CONSTRUCTOR TESTS (Requirement 2)
    // ========================================
    
    @Test
    public void testUserConstructor() {
        User user = new User(1, "john", "john@example.com", "password123", "customer");
        
        assertEquals(1, user.getId());
        assertEquals("john", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals("customer", user.getRole());
    }
    
    @Test
    public void testUserConstructorNoId() {
        User user = new User("jane", "jane@example.com", "pass123", "creator");
        
        assertEquals("jane", user.getUsername());
        assertEquals("jane@example.com", user.getEmail());
        assertEquals("creator", user.getRole());
    }
    
    @Test
    public void testProductConstructor() {
        Product product = new Product(1, "Scarf", "Accessories", 29.99, 2, 15);
        
        assertEquals(1, product.getId());
        assertEquals("Scarf", product.getName());
        assertEquals("Accessories", product.getCategory());
        assertEquals(29.99, product.getPrice(), 0.01);
        assertEquals(2, product.getCreatorId());
        assertEquals(15, product.getStockQuantity());
    }
    
    @Test
    public void testProductConstructorNoId() {
        Product product = new Product("Mug", "Kitchen", 12.99, 3, 20);
        
        assertEquals("Mug", product.getName());
        assertEquals("Kitchen", product.getCategory());
        assertEquals(12.99, product.getPrice(), 0.01);
        assertEquals(20, product.getStockQuantity());
    }
    
    @Test
    public void testOrderConstructor() {
        Order order = new Order(1, 5);
        
        assertEquals(1, order.getId());
        assertEquals(5, order.getCustomerId());
        assertEquals(0.0, order.getTotalPrice(), 0.01);
        assertNotNull(order.getItems());
        assertTrue(order.getItems().isEmpty());
    }
    
    @Test
    public void testOrderConstructorNoId() {
        Order order = new Order(10);
        
        assertEquals(10, order.getCustomerId());
        assertEquals(0.0, order.getTotalPrice(), 0.01);
        assertNotNull(order.getDate());
    }
    
    @Test
    public void testOrderItemConstructor() {
        OrderItem item = new OrderItem(1, 3, 25.99);
        
        assertEquals(1, item.getProductId());
        assertEquals(3, item.getQuantity());
        assertEquals(25.99, item.getPriceAtPurchase(), 0.01);
    }
    
    // ========================================
    // FUNCTIONALITY TESTS (Requirement 2)
    // At least 3 tests checking functionality
    // ========================================
    
    /**
     * Test 1: Order total price calculation
     */
    @Test
    public void testOrderTotalPriceCalculation() {
        Order order = new Order(1);
        
        // Add first product: 2 x $10 = $20
        Product product1 = new Product(1, "Item1", "Cat1", 10.0, 1, 100);
        order.addProduct(product1, 2);
        
        // Add second product: 3 x $5 = $15
        Product product2 = new Product(2, "Item2", "Cat2", 5.0, 1, 100);
        order.addProduct(product2, 3);
        
        // Total should be $35
        assertEquals(35.0, order.getTotalPrice(), 0.01);
        assertEquals(2, order.getItemCount());
        assertEquals(5, order.getTotalQuantity());
    }
    
    /**
     * Test 2: Product stock management
     */
    @Test
    public void testProductStockManagement() {
        Product product = new Product(1, "Test", "Cat", 10.0, 1, 50);
        
        // Initial stock
        assertEquals(50, product.getStockQuantity());
        assertTrue(product.isInStock());
        assertTrue(product.hasStock(30));
        
        // Reduce stock
        product.reduceStock(20);
        assertEquals(30, product.getStockQuantity());
        
        // Reduce more stock
        product.reduceStock(30);
        assertEquals(0, product.getStockQuantity());
        assertFalse(product.isInStock());
    }
    
    /**
     * Test 3: User role checking
     */
    @Test
    public void testUserRoleChecking() {
        User customer = new User(1, "cust", "c@test.com", "pass", "customer");
        User creator = new User(2, "crea", "cr@test.com", "pass", "creator");
        User admin = new User(3, "adm", "a@test.com", "pass", "admin");
        
        assertTrue(customer.isCustomer());
        assertFalse(customer.isCreator());
        assertFalse(customer.isAdmin());
        
        assertTrue(creator.isCreator());
        assertFalse(creator.isCustomer());
        assertFalse(creator.isAdmin());
        
        assertTrue(admin.isAdmin());
        assertFalse(admin.isCustomer());
        assertFalse(admin.isCreator());
    }
    
    /**
     * Test 4: OrderItem subtotal calculation
     */
    @Test
    public void testOrderItemSubtotal() {
        OrderItem item = new OrderItem(1, 5, 12.99);
        
        double expectedSubtotal = 5 * 12.99;
        assertEquals(expectedSubtotal, item.getSubtotal(), 0.01);
    }
    
    /**
     * Test 5: Order item management
     */
    @Test
    public void testOrderItemManagement() {
        Order order = new Order(1);
        
        OrderItem item1 = new OrderItem(1, 2, 10.0);
        OrderItem item2 = new OrderItem(2, 3, 15.0);
        
        order.addItem(item1);
        order.addItem(item2);
        
        assertEquals(2, order.getItemCount());
        assertEquals(65.0, order.getTotalPrice(), 0.01);
        
        order.removeItem(item1);
        assertEquals(1, order.getItemCount());
        assertEquals(45.0, order.getTotalPrice(), 0.01);
    }
    
    /**
     * Test 6: Input validation for email
     */
    @Test
    public void testEmailValidation() {
        assertTrue(InputValidator.isValidEmail("test@example.com"));
        assertTrue(InputValidator.isValidEmail("user.name@domain.co.uk"));
        
        assertFalse(InputValidator.isValidEmail("invalid"));
        assertFalse(InputValidator.isValidEmail("no@domain"));
        assertFalse(InputValidator.isValidEmail("test @domain.com"));
        assertFalse(InputValidator.isValidEmail(""));
        assertFalse(InputValidator.isValidEmail(null));
    }
    
    /**
     * Test 7: Input validation for password
     */
    @Test
    public void testPasswordValidation() {
        assertTrue(InputValidator.isValidPassword("pass123"));
        assertTrue(InputValidator.isValidPassword("MyPassword1"));
        
        assertFalse(InputValidator.isValidPassword("short"));  // Too short
        assertFalse(InputValidator.isValidPassword("nodigits"));  // No digits
        assertFalse(InputValidator.isValidPassword("123456"));  // No letters
        assertFalse(InputValidator.isValidPassword(""));
        assertFalse(InputValidator.isValidPassword(null));
    }
    
    /**
     * Test 8: Input validation for price
     */
    @Test
    public void testPriceValidation() {
        assertTrue(InputValidator.isValidPrice(10.99));
        assertTrue(InputValidator.isValidPrice("25.50"));
        
        assertFalse(InputValidator.isValidPrice(0.0));
        assertFalse(InputValidator.isValidPrice(-5.0));
        assertFalse(InputValidator.isValidPrice("invalid"));
        assertFalse(InputValidator.isValidPrice(""));
    }
    
    /**
     * Test 9: Input validation for stock
     */
    @Test
    public void testStockValidation() {
        assertTrue(InputValidator.isValidStock(0));
        assertTrue(InputValidator.isValidStock(100));
        assertTrue(InputValidator.isValidStock("50"));
        
        assertFalse(InputValidator.isValidStock(-1));
        assertFalse(InputValidator.isValidStock("-10"));
        assertFalse(InputValidator.isValidStock("invalid"));
    }
    
    /**
     * Test 10: Product stock exception handling
     */
    @Test(expected = IllegalArgumentException.class)
    public void testProductStockException() {
        Product product = new Product(1, "Test", "Cat", 10.0, 1, 5);
        
        // This should throw an exception - trying to reduce stock by more than available
        product.reduceStock(10);
    }
    
    /**
     * Test 11: Order recalculation
     */
    @Test
    public void testOrderRecalculation() {
        Order order = new Order(1);
        
        order.addItem(new OrderItem(1, 2, 10.0));  // $20
        order.addItem(new OrderItem(2, 3, 5.0));   // $15
        
        assertEquals(35.0, order.getTotalPrice(), 0.01);
        
        // Manually set total to something wrong
        order.setTotalPrice(0.0);
        assertEquals(0.0, order.getTotalPrice(), 0.01);
        
        // Recalculate
        order.recalculateTotal();
        assertEquals(35.0, order.getTotalPrice(), 0.01);
    }
    
    /**
     * Test 12: Username validation
     */
    @Test
    public void testUsernameValidation() {
        assertTrue(InputValidator.isValidUsername("john123"));
        assertTrue(InputValidator.isValidUsername("user_name"));
        
        assertFalse(InputValidator.isValidUsername("ab"));  // Too short
        assertFalse(InputValidator.isValidUsername("this_is_way_too_long_username"));
        assertFalse(InputValidator.isValidUsername("user name"));  // Contains space
        assertFalse(InputValidator.isValidUsername("user@name"));  // Contains @
    }
    
    /**
     * Test 13: SQL injection detection
     */
    @Test
    public void testSQLInjectionDetection() {
        assertFalse(InputValidator.containsSQLInjection("normal text"));
        assertFalse(InputValidator.containsSQLInjection("john123"));
        
        assertTrue(InputValidator.containsSQLInjection("'; DROP TABLE users--"));
        assertTrue(InputValidator.containsSQLInjection("1' OR '1'='1"));
        assertTrue(InputValidator.containsSQLInjection("admin'--"));
    }
    
    // ========================================
    // MAIN METHOD FOR RUNNING TESTS
    // ========================================
    
    public static void main(String[] args) {
        System.out.println("Running Unit Tests...\n");
        
        org.junit.runner.JUnitCore runner = new org.junit.runner.JUnitCore();
        org.junit.runner.Result result = runner.run(TestSuite.class);
        
        System.out.println("\n=== Test Results ===");
        System.out.println("Tests run: " + result.getRunCount());
        System.out.println("Tests passed: " + (result.getRunCount() - result.getFailureCount()));
        System.out.println("Tests failed: " + result.getFailureCount());
        
        if (result.wasSuccessful()) {
            System.out.println("\n✓ ALL TESTS PASSED!");
        } else {
            System.out.println("\n✗ SOME TESTS FAILED:");
            for (org.junit.runner.notification.Failure failure : result.getFailures()) {
                System.out.println("  - " + failure.toString());
            }
        }
    }
}
