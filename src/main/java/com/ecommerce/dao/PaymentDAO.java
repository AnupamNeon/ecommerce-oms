package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Payment;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAO {

    private static final String INSERT =
            "INSERT INTO payments (order_id, amount, payment_method, status) VALUES (?, ?, ?, ?)";
    private static final String FIND_BY_ORDER =
            "SELECT * FROM payments WHERE order_id = ?";
    private static final String FIND_BY_ID =
            "SELECT * FROM payments WHERE id = ?";
    private static final String FIND_BY_STATUS =
            "SELECT * FROM payments WHERE status = ? ORDER BY payment_date DESC";
    private static final String UPDATE_STATUS =
            "UPDATE payments SET status = ? WHERE id = ?";

    // --- Uses passed Connection for transaction participation ---
    public Payment insert(Connection conn, Payment payment) throws DataAccessException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, payment.getOrderId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod());
            ps.setString(4, payment.getStatus());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_006", "Insert payment failed.", null);
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    payment.setId(rs.getInt(1));
                }
            }
            return payment;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert payment for order: " + payment.getOrderId(), e);
        }
    }

    public Optional<Payment> findByOrder(int orderId) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ORDER)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find payment for order: " + orderId, e);
        }
    }

    public Optional<Payment> findById(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find payment by id: " + id, e);
        }
    }

    public List<Payment> findByStatus(String status) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_STATUS)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                List<Payment> payments = new ArrayList<>();
                while (rs.next()) {
                    payments.add(mapRow(rs));
                }
                return payments;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find payments by status: " + status, e);
        }
    }

    public boolean updateStatus(int paymentId, String status) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status);
            ps.setInt(2, paymentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update payment status: " + paymentId, e);
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setOrderId(rs.getInt("order_id"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setStatus(rs.getString("status"));
        p.setPaymentDate(rs.getTimestamp("payment_date").toLocalDateTime());
        return p;
    }
}