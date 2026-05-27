-- noinspection SqlNoDataSourceInspectionForFile

USE ecommerce_oms;

-- ==================== PRODUCTS ====================
INSERT INTO products (name, description, price, category) VALUES
                                                              ('Wireless Mouse',        'Ergonomic 2.4GHz wireless mouse with USB receiver',     799.00,  'Electronics'),
                                                              ('Mechanical Keyboard',   'RGB backlit mechanical keyboard, Cherry MX Blue',       3499.00, 'Electronics'),
                                                              ('USB-C Hub',             '7-in-1 USB-C hub with HDMI, USB 3.0, SD card',         1299.00, 'Electronics'),
                                                              ('Laptop Stand',          'Aluminium adjustable laptop stand, fits 10-17 inch',    1599.00, 'Accessories'),
                                                              ('Webcam 1080p',          'Full HD webcam with built-in microphone',               2199.00, 'Electronics'),
                                                              ('Notebook A5',           'Premium hardcover A5 notebook, 200 pages',              249.00,  'Stationery'),
                                                              ('Gel Pen Set (12)',      '12-color gel pen set, 0.5mm tip',                       199.00,  'Stationery'),
                                                              ('Desk Organizer',        'Bamboo desk organizer with 5 compartments',            899.00,  'Accessories'),
                                                              ('Monitor Light Bar',     'LED monitor light bar with adjustable brightness',      1899.00, 'Electronics'),
                                                              ('Bluetooth Speaker',     'Portable Bluetooth 5.0 speaker, 12hr battery',         2499.00, 'Electronics'),
                                                              ('Water Bottle 1L',       'Insulated stainless steel water bottle, 1 litre',      599.00,  'Lifestyle'),
                                                              ('Backpack 30L',          'Water-resistant 30L laptop backpack',                  2999.00, 'Accessories');

-- ==================== CUSTOMERS ====================
INSERT INTO customers (first_name, last_name, email, phone, address) VALUES
                                                                         ('Arun',   'Sharma',    'arun.sharma@example.com',    '+91-9876543210', '42, MG Road, Bengaluru, Karnataka 560001'),
                                                                         ('Priya',  'Patel',     'priya.patel@example.com',    '+91-9876543211', '15, Park Street, Mumbai, Maharashtra 400001'),
                                                                         ('Ravi',   'Kumar',     'ravi.kumar@example.com',     '+91-9876543212', '7, Anna Nagar, Chennai, Tamil Nadu 600040'),
                                                                         ('Neha',   'Gupta',     'neha.gupta@example.com',     '+91-9876543213', '101, Connaught Place, New Delhi 110001'),
                                                                         ('Suresh', 'Reddy',     'suresh.reddy@example.com',   '+91-9876543214', '23, Jubilee Hills, Hyderabad, Telangana 500033'),
                                                                         ('Anita',  'Desai',     'anita.desai@example.com',    '+91-9876543215', '56, FC Road, Pune, Maharashtra 411004'),
                                                                         ('Vikram', 'Singh',     'vikram.singh@example.com',   '+91-9876543216', '8, Civil Lines, Jaipur, Rajasthan 302006'),
                                                                         ('Meera',  'Nair',      'meera.nair@example.com',     '+91-9876543217', '34, Marine Drive, Kochi, Kerala 682031');

-- ==================== INVENTORY ====================
INSERT INTO inventory (product_id, quantity, low_stock_threshold, last_restocked) VALUES
                                                                                      (1,  150, 20, '2024-12-01 09:00:00'),
                                                                                      (2,  75,  15, '2024-12-01 09:00:00'),
                                                                                      (3,  200, 25, '2024-11-28 10:30:00'),
                                                                                      (4,  5,   10, '2024-11-15 14:00:00'),   -- LOW STOCK
                                                                                      (5,  60,  10, '2024-12-02 08:00:00'),
                                                                                      (6,  500, 50, '2024-12-01 09:00:00'),
                                                                                      (7,  300, 30, '2024-12-01 09:00:00'),
                                                                                      (8,  3,   10, '2024-10-20 11:00:00'),   -- LOW STOCK
                                                                                      (9,  40,  10, '2024-12-03 07:30:00'),
                                                                                      (10, 80,  15, '2024-12-01 09:00:00'),
                                                                                      (11, 250, 20, '2024-12-01 09:00:00'),
                                                                                      (12, 2,   10, '2024-09-10 16:00:00');   -- LOW STOCK

-- ==================== ORDERS ====================
INSERT INTO orders (customer_id, total_amount, status, created_at) VALUES
                                                                       (1,  4298.00,  'DELIVERED', '2024-11-10 14:23:00'),
                                                                       (2,  799.00,   'DELIVERED', '2024-11-12 10:45:00'),
                                                                       (1,  3499.00,  'SHIPPED',   '2024-11-28 09:10:00'),
                                                                       (3,  5497.00,  'CONFIRMED', '2024-12-01 16:30:00'),
                                                                       (4,  249.00,   'DELIVERED', '2024-11-05 11:00:00'),
                                                                       (5,  4698.00,  'PENDING',   '2024-12-03 08:20:00'),
                                                                       (2,  1899.00,  'DELIVERED', '2024-10-20 15:00:00'),
                                                                       (6,  8797.00,  'CONFIRMED', '2024-12-02 13:45:00'),
                                                                       (7,  1599.00,  'CANCELLED', '2024-11-25 17:00:00'),
                                                                       (8,  3298.00,  'SHIPPED',   '2024-12-01 10:00:00');

-- ==================== ORDER ITEMS ====================
INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
                                                                         -- Order 1: Arun — Mouse + USB-C Hub
                                                                         (1,  1, 1, 799.00),
                                                                         (1,  3, 1, 1299.00),  -- line_total: 799 + 1299 = 2098... let me fix amounts
                                                                         -- Order 2: Priya — Mouse
                                                                         (2,  1, 1, 799.00),
                                                                         -- Order 3: Arun — Keyboard
                                                                         (3,  2, 1, 3499.00),
                                                                         -- Order 4: Ravi — Keyboard + Mouse
                                                                         (4,  2, 1, 3499.00),
                                                                         (4,  1, 1, 799.00),   -- 3499 + 799 = 4298... adjust order total
                                                                         -- Order 5: Neha — Notebook
                                                                         (5,  6, 1, 249.00),
                                                                         -- Order 6: Suresh — Webcam + Mouse
                                                                         (6,  5, 1, 2199.00),
                                                                         (6,  1, 1, 799.00),   -- 2199 + 799 = 2998... adjust
                                                                         -- Order 7: Priya — Monitor Light
                                                                         (7,  9, 1, 1899.00),
                                                                         -- Order 8: Anita — Keyboard + Speaker
                                                                         (8,  2, 1, 3499.00),
                                                                         (8,  10, 1, 2499.00), -- 3499 + 2499 = 5998... adjust
                                                                         -- Order 9: Vikram — Laptop Stand (cancelled)
                                                                         (9,  4, 1, 1599.00),
                                                                         -- Order 10: Meera — USB-C Hub + Notebook x2
                                                                         (10, 3, 1, 1299.00),
                                                                         (10, 6, 2, 249.00);   -- 1299 + 498 = 1797... adjust

-- Fix order totals to match line items
UPDATE orders SET total_amount = 2098.00 WHERE id = 1;
UPDATE orders SET total_amount = 799.00   WHERE id = 2;
UPDATE orders SET total_amount = 3499.00  WHERE id = 3;
UPDATE orders SET total_amount = 4298.00  WHERE id = 4;
UPDATE orders SET total_amount = 249.00   WHERE id = 5;
UPDATE orders SET total_amount = 2998.00  WHERE id = 6;
UPDATE orders SET total_amount = 1899.00  WHERE id = 7;
UPDATE orders SET total_amount = 5998.00  WHERE id = 8;
UPDATE orders SET total_amount = 1599.00  WHERE id = 9;
UPDATE orders SET total_amount = 1797.00  WHERE id = 10;

-- ==================== PAYMENTS ====================
INSERT INTO payments (order_id, amount, payment_method, status, payment_date) VALUES
                                                                                  (1,  2098.00,  'CREDIT_CARD',  'SUCCESS',  '2024-11-10 14:23:05'),
                                                                                  (2,  799.00,   'UPI',          'SUCCESS',  '2024-11-12 10:45:10'),
                                                                                  (3,  3499.00,  'DEBIT_CARD',   'SUCCESS',  '2024-11-28 09:10:15'),
                                                                                  (4,  4298.00,  'NET_BANKING',  'SUCCESS',  '2024-12-01 16:30:20'),
                                                                                  (5,  249.00,   'UPI',          'SUCCESS',  '2024-11-05 11:00:05'),
                                                                                  (6,  2998.00,  'CREDIT_CARD',  'PENDING',  '2024-12-03 08:20:10'),
                                                                                  (7,  1899.00,  'CREDIT_CARD',  'SUCCESS',  '2024-10-20 15:00:05'),
                                                                                  (8,  5998.00,  'NET_BANKING',  'SUCCESS',  '2024-12-02 13:45:30'),
                                                                                  (9,  1599.00,  'UPI',          'REFUNDED', '2024-11-25 17:00:05'),
                                                                                  (10, 1797.00,  'DEBIT_CARD',   'SUCCESS',  '2024-12-01 10:00:10');Ï