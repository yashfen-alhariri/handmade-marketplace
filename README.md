# 🛒 Handmade Marketplace System

## 📌 Overview
The Handmade Marketplace System is a **client–server Java application** that simulates an online marketplace for handmade products. It allows users to register, log in, and interact with the system based on their roles: **Customer, Creator (Seller), and Admin**.

The system is designed using **socket programming, multithreading, and MySQL database integration**, enabling multiple users to interact with the server simultaneously.

---

## 🎯 Key Features

### 👤 User Management
- User registration and login system
- Role-based access control:
  - Customer
  - Creator (Seller)
  - Admin

---

### 🛍️ Product Management
- Creators can:
  - Add products
  - Update product details
  - Manage stock
- Customers can:
  - Browse available products

---

### 📦 Order Management
- Customers can place orders with multiple products
- Quantity-based ordering system
- Automatic total price calculation

---

### 📊 Sales & Reporting
- Creators can view their sales performance
- Admins can monitor overall system activity and sales statistics

---

## 🏗️ System Architecture

- **Language:** Java  
- **Architecture:** Client–Server  
- **Networking:** Java Sockets  
- **Concurrency:** Multithreading (multi-client support)  
- **Database:** MySQL  
- **Testing:** JUnit  

### System Flow
1. Client connects to server via sockets  
2. Server handles each client in a separate thread  
3. Client sends text-based commands  
4. Server processes requests and interacts with database  
5. Results are returned to the client  

---

## 🖥️ How to Run the Project

### 1. Setup Database
Make sure MySQL is installed and running.

Import the schema:
```sql
schema.sql
```
How to Run the Project
1. Start Server
java server.MarketplaceServer
2. Start Client (in another terminal)
java client.MarketplaceClient
Example Commands
REGISTER username email password role
LOGIN username password
ADD_PRODUCT name|category|price|stock
PRODUCTS
ORDER productId:quantity,productId:quantity
MY_ORDERS


Author
Al Hariri Yashfen
Computer Science Student – West University of Timișoara
GitHub: https://github.com/yashfen-alhariri
