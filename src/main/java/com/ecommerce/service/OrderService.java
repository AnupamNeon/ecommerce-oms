package com.ecommerce.service;

import com.ecommerce.dao.*;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import com.ecommerce.util.DBConnectionPool;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Core service handling order placement with full transaction management.
 * Order creation, stock deduction, and payment creation are atomic.
 */
public class OrderService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"
    );

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final InventoryDAO inventoryDAO;
    private final PaymentDAO paymentDAO;
    private final CustomerDAO customerDAO;
    private final ProductDAO productDAO;

    public OrderService() {
        this.orderDAO     = new OrderDAO();
        this.orderItemDAO = new OrderItemDAO();
        this.inventoryDAO = new InventoryDAO();
        this.paymentDAO   = new PaymentDAO();
        this.customerDAO  = new CustomerDAO();
        this.productDAO   = new ProductDAO();
    }

    /**
     * Places an order atomically:
     *   1. Validate customer exists
     *   2. Validate all products exist & have sufficient stock
     *   3. Calculate total
     *   4. Insert order
     *   5. Insert order items
     *   6. Deduct stock for each item
     *   7. Create payment
     *   8. Commit (or rollback on any failure)
     *
     * @return the created Order with items populated
     */
    public Order placeOrder(int customerId, List<CartItem> cartItems, String paymentMethod)
            throws BusinessException, DataAccessException {

        // ---- Pre-transaction validation ----
        validatePlaceOrderInput(customerId, cartItems, paymentMethod);

        // Verify customer exists
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new BusinessException(
                        "BIZ_005", "Customer not found with ID: " + customerId));

        // Verify products exist & build price map
        List<CartItem> validatedItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = productDAO.findById(cartItem.getProductId())
                    .orElseThrow(() -> new BusinessException(
                            "BIZ_006", "Product not found with ID: " + cartItem.getProductId()));

            // Use the DB price (not the cart price) for security
            CartItem validated = new CartItem(
                    product.getId(), product.getName(), product.getPrice(), cartItem.getQuantity());
            validatedItems.add(validated);
        }

        // Check stock for all items BEFORE starting transaction
        for (CartItem item : validatedItems) {
            Inventory inv = inventoryDAO.findByProduct(item.getProductId())
                    .orElseThrow(() -> new InsufficientStockException(
                            item.getProductId(), item.getQuantity(), 0));
            if (inv.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                        item.getProductId(), item.getQuantity(), inv.getQuantity());
            }
        }

        // Calculate total using Streams
        BigDecimal totalAmount = validatedItems.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // ---- Begin Transaction ----
        Connection conn = null;
        try {
            conn = DBConnectionPool.getConnection();
            conn.setAutoCommit(false);

            // 1. Insert Order
            Order order = new Order(customerId, totalAmount, "PENDING");
            order = orderDAO.insert(conn, order);

            // 2. Insert Order Items & Deduct Stock
            for (CartItem item : validatedItems) {
                OrderItem oi = new OrderItem(item.getProductId(), item.getQuantity(), item.getUnitPrice());
                oi.setOrderId(order.getId());
                oi.setProductName(item.getProductName());
                orderItemDAO.insert(conn, oi);
                order.addItem(oi);

                // Deduct stock atomically
                boolean deducted = inventoryDAO.deductStock(conn, item.getProductId(), item.getQuantity());
                if (!deducted) {
                    throw new InsufficientStockException(
                            item.getProductId(), item.getQuantity(), 0);
                }
            }

            // 3. Create Payment
            Payment payment = new Payment(order.getId(), totalAmount, paymentMethod, "SUCCESS");
            paymentDAO.insert(conn, payment);

            // ---- Commit ----
            conn.commit();

            // Populate transient fields for display
            order.setCustomerName(customer.getFullName());
            System.out.println("[OrderService] Order placed successfully. Order ID: " + order.getId()
                    + " | Total: ₹" + totalAmount);

            return order;

        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (DataAccessException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("DAO_008",
                    "Order placement failed — transaction rolled back.", e);
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DataAccessException("DAO_009",
                    "Connection error during order placement — transaction rolled back.", e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                try { conn.close(); }           catch (SQLException ignored) {}
            }
        }
    }

    public Optional<Order> getOrder(int id) throws DataAccessException {
        Optional<Order> opt = orderDAO.findById(id);
        opt.ifPresent(order -> {
            try {
                List<OrderItem> items = orderItemDAO.findByOrder(order.getId());
                order.setItems(items);
            } catch (DataAccessException e) {
                System.err.println("[OrderService] Warning: Could not load items for order " + order.getId());
            }
        });
        return opt;
    }

    public List<Order> getOrdersByCustomer(int customerId) throws DataAccessException {
        return orderDAO.findByCustomer(customerId);
    }

    public List<Order> getAllOrders() throws DataAccessException {
        return orderDAO.findAll();
    }

    public List<Order> getOrdersByStatus(String status) throws DataAccessException {
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }
        return orderDAO.findByStatus(status);
    }

    public boolean updateOrderStatus(int orderId, String newStatus)
            throws DataAccessException, BusinessException {

        if (!VALID_STATUSES.contains(newStatus)) {
            throw new BusinessException("BIZ_007", "Invalid order status: " + newStatus);
        }

        Order order = orderDAO.findById(orderId)
                .orElseThrow(() -> new BusinessException(
                        "BIZ_008", "Order not found with ID: " + orderId));

        // Validate state transition
        validateStatusTransition(order.getStatus(), newStatus);

        return orderDAO.updateStatus(orderId, newStatus);
    }

    // --- Helpers ---

    private void validatePlaceOrderInput(int customerId, List<CartItem> cartItems, String paymentMethod)
            throws ValidationException {

        if (customerId <= 0) {
            throw new ValidationException("Invalid customer ID: " + customerId);
        }
        if (cartItems == null || cartItems.isEmpty()) {
            throw new ValidationException("Cart cannot be empty.");
        }
        for (CartItem item : cartItems) {
            if (item.getProductId() <= 0) {
                throw new ValidationException("Invalid product ID in cart: " + item.getProductId());
            }
            if (item.getQuantity() <= 0) {
                throw new ValidationException("Quantity must be positive for product ID: " + item.getProductId());
            }
            if (item.getQuantity() > 1000) {
                throw new ValidationException("Quantity exceeds limit (1000) for product ID: " + item.getProductId());
            }
        }
        if (!PaymentService.isValidMethod(paymentMethod)) {
            throw new ValidationException(
                    "Invalid payment method: " + paymentMethod +
                            ". Valid methods: " + PaymentService.getValidMethods());
        }
    }

    private void validateStatusTransition(String current, String target) throws BusinessException {
        // Simple state machine
        if (current.equals("CANCELLED")) {
            throw new BusinessException("BIZ_009",
                    "Cannot change status of a CANCELLED order.");
        }
        if (current.equals("DELIVERED") && !target.equals("CANCELLED")) {
            throw new BusinessException("BIZ_010",
                    "DELIVERED orders can only be transitioned to CANCELLED (for returns).");
        }
        if (current.equals(target)) {
            throw new BusinessException("BIZ_011",
                    "Order is already in " + target + " status.");
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                System.out.println("[OrderService] Transaction rolled back.");
            } catch (SQLException e) {
                System.err.println("[OrderService] Failed to rollback transaction: " + e.getMessage());
            }
        }
    }
}