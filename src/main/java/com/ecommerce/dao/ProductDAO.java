package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Product;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {

    private static final String INSERT =
            "INSERT INTO products (name, description, price, category) VALUES (?, ?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT * FROM products WHERE id = ?";
    private static final String FIND_ALL =
            "SELECT * FROM products ORDER BY category, name";
    private static final String FIND_BY_CATEGORY =
            "SELECT * FROM products WHERE category = ? ORDER BY name";
    private static final String UPDATE =
            "UPDATE products SET name=?, description=?, price=?, category=? WHERE id=?";
    private static final String DELETE =
            "DELETE FROM products WHERE id=?";
    private static final String SEARCH_BY_NAME =
            "SELECT * FROM products WHERE name LIKE ? ORDER BY name";

    public Product insert(Product product) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setString(4, product.getCategory());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_002", "Insert product failed, no rows affected.", null);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }
            return product;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert product: " + product.getName(), e);
        }
    }

    public Optional<Product> findById(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find product by id: " + id, e);
        }
    }

    public List<Product> findAll() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all products", e);
        }
    }

    public List<Product> findByCategory(String category) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CATEGORY)) {

            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
                return products;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch products by category: " + category, e);
        }
    }

    public List<Product> searchByName(String keyword) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_BY_NAME)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
                return products;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search products by name: " + keyword, e);
        }
    }

    public boolean update(Product product) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setString(4, product.getCategory());
            ps.setInt(5, product.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update product: " + product.getId(), e);
        }
    }

    public boolean delete(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete product: " + id, e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setCategory(rs.getString("category"));
        p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        p.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return p;
    }
}