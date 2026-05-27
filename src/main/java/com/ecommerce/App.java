package com.ecommerce;

import com.ecommerce.service.*;
import com.ecommerce.ui.ConsoleUI;
import com.ecommerce.util.DBConnectionPool;

/**
 * Application entry point.
 * Wires up all layers manually (no DI container).
 * Ensures graceful shutdown of resources.
 */
public class App {

    public static void main(String[] args) {
        System.out.println();
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("   E-COMMERCE ORDER MANAGEMENT SYSTEM  v1.0.0");
        System.out.println("   Database: MySQL 8.0+  |  Pool: HikariCP  |  JDBC");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println();

        try {
            // --- Wire up layers (manual DI) ---
            // DAOs
            com.ecommerce.dao.ProductDAO   productDAO   = new com.ecommerce.dao.ProductDAO();
            com.ecommerce.dao.CustomerDAO  customerDAO  = new com.ecommerce.dao.CustomerDAO();
            com.ecommerce.dao.OrderDAO     orderDAO     = new com.ecommerce.dao.OrderDAO();
            com.ecommerce.dao.OrderItemDAO orderItemDAO = new com.ecommerce.dao.OrderItemDAO();
            com.ecommerce.dao.PaymentDAO   paymentDAO   = new com.ecommerce.dao.PaymentDAO();
            com.ecommerce.dao.InventoryDAO inventoryDAO = new com.ecommerce.dao.InventoryDAO();

            // Services
            ProductService   productService   = new ProductService(productDAO);
            CustomerService  customerService  = new CustomerService(customerDAO);
            InventoryService inventoryService = new InventoryService(inventoryDAO);
            PaymentService   paymentService   = new PaymentService(paymentDAO);
            OrderService     orderService     = new OrderService();   // creates its own DAOs internally
            AnalyticsService analyticsService = new AnalyticsService();
            InvoiceGenerator invoiceGenerator = new InvoiceGenerator();

            // UI
            ConsoleUI ui = new ConsoleUI(
                    productService,
                    customerService,
                    orderService,
                    paymentService,
                    inventoryService,
                    analyticsService,
                    invoiceGenerator
            );

            // Start the application
            ui.start();

        } catch (Exception e) {
            System.err.println("\n  ✗ Fatal error during startup: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Graceful shutdown — close connection pool
            DBConnectionPool.shutdown();
        }
    }
}