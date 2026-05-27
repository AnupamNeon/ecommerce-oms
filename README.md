# 🛒 E-Commerce Order Management System

A production-style **Order Management System** built with **Core Java, JDBC, and MySQL 8.0+**,
following clean layered architecture and OOP/SOLID principles —
without any Spring Boot or ORM framework.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Running the Application](#running-the-application)
- [Usage Guide](#usage-guide)
- [Sample Output](#sample-output)
- [Configuration](#configuration)
- [Production Considerations](#production-considerations)

---

## Overview

This system manages the complete e-commerce lifecycle:

- 📦 Product catalog management
- 👤 Customer registration and profiles
- 🛒 Shopping cart and order placement
- 📊 Inventory tracking with low-stock alerts
- 💳 Payment recording and status tracking
- 📈 Sales analytics with advanced SQL reports
- 🧾 Invoice and report file export (TXT / CSV)

All database writes for order placement are **fully atomic** —
order creation, stock deduction, and payment recording
either all succeed or all roll back together.

---

## Tech Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Language     | Java 17+                            |
| Database     | MySQL 8.0+                          |
| JDBC Driver  | mysql-connector-j 9.7.0             |
| Conn. Pool   | HikariCP 7.x series                 |
| Logging      | SLF4J Simple 2.0.12                 |
| Build Tool   | Apache Maven 3.6+                   |
| IDE          | IntelliJ IDEA (recommended)         |

---

## Architecture Overview & Data Flow
```text

┌─────────────────────────────────────────────────────────┐
│                    CONSOLE UI LAYER                     │
│              (Menu-driven, user interaction)            │
└──────────────────────┬──────────────────────────────────┘
                       │ invokes
┌──────────────────────▼──────────────────────────────────┐
│                   SERVICE LAYER                         │
│  (Business logic, validation, transactions, streams)    │
│  OrderService · ProductService · CustomerService        │
│  PaymentService · InventoryService · AnalyticsService   │
└──────────────────────┬──────────────────────────────────┘
                       │ delegates to
┌──────────────────────▼──────────────────────────────────┐
│                    DAO LAYER                            │
│  (Data access, PreparedStatement, CRUD, joins, windows) │
│  ProductDAO · CustomerDAO · OrderDAO · OrderItemDAO     │
│  PaymentDAO · InventoryDAO                              │
└──────────────────────┬──────────────────────────────────┘
                       │ JDBC
┌──────────────────────▼──────────────────────────────────┐
│                 UTIL / CONFIG LAYER                     │
│  HikariCP Pool · PropertyLoader · FileExporter          │
└──────────────────────┬──────────────────────────────────┘
                       │ TCP/IP
┌──────────────────────▼──────────────────────────────────┐
│                   MySQL 8.0+                            │
│  products · customers · inventory · orders              │
│  order_items · payments                                 │
└─────────────────────────────────────────────────────────┘

Data Flow Example — Place Order:

User selects products → Console UI collects input
OrderService.placeOrder(customerId, cartItems) is called
Service validates stock via InventoryDAO, validates customer via CustomerDAO
Service opens a transaction (autoCommit=false)
Creates Order → OrderDAO.insert() → gets generated order ID
Inserts each OrderItem → OrderItemDAO.insert()
Deducts stock atomically → InventoryDAO.deductStock(productId, qty)
Creates Payment → PaymentDAO.insert()
Commit on success, rollback on any exception
Invoice generated via FileExporter
Result returned to console UI for display
```


---

## Project Structure

```
ecommerce-oms/
├── pom.xml
├── README.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ecommerce/
│       │       ├── App.java                        ← Entry point
│       │       ├── config/
│       │       │   └── ApplicationProperties.java  ← Config singleton
│       │       ├── util/
│       │       │   ├── DBConnectionPool.java        ← HikariCP wrapper
│       │       │   └── FileExporter.java            ← File I/O utility
│       │       ├── exception/
│       │       │   ├── BaseException.java
│       │       │   ├── BusinessException.java
│       │       │   ├── DataAccessException.java
│       │       │   ├── InsufficientStockException.java
│       │       │   ├── PaymentFailedException.java
│       │       │   └── ValidationException.java
│       │       ├── model/
│       │       │   ├── Product.java
│       │       │   ├── Customer.java
│       │       │   ├── Order.java
│       │       │   ├── OrderItem.java
│       │       │   ├── Payment.java
│       │       │   ├── Inventory.java
│       │       │   └── CartItem.java               ← Transient cart DTO
│       │       ├── dao/
│       │       │   ├── ProductDAO.java
│       │       │   ├── CustomerDAO.java
│       │       │   ├── OrderDAO.java
│       │       │   ├── OrderItemDAO.java
│       │       │   ├── PaymentDAO.java
│       │       │   └── InventoryDAO.java
│       │       ├── service/
│       │       │   ├── ProductService.java
│       │       │   ├── CustomerService.java
│       │       │   ├── OrderService.java           ← Transaction management
│       │       │   ├── PaymentService.java
│       │       │   ├── InventoryService.java
│       │       │   ├── AnalyticsService.java       ← Window functions
│       │       │   └── InvoiceGenerator.java       ← TXT / CSV export
│       │       └── ui/
│       │           └── ConsoleUI.java              ← Menu-driven interface
│       └── resources/
│           ├── application.properties              ← DB config
│           ├── schema.sql                          ← DDL
│           └── seed_data.sql                       ← Sample data
└── output/                                         ← Runtime generated
    ├── invoices/                                   ← TXT invoices
    └── reports/                                    ← CSV reports
```

---

## Database Schema

Six normalized tables (3NF):

```
products ──────────┐
                   │ 1:1
inventory ─────────┘

products ──────────┐
                   │ M:N (resolved via order_items)
orders ────────────┘

customers ─────────┐
                   │ 1:N
orders ────────────┘

orders ────────────┐
                   │ 1:1
payments ──────────┘
```

### Entity Summary

| Table         | Key Columns                                              |
|---------------|----------------------------------------------------------|
| `products`    | id, name, description, price, category                   |
| `customers`   | id, first_name, last_name, email, phone, address         |
| `inventory`   | id, product_id, quantity, low_stock_threshold            |
| `orders`      | id, customer_id, total_amount, status                    |
| `order_items` | id, order_id, product_id, quantity, unit_price, line_total|
| `payments`    | id, order_id, amount, payment_method, status             |

---

## Features

### 🛍️ Product Management
- Add, update, delete products
- Browse by category
- Search by keyword
- View real-time stock levels alongside product details

### 👤 Customer Management
- Register new customers with email uniqueness validation
- Update profile details
- View order history per customer
- Email format and phone format validation (regex)

### 🧾 Order Management
- **Interactive shopping cart** — add, remove, merge items
- **Atomic order placement** using JDBC transactions:
  - Inserts order record
  - Inserts all order items
  - Deducts inventory stock
  - Creates payment record
  - Commits on success / Rolls back on any failure
- Order status state machine: `PENDING → CONFIRMED → SHIPPED → DELIVERED`
- Filter orders by status or customer

### 📦 Inventory Management
- View all stock levels with low-stock indicators
- Restock products
- Low-stock report (items at or below threshold)
- Export low-stock report as CSV

### 💳 Payment Management
- View payment details by order
- Filter payments by status (PENDING / SUCCESS / FAILED / REFUNDED)
- Update payment status manually

### 📊 Analytics & Reports

| Report | SQL Feature Used |
|--------|-----------------|
| Sales by Product | JOIN + GROUP BY + SUM aggregate |
| Running Sales Total | `SUM() OVER (ORDER BY date)` window function |
| Customer Ranking by Spending | `DENSE_RANK() OVER (ORDER BY SUM(...) DESC)` |
| Order Summary by Status | GROUP BY + MIN / MAX / AVG aggregates |

- All reports render as formatted tables in the console
- Export full sales report as multi-section CSV

### 🧾 Invoice Generation
- Auto-generated TXT invoice after order placement
- Saved to `output/invoices/invoice_{id}_{timestamp}.txt`
- Includes itemized line totals and payment details

---

## Prerequisites

| Tool    | Version  | Notes                              |
|---------|----------|------------------------------------|
| Java    | 11+      | 17 LTS recommended                 |
| MySQL   | 8.0+     | Required for window functions       |
| Maven   | 3.6+     | Bundled with IntelliJ IDEA          |
| IntelliJ| Any      | Community Edition is sufficient     |

---

## Setup & Installation

### 1. Clone the Repository

```bash
git clone https://github.com/AnupamNeon/ecommerce-oms.git
cd ecommerce-oms
```

### 2. Set Up MySQL Database

```bash
# Log in to MySQL
mysql -u root -p

# Create dedicated user (recommended)
CREATE USER 'oms_user'@'localhost' IDENTIFIED BY 'oms_password';
GRANT ALL PRIVILEGES ON ecommerce_oms.* TO 'oms_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;

# Run schema
mysql -u root -p < src/main/resources/schema.sql

# Run seed data
mysql -u root -p < src/main/resources/seed_data.sql
```

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/ecommerce_oms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=oms_user
db.password=oms_password

db.pool.maximumPoolSize=10
db.pool.minimumIdle=2
db.pool.connectionTimeout=30000
db.pool.idleTimeout=600000
db.pool.maxLifetime=1800000

app.output.dir=output
app.invoice.dir=output/invoices
app.report.dir=output/reports
```

### 4. Mark Resources Root (IntelliJ)

```
Right-click src/main/resources
→ Mark Directory as
→ Resources Root
```

---

## Running the Application

### In IntelliJ IDEA

```
1. Open  →  File → Open → select ecommerce-oms/
2. Wait for Maven to download dependencies
3. Open  →  src/main/java/com/ecommerce/App.java
4. Click the green ▶ button next to main()
```

**Enable terminal input** (required for Scanner):
```
Run → Edit Configurations → ECommerce OMS
→ ✅ Check "Emulate terminal in output console"
→ Apply → OK → Re-run
```

### Via Maven (Terminal)

```bash
# Compile and run
mvn clean compile
mvn exec:java
```

---

## Usage Guide

```
Main Menu
│
├── 1. Product Management
│       ├── List all products
│       ├── View product details (with stock)
│       ├── Filter by category
│       ├── Search by keyword
│       ├── Update product
│       └── Delete product
│
├── 2. Customer Management
│       ├── List all customers
│       ├── View customer + order history
│       ├── Add new customer
│       ├── Update customer
│       └── Delete customer
│
├── 3. Order Management
│       ├── Place new order (cart flow)
│       │     ├── Select customer
│       │     ├── Add / remove / clear cart items
│       │     ├── View running cart total
│       │     ├── Select payment method
│       │     └── Confirm → atomic DB transaction
│       ├── View order details + payment
│       ├── List orders by customer
│       ├── Filter orders by status
│       └── Update order status
│
├── 4. Inventory Management
│       ├── View all stock levels
│       ├── Low-stock report (+ CSV export)
│       └── Restock a product
│
├── 5. Analytics & Reports
│       ├── Sales by product (revenue ranking)
│       ├── Running sales total (window function)
│       ├── Customer ranking by spending (DENSE_RANK)
│       ├── Order summary by status
│       └── Export full sales report (CSV)
│
├── 6. Payment Management
│       ├── View payment by order
│       ├── List payments by status
│       └── Update payment status
│
└── 0. Exit (graceful shutdown + pool close)
```

---

## Sample Output

### Main Menu
```
╔═══════════════════════════════════════════════════════════════════╗
║           E-COMMERCE ORDER MANAGEMENT SYSTEM                      ║
╠═══════════════════════════════════════════════════════════════════╣
║  1. Product Management                                            ║
║  2. Customer Management                                           ║
║  3. Order Management  (Place, View, Update)                       ║
║  4. Inventory Management                                          ║
║  5. Analytics & Reports                                           ║
║  6. Payment Management                                            ║
║  0. Exit                                                          ║
╚═══════════════════════════════════════════════════════════════════╝
```

### Customer Ranking Report (Window Function)
```
╔══════╦═══════════════════════════╦═══════════════════╦═════════════╦═══════════════╗
║ Rank ║ Customer Name             │ Total Spent       │ Order Count │ Avg per Order ║
╠══════╬═══════════════════════════╬═══════════════════╬═════════════╬═══════════════╣
║    1 ║ Arun Sharma               │ ₹        5597.00  │           2 │ ₹     2798.50 ║
║    2 ║ Anita Desai               │ ₹        5998.00  │           1 │ ₹     5998.00 ║
║    3 ║ Priya Patel               │ ₹        2698.00  │           2 │ ₹     1349.00 ║
╚══════╩═══════════════════════════╩═══════════════════╩═════════════╩═══════════════╝
```

### Invoice File (output/invoices/)
```
  ═══════════════════════════════════════════════════════════════════
                          INVOICE
  ═══════════════════════════════════════════════════════════════════

  Order ID:       11
  Customer:       Arun Sharma
  Date:           2024-12-04 10:23:45
  Status:         PENDING

  ───────────────────────────────────────────────────────────────────
  No.   Product                        Qty    Unit Price   Line Total
  ───────────────────────────────────────────────────────────────────
  1     Wireless Mouse                 2      ₹799.00      ₹1598.00
  2     Notebook A5                    3      ₹249.00      ₹747.00
  ───────────────────────────────────────────────────────────────────
                                              TOTAL:       ₹2345.00

  ═══════════════════════════════════════════════════════════════════
  Thank you for your purchase!
  ═══════════════════════════════════════════════════════════════════
```

---

## Configuration

All configuration is externalized in `application.properties`:

| Property | Description | Default |
|---|---|---|
| `db.url` | JDBC connection URL | localhost:3306 |
| `db.username` | MySQL username | oms_user |
| `db.password` | MySQL password | oms_password |
| `db.pool.maximumPoolSize` | Max HikariCP connections | 10 |
| `db.pool.minimumIdle` | Min idle connections | 2 |
| `db.pool.connectionTimeout` | Connection wait timeout (ms) | 30000 |
| `app.output.dir` | Root output directory | output/ |
| `app.invoice.dir` | Invoice output directory | output/invoices/ |
| `app.report.dir` | Report output directory | output/reports/ |

---

## Production Considerations

This project is built for learning and demonstration.
The following would be added before production deployment:

| Area | Current | Production Solution |
|---|---|---|
| Logging | `System.out` | SLF4J + Logback with structured JSON logs |
| Authentication | None | RBAC with BCrypt passwords + JWT tokens |
| Pagination | Full result sets | `LIMIT / OFFSET` with `Page<T>` wrapper |
| Testing | None | JUnit 5 + Mockito + Testcontainers |
| API Layer | Console only | REST API via Javalin or Jakarta Servlet |
| Migrations | Manual SQL | Flyway or Liquibase |
| Caching | None | Redis or Caffeine for product catalog |
| Monitoring | None | Micrometer + Prometheus + Grafana |
| Config Security | Plaintext password | Vault or AWS Secrets Manager |
| Audit Trail | Timestamps only | Full `audit_log` table with change history |

---

## License

This project is licensed under the **MIT License**.

---

## Author

**Your Name**
- GitHub: [@yourusername](https://github.com/AnupamNeon)
- Email: anupammaurya84377@gmail.com

---

> Built with ☕ Core Java — no frameworks, no magic, just clean code.