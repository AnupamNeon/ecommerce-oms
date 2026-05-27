package com.ecommerce.service;

import com.ecommerce.dao.InventoryDAO;
import com.ecommerce.exception.DataAccessException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.model.Inventory;

import java.util.List;
import java.util.Optional;

public class InventoryService {

    private final InventoryDAO inventoryDAO;

    public InventoryService() {
        this.inventoryDAO = new InventoryDAO();
    }

    public InventoryService(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
    }

    public Optional<Inventory> getByProduct(int productId) throws DataAccessException {
        return inventoryDAO.findByProduct(productId);
    }

    public List<Inventory> getAll() throws DataAccessException {
        return inventoryDAO.findAll();
    }

    public List<Inventory> getLowStockItems() throws DataAccessException {
        return inventoryDAO.findLowStock();
    }

    public boolean restock(int productId, int qty) throws ValidationException, DataAccessException {
        if (qty <= 0) {
            throw new ValidationException("Restock quantity must be positive.");
        }
        return inventoryDAO.addStock(productId, qty);
    }

    public Inventory createInventory(int productId, int quantity, int lowStockThreshold)
            throws ValidationException, DataAccessException {

        if (quantity < 0) {
            throw new ValidationException("Initial quantity cannot be negative.");
        }
        if (lowStockThreshold < 0) {
            throw new ValidationException("Low stock threshold cannot be negative.");
        }

        Inventory inv = new Inventory();
        inv.setProductId(productId);
        inv.setQuantity(quantity);
        inv.setLowStockThreshold(lowStockThreshold);
        return inventoryDAO.insert(inv);
    }
}