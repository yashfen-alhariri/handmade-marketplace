-- ============================================
-- Marketplace Database Schema
-- ============================================
-- Run this file to create all required tables

DROP DATABASE IF EXISTS marketplace;
CREATE DATABASE marketplace;
USE marketplace;

-- ============================================
-- Table: users
-- Stores user accounts (customers, creators, admins)
-- ============================================
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,  -- Store hashed passwords in production!
    role ENUM('customer', 'creator', 'admin') NOT NULL DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
);

-- ============================================
-- Table: products
-- Stores product information
-- ============================================
CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    creator_id INT NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_creator (creator_id)
);

-- ============================================
-- Table: orders
-- Stores order headers
-- ============================================
CREATE TABLE orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL DEFAULT 0,
    order_date DATE NOT NULL,
    status ENUM('pending', 'confirmed', 'shipped', 'delivered', 'cancelled') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_customer (customer_id),
    INDEX idx_date (order_date)
);

-- ============================================
-- Table: order_items
-- Stores individual items within orders
-- ============================================
CREATE TABLE order_items (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    price_at_purchase DECIMAL(10, 2) NOT NULL,  -- Store price at time of purchase
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- ============================================
-- Insert Sample Data for Testing
-- ============================================

-- Sample admin user
INSERT INTO users (username, email, password, role) VALUES
('admin', 'admin@marketplace.com', 'admin123', 'admin'),
('john_creator', 'john@example.com', 'pass123', 'creator'),
('jane_customer', 'jane@example.com', 'pass123', 'customer');

-- Sample products
INSERT INTO products (name, category, price, creator_id, stock_quantity) VALUES
('Handmade Scarf', 'Accessories', 25.99, 2, 10),
('Ceramic Mug', 'Home Decor', 15.50, 2, 25),
('Wooden Bowl', 'Kitchen', 35.00, 2, 5),
('Knitted Blanket', 'Home Decor', 89.99, 2, 3);

-- Sample order
INSERT INTO orders (customer_id, total_price, order_date, status) VALUES
(3, 41.49, CURDATE(), 'confirmed');

INSERT INTO order_items (order_id, product_id, quantity, price_at_purchase) VALUES
(1, 1, 1, 25.99),
(1, 2, 1, 15.50);

-- ============================================
-- Useful Queries for Testing
-- ============================================

-- View all users
-- SELECT * FROM users;

-- View all products with creator names
-- SELECT p.*, u.username as creator_name 
-- FROM products p 
-- JOIN users u ON p.creator_id = u.id;

-- View all orders with customer names
-- SELECT o.*, u.username as customer_name 
-- FROM orders o 
-- JOIN users u ON o.customer_id = u.id;

-- View order details with product information
-- SELECT o.id as order_id, o.order_date, u.username as customer,
--        p.name as product_name, oi.quantity, oi.price_at_purchase
-- FROM orders o
-- JOIN users u ON o.customer_id = u.id
-- JOIN order_items oi ON o.id = oi.order_id
-- JOIN products p ON oi.product_id = p.product_id;

-- ============================================
-- Grant Permissions (Optional - for specific users)
-- ============================================

-- Create database user for the application
-- CREATE USER 'marketplace_app'@'localhost' IDENTIFIED BY 'your_secure_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON marketplace.* TO 'marketplace_app'@'localhost';
-- FLUSH PRIVILEGES;
