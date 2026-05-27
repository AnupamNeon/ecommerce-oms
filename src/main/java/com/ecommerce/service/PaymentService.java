package com.ecommerce.service;

import com.ecommerce.dao.PaymentDAO;
import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.Payment;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PaymentService {

    private static final Set<String> VALID_METHODS = Set.of(
            "CREDIT_CARD", "DEBIT_CARD", "UPI", "NET_BANKING", "CASH"
    );

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "SUCCESS", "FAILED", "REFUNDED"
    );

    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
    }

    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    public Optional<Payment> getByOrder(int orderId) throws DataAccessException {
        return paymentDAO.findByOrder(orderId);
    }

    public Optional<Payment> getById(int id) throws DataAccessException {
        return paymentDAO.findById(id);
    }

    public List<Payment> getByStatus(String status) throws DataAccessException {
        return paymentDAO.findByStatus(status);
    }

    public boolean updateStatus(int paymentId, String status)
            throws DataAccessException, IllegalArgumentException {

        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid payment status: " + status + ". Valid: " + VALID_STATUSES);
        }
        return paymentDAO.updateStatus(paymentId, status);
    }

    public static boolean isValidMethod(String method) {
        return VALID_METHODS.contains(method);
    }

    public static String getValidMethods() {
        return Arrays.stream(VALID_METHODS.toArray(new String[0]))
                .sorted()
                .collect(Collectors.joining(", "));
    }
}