package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Order;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAO {

    private static final String INSERT =
            "INSERT INTO orders (customer_id, total_amount, status) VALUES (?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT o.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.id WHERE o.id = ?";
    private static final String FIND_BY_CUSTOMER =
            "SELECT o.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.id " +
                    "WHERE o.customer_id = ? ORDER BY o.created_at DESC";
    private static final String FIND_ALL =
            "SELECT o.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.id " +
                    "ORDER BY o.created_at DESC";
    private static final String FIND_BY_STATUS =
            "SELECT o.*, CONCAT(c.first_name, ' ', c.last_name) AS customer_name " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.id " +
                    "WHERE o.status = ? ORDER BY o.created_at DESC";
    private static final String UPDATE_STATUS =
            "UPDATE orders SET status = ? WHERE id = ?";

    // --- Uses the passed Connection for transaction participation ---
    public Order insert(Connection conn, Order order) throws DataAccessException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomerId());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.setString(3, order.getStatus());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_004", "Insert order failed.", null);
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    order.setId(rs.getInt(1));
                }
            }
            return order;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert order", e);
        }
    }

    public Optional<Order> findById(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find order by id: " + id, e);
        }
    }

    public List<Order> findByCustomer(int customerId) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CUSTOMER)) {

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
                return orders;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find orders for customer: " + customerId, e);
        }
    }

    public List<Order> findAll() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Order> orders = new ArrayList<>();
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all orders", e);
        }
    }

    public List<Order> findByStatus(String status) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_STATUS)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
                return orders;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find orders by status: " + status, e);
        }
    }

    public boolean updateStatus(int orderId, String status) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update order status: " + orderId, e);
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setStatus(rs.getString("status"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        o.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        o.setCustomerName(rs.getString("customer_name"));
        return o;
    }
}