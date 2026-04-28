package models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Order model class
 * Represents customer orders in the marketplace
 */
public class Order {
    private int id;
    private int customerId;
    private List<OrderItem> items;
    private double totalPrice;
    private LocalDate date;
    private String status;  // pending, confirmed, shipped, delivered, cancelled
    
    /**
     * Constructor for creating a new order
     */
    public Order(int customerId) {
        this.customerId = customerId;
        this.items = new ArrayList<>();
        this.totalPrice = 0.0;
        this.date = LocalDate.now();
        this.status = "pending";
    }
    
    /**
     * Constructor for existing order (loaded from database)
     */
    public Order(int id, int customerId) {
        this.id = id;
        this.customerId = customerId;
        this.items = new ArrayList<>();
        this.totalPrice = 0.0;
        this.date = LocalDate.now();
        this.status = "pending";
    }
    
    // Getters
    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return items; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStatus(String status) { this.status = status; }
    
    /**
     * Add item to order
     */
    public void addItem(OrderItem item) {
        items.add(item);
        totalPrice += item.getSubtotal();
    }
    
    /**
     * Add product to order (convenience method)
     */
    public void addProduct(Product product, int quantity) {
        OrderItem item = new OrderItem(product.getId(), quantity, product.getPrice());
        addItem(item);
    }
    
    /**
     * Remove item from order
     */
    public void removeItem(OrderItem item) {
        if (items.remove(item)) {
            totalPrice -= item.getSubtotal();
        }
    }
    
    /**
     * Clear all items from order
     */
    public void clearItems() {
        items.clear();
        totalPrice = 0.0;
    }
    
    /**
     * Recalculate total price from items
     */
    public void recalculateTotal() {
        totalPrice = 0.0;
        for (OrderItem item : items) {
            totalPrice += item.getSubtotal();
        }
    }
    
    /**
     * Get number of items in order
     */
    public int getItemCount() {
        return items.size();
    }
    
    /**
     * Get total quantity of all items
     */
    public int getTotalQuantity() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", items=" + items.size() +
                ", total=" + totalPrice +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
    
    /**
     * Display format for UI
     */
    public String display() {
        return String.format("Order #%d | Customer: %d | Items: %d | Total: €%.2f | Date: %s | Status: %s",
                id, customerId, items.size(), totalPrice, date, status);
    }
    
    /**
     * Detailed display with all items
     */
    public String displayDetailed() {
        StringBuilder sb = new StringBuilder();
        sb.append(display()).append("\n");
        sb.append("Items:\n");
        for (OrderItem item : items) {
            sb.append("  - Product #").append(item.getProductId())
              .append(" x").append(item.getQuantity())
              .append(" @ €").append(item.getPriceAtPurchase())
              .append(" = €").append(item.getSubtotal())
              .append("\n");
        }
        return sb.toString();
    }
}
