package com.ecommerce.service;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.exception.DataAccessException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductService {

    private final ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    // For testing / DI
    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public Product addProduct(String name, String description, BigDecimal price, String category)
            throws ValidationException, DataAccessException {

        validateProduct(name, price, category);
        Product product = new Product(name, description, price, category);
        return productDAO.insert(product);
    }

    public Optional<Product> getProduct(int id) throws DataAccessException {
        return productDAO.findById(id);
    }

    public List<Product> getAllProducts() throws DataAccessException {
        return productDAO.findAll();
    }

    public List<Product> getByCategory(String category) throws DataAccessException {
        return productDAO.findByCategory(category);
    }

    public List<Product> searchProducts(String keyword) throws DataAccessException {
        return productDAO.searchByName(keyword);
    }

    public boolean updateProduct(Product product) throws ValidationException, DataAccessException {
        validateProduct(product.getName(), product.getPrice(), product.getCategory());
        return productDAO.update(product);
    }

    public boolean deleteProduct(int id) throws DataAccessException {
        return productDAO.delete(id);
    }

    /**
     * Returns all unique categories from the product catalog.
     */
    public List<String> getCategories() throws DataAccessException {
        return productDAO.findAll().stream()
                .map(Product::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // --- Validation ---
    private void validateProduct(String name, BigDecimal price, String category)
            throws ValidationException {

        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Product name is required.");
        }
        if (name.trim().length() < 2 || name.trim().length() > 200) {
            throw new ValidationException("Product name must be 2–200 characters.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Product price must be greater than 0.");
        }
        if (price.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new ValidationException("Product price cannot exceed 999,999.99.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new ValidationException("Product category is required.");
        }
    }
}