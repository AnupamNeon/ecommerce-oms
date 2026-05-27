package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.OrderItem;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDAO {

    private static final String INSERT =
            "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
    private static final String FIND_BY_ORDER =
            "SELECT oi.*, p.name AS product_name " +
                    "FROM order_items oi JOIN products p ON oi.product_id = p.id " +
                    "WHERE oi.order_id = ?";
    private static final String FIND_BY_PRODUCT =
            "SELECT oi.*, p.name AS product_name " +
                    "FROM order_items oi JOIN products p ON oi.product_id = p.id " +
                    "WHERE oi.product_id = ? ORDER BY oi.order_id DESC";
    private static final String SALES_BY_PRODUCT =
            "SELECT p.name AS product_name, " +
                    "       SUM(oi.quantity) AS total_qty, " +
                    "       SUM(oi.quantity * oi.unit_price) AS total_revenue " +
                    "FROM order_items oi " +
                    "  JOIN products p ON oi.product_id = p.id " +
                    "  JOIN orders o ON oi.order_id = o.id " +
                    "WHERE o.status != 'CANCELLED' " +
                    "GROUP BY p.name " +
                    "ORDER BY total_revenue DESC";

    // --- Uses passed Connection for transaction participation ---
    public OrderItem insert(Connection conn, OrderItem item) throws DataAccessException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_005", "Insert order item failed.", null);
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert order item", e);
        }
    }

    public List<OrderItem> findByOrder(int orderId) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ORDER)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
                return items;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find items for order: " + orderId, e);
        }
    }

    public List<OrderItem> findByProduct(int productId) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_PRODUCT)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OrderItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
                return items;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find items for product: " + productId, e);
        }
    }

    /**
     * Returns aggregated sales per product (name, total_qty, total_revenue).
     * Each row is stored as an OrderItem with transient fields populated.
     */
    public List<OrderItem> getSalesByProduct() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SALES_BY_PRODUCT);
             ResultSet rs = ps.executeQuery()) {

            List<OrderItem> results = new ArrayList<>();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("total_qty"));
                item.setLineTotal(rs.getBigDecimal("total_revenue"));
                results.add(item);
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to get sales by product", e);
        }
    }

    private OrderItem mapRow(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setLineTotal(rs.getBigDecimal("line_total"));
        item.setProductName(rs.getString("product_name"));
        return item;
    }
}