-- ============================================================
-- E-Commerce Order Management System — MySQL 8.0+
-- Normalized to 3NF
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_oms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ecommerce_oms;

-- -----------------------------------------------------------
-- PRODUCTS
-- -----------------------------------------------------------
CREATE TABLE products (
                          id              INT AUTO_INCREMENT PRIMARY KEY,
                          name            VARCHAR(200)    NOT NULL,
                          description     TEXT,
                          price           DECIMAL(10,2)   NOT NULL CHECK (price > 0),
                          category        VARCHAR(100)    NOT NULL,
                          created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          INDEX idx_product_category (category),
                          INDEX idx_product_name (name)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- CUSTOMERS
-- -----------------------------------------------------------
CREATE TABLE customers (
                           id              INT AUTO_INCREMENT PRIMARY KEY,
                           first_name      VARCHAR(100)    NOT NULL,
                           last_name       VARCHAR(100)    NOT NULL,
                           email           VARCHAR(255)    NOT NULL UNIQUE,
                           phone           VARCHAR(20),
                           address         VARCHAR(500),
                           created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           INDEX idx_customer_email (email),
                           INDEX idx_customer_name (last_name, first_name)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- INVENTORY  (1:1 with products)
-- -----------------------------------------------------------
CREATE TABLE inventory (
                           id                  INT AUTO_INCREMENT PRIMARY KEY,
                           product_id          INT         NOT NULL UNIQUE,
                           quantity            INT         NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                           low_stock_threshold INT         NOT NULL DEFAULT 10,
                           last_restocked      TIMESTAMP   NULL,
                           created_at          TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at          TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           CONSTRAINT fk_inventory_product
                               FOREIGN KEY (product_id) REFERENCES products(id)
                                   ON DELETE CASCADE,
                           INDEX idx_inventory_qty (quantity)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- ORDERS
-- -----------------------------------------------------------
CREATE TABLE orders (
                        id              INT AUTO_INCREMENT PRIMARY KEY,
                        customer_id     INT             NOT NULL,
                        total_amount    DECIMAL(12,2)   NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
                        status          ENUM('PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED')
                    NOT NULL DEFAULT 'PENDING',
                        created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        CONSTRAINT fk_order_customer
                            FOREIGN KEY (customer_id) REFERENCES customers(id),
                        INDEX idx_order_customer (customer_id),
                        INDEX idx_order_status (status),
                        INDEX idx_order_created (created_at)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- ORDER_ITEMS  (junction: orders ↔ products)
-- -----------------------------------------------------------
CREATE TABLE order_items (
                             id              INT AUTO_INCREMENT PRIMARY KEY,
                             order_id        INT             NOT NULL,
                             product_id      INT             NOT NULL,
                             quantity        INT             NOT NULL CHECK (quantity > 0),
                             unit_price      DECIMAL(10,2)   NOT NULL CHECK (unit_price > 0),
                             line_total      DECIMAL(12,2)   GENERATED ALWAYS AS (quantity * unit_price) STORED,
                             CONSTRAINT fk_oi_order
                                 FOREIGN KEY (order_id) REFERENCES orders(id)
                                     ON DELETE CASCADE,
                             CONSTRAINT fk_oi_product
                                 FOREIGN KEY (product_id) REFERENCES products(id),
                             INDEX idx_oi_order (order_id),
                             INDEX idx_oi_product (product_id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------
-- PAYMENTS  (1:1 with orders)
-- -----------------------------------------------------------
CREATE TABLE payments (
                          id              INT AUTO_INCREMENT PRIMARY KEY,
                          order_id        INT             NOT NULL UNIQUE,
                          amount          DECIMAL(12,2)   NOT NULL CHECK (amount > 0),
                          payment_method  ENUM('CREDIT_CARD','DEBIT_CARD','UPI','NET_BANKING','CASH')
                    NOT NULL,
                          status          ENUM('PENDING','SUCCESS','FAILED','REFUNDED')
                    NOT NULL DEFAULT 'PENDING',
                          payment_date    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_payment_order
                              FOREIGN KEY (order_id) REFERENCES orders(id)
                                  ON DELETE CASCADE,
                          INDEX idx_payment_status (status),
                          INDEX idx_payment_date (payment_date)
) ENGINE=InnoDB;