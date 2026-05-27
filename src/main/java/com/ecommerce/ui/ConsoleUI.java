package com.ecommerce.ui;

import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import com.ecommerce.service.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Menu-driven console interface with clear navigation and error feedback.
 * All user I/O is centralized here — services never touch System.in/out.
 */
public class ConsoleUI {

    private static final String SEPARATOR =
            "═══════════════════════════════════════════════════════════════════";
    private static final String THIN_SEP =
            "───────────────────────────────────────────────────────────────────";

    private final Scanner scanner;
    private final ProductService productService;
    private final CustomerService customerService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final AnalyticsService analyticsService;
    private final InvoiceGenerator invoiceGenerator;

    // Session cart
    private final List<CartItem> cart = new ArrayList<>();

    public ConsoleUI(ProductService productService,
                     CustomerService customerService,
                     OrderService orderService,
                     PaymentService paymentService,
                     InventoryService inventoryService,
                     AnalyticsService analyticsService,
                     InvoiceGenerator invoiceGenerator) {

        this.scanner          = new Scanner(System.in);
        this.productService   = productService;
        this.customerService  = customerService;
        this.orderService     = orderService;
        this.paymentService   = paymentService;
        this.inventoryService = inventoryService;
        this.analyticsService = analyticsService;
        this.invoiceGenerator = invoiceGenerator;
    }

    // ================================================================
    //  MAIN LOOP
    // ================================================================

    public void start() {
        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1:  productMenu();           break;
                    case 2:  customerMenu();          break;
                    case 3:  orderMenu();             break;
                    case 4:  inventoryMenu();         break;
                    case 5:  analyticsMenu();         break;
                    case 6:  paymentMenu();           break;
                    case 0:
                        running = false;
                        System.out.println("\n" + SEPARATOR);
                        System.out.println("  Shutting down E-Commerce OMS... Goodbye!");
                        System.out.println(SEPARATOR);
                        break;
                    default:
                        System.out.println("  ⚠ Invalid choice. Please try again.");
                }
            } catch (NoSuchElementException e) {
                // Handle Ctrl+D / EOF
                System.out.println("\n  Input closed. Exiting...");
                running = false;
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n╔" + SEPARATOR + "╗");
        System.out.println("║           E-COMMERCE ORDER MANAGEMENT SYSTEM                      ║");
        System.out.println("╠" + SEPARATOR + "╣");
        System.out.println("║  1. Product Management                                            ║");
        System.out.println("║  2. Customer Management                                           ║");
        System.out.println("║  3. Order Management  (Place, View, Update)                       ║");
        System.out.println("║  4. Inventory Management                                          ║");
        System.out.println("║  5. Analytics & Reports                                           ║");
        System.out.println("║  6. Payment Management                                            ║");
        System.out.println("║  0. Exit                                                          ║");
        System.out.println("╚" + SEPARATOR + "╝");
    }

    // ================================================================
    //  PRODUCT MENU
    // ================================================================

    private void productMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  PRODUCT MANAGEMENT                                            │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. List All Products       4. Search by Name                  │");
            System.out.println("│  2. View Product Details    5. Update Product                  │");
            System.out.println("│  3. List by Category        6. Delete Product                  │");
            System.out.println("│  0. Back                                                       │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: listProducts();           break;
                    case 2: viewProductDetails();     break;
                    case 3: listProductsByCategory(); break;
                    case 4: searchProducts();         break;
                    case 5: updateProduct();          break;
                    case 6: deleteProduct();          break;
                    case 0: back = true;              break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void listProducts() throws DataAccessException {
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("  No products found.");
            return;
        }
        System.out.println("\n  " + String.format("%-4s %-30s %-12s %-15s %-10s",
                "ID", "Name", "Price", "Category", "Desc"));
        System.out.println("  " + THIN_SEP);
        for (Product p : products) {
            String desc = p.getDescription() != null && p.getDescription().length() > 30
                    ? p.getDescription().substring(0, 27) + "..."
                    : (p.getDescription() != null ? p.getDescription() : "");
            System.out.printf("  %-4d %-30s ₹%-11.2f %-15s %s%n",
                    p.getId(), p.getName(), p.getPrice(), p.getCategory(), desc);
        }
        System.out.println("  " + THIN_SEP);
        System.out.println("  Total: " + products.size() + " product(s)");
    }

    private void viewProductDetails() throws DataAccessException {
        int id = readInt("  Enter Product ID: ");
        Product p = productService.getProduct(id)
                .orElse(null);
        if (p == null) {
            System.out.println("  ⚠ Product not found with ID: " + id);
            return;
        }
        System.out.println("\n  ┌─ Product Details ───────────────────");
        System.out.println("  │ ID:          " + p.getId());
        System.out.println("  │ Name:        " + p.getName());
        System.out.println("  │ Price:       ₹" + String.format("%.2f", p.getPrice()));
        System.out.println("  │ Category:    " + p.getCategory());
        System.out.println("  │ Description: " + p.getDescription());
        System.out.println("  │ Created:     " + p.getCreatedAt());

        // Show stock info
        inventoryService.getByProduct(id).ifPresent(inv ->
                System.out.println("  │ Stock:       " + inv.getQuantity()
                        + " (threshold: " + inv.getLowStockThreshold()
                        + (inv.isLowStock() ? " ⚠ LOW" : " ✓") + ")"));
        System.out.println("  └─────────────────────────────────────");
    }

    private void listProductsByCategory() throws DataAccessException {
        List<String> categories = productService.getCategories();
        if (categories.isEmpty()) {
            System.out.println("  No categories found.");
            return;
        }
        System.out.println("  Available categories: " + String.join(", ", categories));
        String cat = readString("  Enter category: ");
        List<Product> products = productService.getByCategory(cat);
        if (products.isEmpty()) {
            System.out.println("  No products found in category: " + cat);
            return;
        }
        System.out.println("\n  " + String.format("%-4s %-30s %-12s", "ID", "Name", "Price"));
        System.out.println("  " + THIN_SEP);
        products.forEach(p ->
                System.out.printf("  %-4d %-30s ₹%.2f%n", p.getId(), p.getName(), p.getPrice()));
    }

    private void searchProducts() throws DataAccessException {
        String keyword = readString("  Enter search keyword: ");
        List<Product> results = productService.searchProducts(keyword);
        if (results.isEmpty()) {
            System.out.println("  No products matching '" + keyword + "'.");
            return;
        }
        System.out.println("  Found " + results.size() + " product(s):");
        results.forEach(p ->
                System.out.printf("  %-4d %-30s ₹%.2f  [%s]%n",
                        p.getId(), p.getName(), p.getPrice(), p.getCategory()));
    }

    private void updateProduct() throws DataAccessException, ValidationException {
        int id = readInt("  Enter Product ID to update: ");
        Product p = productService.getProduct(id).orElse(null);
        if (p == null) {
            System.out.println("  ⚠ Product not found.");
            return;
        }
        System.out.println("  Current name: " + p.getName() + " (press Enter to keep)");
        String name = readStringOptional("  New name: ");
        if (name.isEmpty()) name = p.getName();

        System.out.println("  Current price: ₹" + p.getPrice() + " (press Enter to keep)");
        String priceStr = readStringOptional("  New price: ");
        BigDecimal price = priceStr.isEmpty() ? p.getPrice() : new BigDecimal(priceStr);

        System.out.println("  Current category: " + p.getCategory() + " (press Enter to keep)");
        String category = readStringOptional("  New category: ");
        if (category.isEmpty()) category = p.getCategory();

        System.out.println("  Current description: " + p.getDescription() + " (press Enter to keep)");
        String desc = readStringOptional("  New description: ");
        if (desc.isEmpty()) desc = p.getDescription();

        p.setName(name);
        p.setPrice(price);
        p.setCategory(category);
        p.setDescription(desc);

        if (productService.updateProduct(p)) {
            System.out.println("  ✓ Product updated successfully.");
        } else {
            System.out.println("  ⚠ Update failed.");
        }
    }

    private void deleteProduct() throws DataAccessException {
        int id = readInt("  Enter Product ID to delete: ");
        String confirm = readString("  Are you sure? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }
        if (productService.deleteProduct(id)) {
            System.out.println("  ✓ Product deleted.");
        } else {
            System.out.println("  ⚠ Product not found or cannot be deleted.");
        }
    }

    // ================================================================
    //  CUSTOMER MENU
    // ================================================================

    private void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  CUSTOMER MANAGEMENT                                           │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. List All Customers      4. Update Customer                 │");
            System.out.println("│  2. View Customer Details   5. Delete Customer                 │");
            System.out.println("│  3. Add New Customer        0. Back                            │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: listCustomers();        break;
                    case 2: viewCustomerDetails();  break;
                    case 3: addCustomer();          break;
                    case 4: updateCustomer();       break;
                    case 5: deleteCustomer();       break;
                    case 0: back = true;            break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void listCustomers() throws DataAccessException {
        List<Customer> customers = customerService.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("  No customers found.");
            return;
        }
        System.out.println("\n  " + String.format("%-4s %-25s %-30s %-15s", "ID", "Name", "Email", "Phone"));
        System.out.println("  " + THIN_SEP);
        customers.forEach(c ->
                System.out.printf("  %-4d %-25s %-30s %-15s%n",
                        c.getId(), c.getFullName(), c.getEmail(),
                        c.getPhone() != null ? c.getPhone() : ""));
        System.out.println("  Total: " + customers.size() + " customer(s)");
    }

    private void viewCustomerDetails() throws DataAccessException {
        int id = readInt("  Enter Customer ID: ");
        Customer c = customerService.getCustomer(id).orElse(null);
        if (c == null) {
            System.out.println("  ⚠ Customer not found.");
            return;
        }
        System.out.println("\n  ┌─ Customer Details ──────────────────");
        System.out.println("  │ ID:       " + c.getId());
        System.out.println("  │ Name:     " + c.getFullName());
        System.out.println("  │ Email:    " + c.getEmail());
        System.out.println("  │ Phone:    " + c.getPhone());
        System.out.println("  │ Address:  " + c.getAddress());
        System.out.println("  │ Created:  " + c.getCreatedAt());

        // Show order count
        List<Order> orders = orderService.getOrdersByCustomer(id);
        System.out.println("  │ Orders:   " + orders.size() + " total");
        System.out.println("  └─────────────────────────────────────");
    }

    private void addCustomer() throws DataAccessException, ValidationException {
        System.out.println("  ── Add New Customer ──");
        String firstName = readString("  First Name: ");
        String lastName  = readString("  Last Name: ");
        String email     = readString("  Email: ");
        String phone     = readStringOptional("  Phone (optional): ");
        String address   = readStringOptional("  Address (optional): ");

        Customer c = customerService.addCustomer(firstName, lastName, email,
                phone.isEmpty() ? null : phone,
                address.isEmpty() ? null : address);
        System.out.println("  ✓ Customer created. ID: " + c.getId());
    }

    private void updateCustomer() throws DataAccessException, ValidationException {
        int id = readInt("  Enter Customer ID: ");
        Customer c = customerService.getCustomer(id).orElse(null);
        if (c == null) {
            System.out.println("  ⚠ Customer not found.");
            return;
        }
        System.out.println("  Current first name: " + c.getFirstName() + " (Enter to keep)");
        String fn = readStringOptional("  New first name: ");
        if (!fn.isEmpty()) c.setFirstName(fn);

        System.out.println("  Current last name: " + c.getLastName() + " (Enter to keep)");
        String ln = readStringOptional("  New last name: ");
        if (!ln.isEmpty()) c.setLastName(ln);

        System.out.println("  Current email: " + c.getEmail() + " (Enter to keep)");
        String em = readStringOptional("  New email: ");
        if (!em.isEmpty()) c.setEmail(em);

        System.out.println("  Current phone: " + c.getPhone() + " (Enter to keep)");
        String ph = readStringOptional("  New phone: ");
        if (!ph.isEmpty()) c.setPhone(ph);

        System.out.println("  Current address: " + c.getAddress() + " (Enter to keep)");
        String addr = readStringOptional("  New address: ");
        if (!addr.isEmpty()) c.setAddress(addr);

        if (customerService.updateCustomer(c)) {
            System.out.println("  ✓ Customer updated.");
        } else {
            System.out.println("  ⚠ Update failed.");
        }
    }

    private void deleteCustomer() throws DataAccessException {
        int id = readInt("  Enter Customer ID: ");
        String confirm = readString("  Are you sure? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }
        if (customerService.deleteCustomer(id)) {
            System.out.println("  ✓ Customer deleted.");
        } else {
            System.out.println("  ⚠ Customer not found or has existing orders.");
        }
    }

    // ================================================================
    //  ORDER MENU  (with cart)
    // ================================================================

    private void orderMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  ORDER MANAGEMENT                                              │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. Place New Order (Cart)   4. Update Order Status            │");
            System.out.println("│  2. View Order Details       5. List Orders by Status          │");
            System.out.println("│  3. List Orders by Customer  0. Back                           │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: placeOrderFlow();          break;
                    case 2: viewOrderDetails();        break;
                    case 3: listOrdersByCustomer();    break;
                    case 4: updateOrderStatus();       break;
                    case 5: listOrdersByStatus();      break;
                    case 0: back = true;               break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void placeOrderFlow() {
        System.out.println("\n  ══ PLACE NEW ORDER ══");

        // Step 1: Select customer
        int customerId = readInt("  Enter Customer ID: ");
        try {
            if (customerService.getCustomer(customerId).isEmpty()) {
                System.out.println("  ⚠ Customer not found with ID: " + customerId);
                return;
            }
        } catch (DataAccessException e) {
            handleError(e);
            return;
        }

        // Step 2: Build cart
        cart.clear();
        boolean adding = true;
        while (adding) {
            System.out.println("\n  ── Shopping Cart ──");
            if (cart.isEmpty()) {
                System.out.println("  (empty)");
            } else {
                System.out.printf("  %-4s %-30s %-8s %-12s %-12s%n",
                        "#", "Product", "Qty", "Unit Price", "Line Total");
                System.out.println("  " + THIN_SEP);
                cart.forEach(item ->
                        System.out.printf("  %-4d %-30s %-8d ₹%-12.2f ₹%.2f%n",
                                item.getProductId(), item.getProductName(),
                                item.getQuantity(), item.getUnitPrice(), item.getLineTotal()));

                BigDecimal cartTotal = cart.stream()
                        .map(CartItem::getLineTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                System.out.println("  " + THIN_SEP);
                System.out.printf("  Cart Total: ₹%.2f%n", cartTotal);
            }

            System.out.println("\n  [1] Add Item  [2] Remove Item  [3] Clear Cart  [4] Checkout  [0] Cancel");
            int action = readInt("  Action: ");

            switch (action) {
                case 1:
                    addProductToCart();
                    break;
                case 2:
                    removeCartItem();
                    break;
                case 3:
                    cart.clear();
                    System.out.println("  Cart cleared.");
                    break;
                case 4:
                    adding = false;
                    break;
                case 0:
                    cart.clear();
                    System.out.println("  Order cancelled.");
                    return;
                default:
                    System.out.println("  ⚠ Invalid action.");
            }
        }

        if (cart.isEmpty()) {
            System.out.println("  ⚠ Cart is empty. Cannot place order.");
            return;
        }

        // Step 3: Select payment method
        System.out.println("  Payment methods: " + PaymentService.getValidMethods());
        String paymentMethod = readString("  Select payment method: ").toUpperCase();

        // Step 4: Place order
        try {
            Order order = orderService.placeOrder(customerId, new ArrayList<>(cart), paymentMethod);
            cart.clear();

            System.out.println("\n  ══════════════════════════════════════════════");
            System.out.println("  ✓ ORDER PLACED SUCCESSFULLY!");
            System.out.println("  Order ID: " + order.getId());
            System.out.println("  Customer: " + order.getCustomerName());
            System.out.printf("  Total:    ₹%.2f%n", order.getTotalAmount());
            System.out.println("  Status:   " + order.getStatus());
            System.out.println("  Items:    " + order.getItems().size());
            System.out.println("  ══════════════════════════════════════════════");

            // Generate invoice
            String genInvoice = readString("  Generate invoice? (yes/no): ");
            if (genInvoice.equalsIgnoreCase("yes")) {
                String path = invoiceGenerator.generateInvoice(order);
                System.out.println("  ✓ Invoice saved to: " + path);
            }

        } catch (Exception e) {
            cart.clear();
            handleError(e);
        }
    }

    private void addProductToCart() {
        try {
            int productId = readInt("  Enter Product ID: ");
            Product product = productService.getProduct(productId).orElse(null);
            if (product == null) {
                System.out.println("  ⚠ Product not found.");
                return;
            }

            // Check stock
            Optional<Inventory> invOpt = inventoryService.getByProduct(productId);
            int available = invOpt.map(Inventory::getQuantity).orElse(0);

            System.out.println("  Product: " + product.getName() + " | Price: ₹"
                    + String.format("%.2f", product.getPrice())
                    + " | Stock: " + available);

            if (available <= 0) {
                System.out.println("  ⚠ Product is out of stock.");
                return;
            }

            int qty = readInt("  Enter quantity: ");
            if (qty <= 0) {
                System.out.println("  ⚠ Quantity must be positive.");
                return;
            }
            if (qty > available) {
                System.out.println("  ⚠ Only " + available + " unit(s) available.");
                return;
            }

            // Check if already in cart — merge
            Optional<CartItem> existing = cart.stream()
                    .filter(ci -> ci.getProductId() == productId)
                    .findFirst();

            if (existing.isPresent()) {
                CartItem item = existing.get();
                int newQty = item.getQuantity() + qty;
                if (newQty > available) {
                    System.out.println("  ⚠ Total quantity (" + newQty
                            + ") exceeds stock (" + available + ").");
                    return;
                }
                item.setQuantity(newQty);
                System.out.println("  ✓ Updated cart: " + product.getName()
                        + " x" + newQty);
            } else {
                cart.add(new CartItem(product.getId(), product.getName(),
                        product.getPrice(), qty));
                System.out.println("  ✓ Added to cart: " + product.getName()
                        + " x" + qty);
            }

        } catch (DataAccessException e) {
            handleError(e);
        }
    }

    private void removeCartItem() {
        if (cart.isEmpty()) {
            System.out.println("  Cart is already empty.");
            return;
        }
        int productId = readInt("  Enter Product ID to remove: ");
        boolean removed = cart.removeIf(item -> item.getProductId() == productId);
        if (removed) {
            System.out.println("  ✓ Item removed from cart.");
        } else {
            System.out.println("  ⚠ Product not in cart.");
        }
    }

    private void viewOrderDetails() throws DataAccessException {
        int id = readInt("  Enter Order ID: ");
        Order order = orderService.getOrder(id).orElse(null);
        if (order == null) {
            System.out.println("  ⚠ Order not found.");
            return;
        }

        System.out.println("\n  ══════════════════════════════════════════════");
        System.out.println("  Order ID:    " + order.getId());
        System.out.println("  Customer:    " + order.getCustomerName()
                + " (ID: " + order.getCustomerId() + ")");
        System.out.printf("  Total:       ₹%.2f%n", order.getTotalAmount());
        System.out.println("  Status:      " + order.getStatus());
        System.out.println("  Created:     " + order.getCreatedAt());
        System.out.println("  ──────────────────────────────────────────────");
        System.out.printf("  %-4s %-30s %-6s %-12s %-12s%n",
                "#", "Product", "Qty", "Unit Price", "Line Total");
        System.out.println("  " + THIN_SEP);

        for (OrderItem item : order.getItems()) {
            System.out.printf("  %-4d %-30s %-6d ₹%-12.2f ₹%.2f%n",
                    item.getProductId(),
                    item.getProductName() != null ? item.getProductName() : "ID:" + item.getProductId(),
                    item.getQuantity(), item.getUnitPrice(), item.getLineTotal());
        }

        // Show payment info
        paymentService.getByOrder(id).ifPresent(pay -> {
            System.out.println("  ──────────────────────────────────────────────");
            System.out.println("  Payment:     " + pay.getPaymentMethod()
                    + " | " + pay.getStatus()
                    + " | ₹" + String.format("%.2f", pay.getAmount())
                    + " | " + pay.getPaymentDate());
        });

        System.out.println("  ══════════════════════════════════════════════");

        // Offer invoice generation
        String genInvoice = readString("  Generate invoice? (yes/no): ");
        if (genInvoice.equalsIgnoreCase("yes")) {
            try {
                String path = invoiceGenerator.generateInvoice(order);
                System.out.println("  ✓ Invoice saved to: " + path);
            } catch (Exception e) {
                System.out.println("  ⚠ Failed to generate invoice: " + e.getMessage());
            }
        }
    }

    private void listOrdersByCustomer() throws DataAccessException {
        int customerId = readInt("  Enter Customer ID: ");
        List<Order> orders = orderService.getOrdersByCustomer(customerId);
        if (orders.isEmpty()) {
            System.out.println("  No orders found for customer ID: " + customerId);
            return;
        }
        printOrderTable(orders);
    }

    private void listOrdersByStatus() throws DataAccessException {
        System.out.println("  Statuses: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED");
        String status = readString("  Enter status: ").toUpperCase();
        List<Order> orders = orderService.getOrdersByStatus(status);
        if (orders.isEmpty()) {
            System.out.println("  No orders with status: " + status);
            return;
        }
        printOrderTable(orders);
    }

    private void updateOrderStatus() throws DataAccessException, BusinessException {
        int orderId = readInt("  Enter Order ID: ");
        System.out.println("  Statuses: PENDING → CONFIRMED → SHIPPED → DELIVERED | CANCELLED");
        String newStatus = readString("  New status: ").toUpperCase();

        if (orderService.updateOrderStatus(orderId, newStatus)) {
            System.out.println("  ✓ Order status updated to: " + newStatus);
        } else {
            System.out.println("  ⚠ Update failed.");
        }
    }

    private void printOrderTable(List<Order> orders) {
        System.out.printf("%n  %-5s %-8s %-25s %-12s %-15s %-20s%n",
                "ID", "Cust ID", "Customer", "Total", "Status", "Created");
        System.out.println("  " + THIN_SEP);
        for (Order o : orders) {
            System.out.printf("  %-5d %-8d %-25s ₹%-12.2f %-15s %s%n",
                    o.getId(), o.getCustomerId(),
                    o.getCustomerName() != null ? o.getCustomerName() : "N/A",
                    o.getTotalAmount(), o.getStatus(), o.getCreatedAt());
        }
        System.out.println("  Total: " + orders.size() + " order(s)");
    }

    // ================================================================
    //  INVENTORY MENU
    // ================================================================

    private void inventoryMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  INVENTORY MANAGEMENT                                          │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. View All Inventory      3. Restock Product                 │");
            System.out.println("│  2. Low Stock Report        0. Back                            │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: listInventory();      break;
                    case 2: lowStockReport();     break;
                    case 3: restockProduct();     break;
                    case 0: back = true;          break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void listInventory() throws DataAccessException {
        List<Inventory> items = inventoryService.getAll();
        if (items.isEmpty()) {
            System.out.println("  No inventory records.");
            return;
        }
        System.out.printf("%n  %-5s %-30s %-8s %-10s %-8s%n",
                "PID", "Product", "Stock", "Threshold", "Status");
        System.out.println("  " + THIN_SEP);
        for (Inventory inv : items) {
            String status = inv.isLowStock() ? "⚠ LOW" : "✓ OK";
            System.out.printf("  %-5d %-30s %-8d %-10d %s%n",
                    inv.getProductId(),
                    inv.getProductName() != null ? inv.getProductName() : "N/A",
                    inv.getQuantity(), inv.getLowStockThreshold(), status);
        }
    }

    private void lowStockReport() throws DataAccessException {
        analyticsService.printLowStockReport();

        // Offer export
        String export = readStringOptional("  Export to file? (yes/no): ");
        if (export.equalsIgnoreCase("yes")) {
            try {
                List<Inventory> items = analyticsService.getLowStockItems();
                String path = invoiceGenerator.exportLowStockReport(items);
                System.out.println("  ✓ Report saved to: " + path);
            } catch (Exception e) {
                System.out.println("  ⚠ Export failed: " + e.getMessage());
            }
        }
    }

    private void restockProduct() throws DataAccessException, ValidationException {
        int productId = readInt("  Enter Product ID: ");
        int qty = readInt("  Enter quantity to add: ");
        if (inventoryService.restock(productId, qty)) {
            System.out.println("  ✓ Stock updated.");
            inventoryService.getByProduct(productId).ifPresent(inv ->
                    System.out.println("  New stock level: " + inv.getQuantity()));
        } else {
            System.out.println("  ⚠ Restock failed. Product may not have an inventory record.");
        }
    }

    // ================================================================
    //  ANALYTICS MENU
    // ================================================================

    private void analyticsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  ANALYTICS & REPORTS                                           │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. Sales by Product           4. Order Summary by Status      │");
            System.out.println("│  2. Running Sales Total        5. Export Sales Report (CSV)    │");
            System.out.println("│  3. Customer Ranking           0. Back                         │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: analyticsService.printSalesByProduct();      break;
                    case 2: analyticsService.printRunningSalesTotal();   break;
                    case 3: analyticsService.printCustomerRanking();     break;
                    case 4: analyticsService.printOrderSummaryByStatus();break;
                    case 5: exportSalesCSV();                            break;
                    case 0: back = true;                                 break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void exportSalesCSV() {
        try {
            String path = invoiceGenerator.exportSalesReport(
                    analyticsService.getSalesByProduct(),
                    analyticsService.getRunningSalesTotal(),
                    analyticsService.getCustomerRanking());
            System.out.println("  ✓ Sales report exported to: " + path);
        } catch (Exception e) {
            System.out.println("  ⚠ Export failed: " + e.getMessage());
        }
    }

    // ================================================================
    //  PAYMENT MENU
    // ================================================================

    private void paymentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌" + THIN_SEP + "┐");
            System.out.println("│  PAYMENT MANAGEMENT                                            │");
            System.out.println("├" + THIN_SEP + "┤");
            System.out.println("│  1. View Payment by Order ID   3. Update Payment Status        │");
            System.out.println("│  2. List Payments by Status    0. Back                         │");
            System.out.println("└" + THIN_SEP + "┘");

            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: viewPaymentByOrder();      break;
                    case 2: listPaymentsByStatus();    break;
                    case 3: updatePaymentStatus();     break;
                    case 0: back = true;               break;
                    default: System.out.println("  ⚠ Invalid choice.");
                }
            } catch (Exception e) {
                handleError(e);
            }
        }
    }

    private void viewPaymentByOrder() throws DataAccessException {
        int orderId = readInt("  Enter Order ID: ");
        Payment pay = paymentService.getByOrder(orderId).orElse(null);
        if (pay == null) {
            System.out.println("  ⚠ No payment found for order ID: " + orderId);
            return;
        }
        System.out.println("\n  ┌─ Payment Details ───────────────────");
        System.out.println("  │ ID:            " + pay.getId());
        System.out.println("  │ Order ID:      " + pay.getOrderId());
        System.out.printf("  │ Amount:        ₹%.2f%n", pay.getAmount());
        System.out.println("  │ Method:        " + pay.getPaymentMethod());
        System.out.println("  │ Status:        " + pay.getStatus());
        System.out.println("  │ Payment Date:  " + pay.getPaymentDate());
        System.out.println("  └─────────────────────────────────────");
    }

    private void listPaymentsByStatus() throws DataAccessException {
        System.out.println("  Statuses: PENDING, SUCCESS, FAILED, REFUNDED");
        String status = readString("  Enter status: ").toUpperCase();
        List<Payment> payments = paymentService.getByStatus(status);
        if (payments.isEmpty()) {
            System.out.println("  No payments with status: " + status);
            return;
        }
        System.out.printf("%n  %-5s %-10s %-15s %-15s %-12s %-20s%n",
                "ID", "Order ID", "Amount", "Method", "Status", "Date");
        System.out.println("  " + THIN_SEP);
        payments.forEach(p ->
                System.out.printf("  %-5d %-10d ₹%-14.2f %-15s %-12s %s%n",
                        p.getId(), p.getOrderId(), p.getAmount(),
                        p.getPaymentMethod(), p.getStatus(), p.getPaymentDate()));
    }

    private void updatePaymentStatus() throws DataAccessException {
        int paymentId = readInt("  Enter Payment ID: ");
        System.out.println("  Statuses: PENDING, SUCCESS, FAILED, REFUNDED");
        String status = readString("  New status: ").toUpperCase();
        try {
            if (paymentService.updateStatus(paymentId, status)) {
                System.out.println("  ✓ Payment status updated.");
            } else {
                System.out.println("  ⚠ Payment not found.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("  ⚠ " + e.getMessage());
        }
    }

    // ================================================================
    //  INPUT HELPERS
    // ================================================================

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Please enter a valid number.");
            } catch (NoSuchElementException e) {
                throw e; // propagate EOF
            }
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readStringOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ================================================================
    //  ERROR HANDLING
    // ================================================================

    private void handleError(Exception e) {
        if (e instanceof ValidationException) {
            System.out.println("  ⚠ Validation Error: " + e.getMessage());
        } else if (e instanceof InsufficientStockException) {
            InsufficientStockException ise = (InsufficientStockException) e;
            System.out.println("  ⚠ Insufficient Stock: Product ID " + ise.getProductId()
                    + " — requested " + ise.getRequested()
                    + ", available " + ise.getAvailable());
        } else if (e instanceof PaymentFailedException) {
            System.out.println("  ⚠ Payment Failed: " + e.getMessage());
        } else if (e instanceof BusinessException) {
            System.out.println("  ⚠ Business Error: " + e.getMessage());
        } else if (e instanceof DataAccessException) {
            System.out.println("  ⚠ Database Error: " + e.getMessage());
            System.out.println("    Cause: " + e.getCause().getMessage());
        } else {
            System.out.println("  ⚠ Unexpected Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}