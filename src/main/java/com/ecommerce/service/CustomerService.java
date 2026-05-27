package com.ecommerce.service;

import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.exception.DataAccessException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.model.Customer;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class CustomerService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?\\d{10,15}$");

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public Customer addCustomer(String firstName, String lastName, String email,
                                String phone, String address)
            throws ValidationException, DataAccessException {

        validateCustomer(firstName, lastName, email, phone);

        // Check duplicate email
        if (customerDAO.findByEmail(email).isPresent()) {
            throw new ValidationException("A customer with email '" + email + "' already exists.");
        }

        Customer customer = new Customer(firstName, lastName, email, phone, address);
        return customerDAO.insert(customer);
    }

    public Optional<Customer> getCustomer(int id) throws DataAccessException {
        return customerDAO.findById(id);
    }

    public Optional<Customer> getCustomerByEmail(String email) throws DataAccessException {
        return customerDAO.findByEmail(email);
    }

    public List<Customer> getAllCustomers() throws DataAccessException {
        return customerDAO.findAll();
    }

    public boolean updateCustomer(Customer customer)
            throws ValidationException, DataAccessException {

        validateCustomer(customer.getFirstName(), customer.getLastName(),
                customer.getEmail(), customer.getPhone());

        // Check duplicate email for different ID
        Optional<Customer> existing = customerDAO.findByEmail(customer.getEmail());
        if (existing.isPresent() && existing.get().getId() != customer.getId()) {
            throw new ValidationException("Email '" + customer.getEmail() + "' is already used by another customer.");
        }

        return customerDAO.update(customer);
    }

    public boolean deleteCustomer(int id) throws DataAccessException {
        return customerDAO.delete(id);
    }

    private void validateCustomer(String firstName, String lastName, String email, String phone)
            throws ValidationException {

        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("First name is required.");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("Last name is required.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
        if (phone != null && !phone.trim().isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException("Invalid phone format: " + phone);
        }
    }
}