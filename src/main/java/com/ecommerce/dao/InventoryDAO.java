package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Inventory;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventoryDAO {

    private static final String FIND_BY_PRODUCT =
            "SELECT i.*, p.name AS product_name " +
                    "FROM inventory i JOIN products p ON i.product_id = p.id " +
                    "WHERE i.product_id = ?";
    private static final String FIND_ALL =
            "SELECT i.*, p.name AS product_name " +
                    "FROM inventory i JOIN products p ON i.product_id = p.id " +
                    "ORDER BY i.quantity ASC";
    private static final String FIND_LOW_STOCK =
            "SELECT i.*, p.name AS product_name " +
                    "FROM inventory i JOIN products p ON i.product_id = p.id " +
                    "WHERE i.quantity <= i.low_stock_threshold " +
                    "ORDER BY i.quantity ASC";
    private static final String DEDUCT_STOCK =
            "UPDATE inventory SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";
    private static final String ADD_STOCK =
            "UPDATE inventory SET quantity = quantity + ?, last_restocked = NOW() WHERE product_id = ?";
    private static final String INSERT =
            "INSERT INTO inventory (product_id, quantity, low_stock_threshold) VALUES (?, ?, ?)";

    /**
     * Deduct stock atomically. Uses the passed Connection for transaction participation.
     * Returns true if stock was successfully deducted, false if insufficient.
     */
    public boolean deductStock(Connection conn, int productId, int qty) throws DataAccessException {
        try (PreparedStatement ps = conn.prepareStatement(DEDUCT_STOCK)) {

            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);  // WHERE quantity >= qty ensures atomicity

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to deduct stock for product: " + productId, e);
        }
    }

    public boolean addStock(int productId, int qty) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(ADD_STOCK)) {

            ps.setInt(1, qty);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to add stock for product: " + productId, e);
        }
    }

    public Optional<Inventory> findByProduct(int productId) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_PRODUCT)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find inventory for product: " + productId, e);
        }
    }

    public List<Inventory> findAll() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Inventory> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all inventory", e);
        }
    }

    public List<Inventory> findLowStock() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_LOW_STOCK);
             ResultSet rs = ps.executeQuery()) {

            List<Inventory> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch low-stock inventory", e);
        }
    }

    public Inventory insert(Inventory inventory) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, inventory.getProductId());
            ps.setInt(2, inventory.getQuantity());
            ps.setInt(3, inventory.getLowStockThreshold());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_007", "Insert inventory failed.", null);
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    inventory.setId(rs.getInt(1));
                }
            }
            return inventory;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert inventory for product: " + inventory.getProductId(), e);
        }
    }

    private Inventory mapRow(ResultSet rs) throws SQLException {
        Inventory inv = new Inventory();
        inv.setId(rs.getInt("id"));
        inv.setProductId(rs.getInt("product_id"));
        inv.setQuantity(rs.getInt("quantity"));
        inv.setLowStockThreshold(rs.getInt("low_stock_threshold"));
        Timestamp lr = rs.getTimestamp("last_restocked");
        inv.setLastRestocked(lr != null ? lr.toLocalDateTime() : null);
        inv.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        inv.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        inv.setProductName(rs.getString("product_name"));
        return inv;
    }
}