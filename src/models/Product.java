package models;

/**
 * Product model class
 * Represents products in the marketplace
 */
public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int creatorId;
    private int stockQuantity;
    
    /**
     * Constructor for creating a new product (before database insertion)
     */
    public Product(String name, String category, double price, int creatorId, int stockQuantity) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.creatorId = creatorId;
        this.stockQuantity = stockQuantity;
    }
    
    /**
     * Constructor for existing product (loaded from database)
     */
    public Product(int id, String name, String category, double price, int creatorId, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.creatorId = creatorId;
        this.stockQuantity = stockQuantity;
    }
    
    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getCreatorId() { return creatorId; }
    public int getStockQuantity() { return stockQuantity; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setCreatorId(int creatorId) { this.creatorId = creatorId; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    
    /**
     * Check if product is in stock
     */
    public boolean isInStock() {
        return stockQuantity > 0;
    }
    
    /**
     * Check if requested quantity is available
     */
    public boolean hasStock(int requestedQuantity) {
        return stockQuantity >= requestedQuantity;
    }
    
    /**
     * Reduce stock by quantity (for order processing)
     */
    public void reduceStock(int quantity) {
        if (quantity > stockQuantity) {
            throw new IllegalArgumentException("Not enough stock available");
        }
        this.stockQuantity -= quantity;
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", stock=" + stockQuantity +
                '}';
    }
    
    /**
     * Display format for UI
     */
    public String display() {
        return String.format("[%d] %s (%s) - €%.2f | Stock: %d",
                id, name, category, price, stockQuantity);
    }
    
    /**
     * File format for backward compatibility
     */
    public String toFileFormat() {
        return id + ";" + name + ";" + category + ";" + price + ";" + 
               creatorId + ";" + stockQuantity;
    }
}
