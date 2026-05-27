package com.ecommerce.dao;

import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Customer;
import com.ecommerce.util.DBConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDAO {

    private static final String INSERT =
            "INSERT INTO customers (first_name, last_name, email, phone, address) VALUES (?, ?, ?, ?, ?)";
    private static final String FIND_BY_ID =
            "SELECT * FROM customers WHERE id = ?";
    private static final String FIND_BY_EMAIL =
            "SELECT * FROM customers WHERE email = ?";
    private static final String FIND_ALL =
            "SELECT * FROM customers ORDER BY last_name, first_name";
    private static final String UPDATE =
            "UPDATE customers SET first_name=?, last_name=?, email=?, phone=?, address=? WHERE id=?";
    private static final String DELETE =
            "DELETE FROM customers WHERE id=?";

    public Customer insert(Customer customer) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataAccessException("DAO_003", "Insert customer failed.", null);
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    customer.setId(rs.getInt(1));
                }
            }
            return customer;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert customer: " + customer.getEmail(), e);
        }
    }

    public Optional<Customer> findById(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find customer by id: " + id, e);
        }
    }

    public Optional<Customer> findByEmail(String email) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find customer by email: " + email, e);
        }
    }

    public List<Customer> findAll() throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Customer> customers = new ArrayList<>();
            while (rs.next()) {
                customers.add(mapRow(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all customers", e);
        }
    }

    public boolean update(Customer customer) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getAddress());
            ps.setInt(6, customer.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update customer: " + customer.getId(), e);
        }
    }

    public boolean delete(int id) throws DataAccessException {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete customer: " + id, e);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setAddress(rs.getString("address"));
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return c;
    }
}