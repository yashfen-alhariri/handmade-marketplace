package models;

/**
 * OrderItem model class
 * Represents individual items within an order
 * This is needed for database normalization (order_items table)
 */
public class OrderItem {
    private int productId;
    private int quantity;
    private double priceAtPurchase;  // Store price at time of purchase
    
    /**
     * Constructor
     */
    public OrderItem(int productId, int quantity, double priceAtPurchase) {
        this.productId = productId;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }
    
    // Getters
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getPriceAtPurchase() { return priceAtPurchase; }
    
    // Setters
    public void setProductId(int productId) { this.productId = productId; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPriceAtPurchase(double priceAtPurchase) { 
        this.priceAtPurchase = priceAtPurchase; 
    }
    
    /**
     * Calculate subtotal for this item
     */
    public double getSubtotal() {
        return quantity * priceAtPurchase;
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "productId=" + productId +
                ", quantity=" + quantity +
                ", price=" + priceAtPurchase +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}
