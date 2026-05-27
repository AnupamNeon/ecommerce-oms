package com.ecommerce.service;

import com.ecommerce.dao.*;
import com.ecommerce.exception.DataAccessException;
import com.ecommerce.model.*;
import com.ecommerce.util.DBConnectionPool;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Analytics engine using advanced SQL: joins, subqueries,
 * aggregate functions, and MySQL 8.0+ window functions.
 */
public class AnalyticsService {

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderItemDAO orderItemDAO;
    private final InventoryDAO inventoryDAO;

    public AnalyticsService() {
        this.orderItemDAO = new OrderItemDAO();
        this.inventoryDAO = new InventoryDAO();
    }

    // ========== 1. Sales by Product (aggregate + JOIN) ==========

    public List<OrderItem> getSalesByProduct() throws DataAccessException {
        return orderItemDAO.getSalesByProduct();
    }

    public void printSalesByProduct() throws DataAccessException {
        List<OrderItem> sales = getSalesByProduct();
        if (sales.isEmpty()) {
            System.out.println("\n  No sales data available.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════════════════╦═══════════╦═══════════════╗");
        System.out.println("║ Product Name                                        │ Total Qty │ Total Revenue ║");
        System.out.println("╠══════════════════════════════════════════════════════╬═══════════╬═══════════════╣");

        for (OrderItem item : sales) {
            System.out.printf("║ %-52s │ %9d │ ₹%12.2f ║%n",
                    truncate(item.getProductName(), 52),
                    item.getQuantity(),
                    item.getLineTotal());
        }

        BigDecimal grandTotal = sales.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("╠══════════════════════════════════════════════════════╬═══════════╬═══════════════╣");
        System.out.printf("║ %-52s │ %9s │ ₹%12.2f ║%n",
                "GRAND TOTAL", "", grandTotal);
        System.out.println("╚══════════════════════════════════════════════════════╩═══════════╩═══════════════╝");
    }

    // ========== 2. Running Sales Total (Window Function) ==========

    /**
     * Uses MySQL 8.0+ window function to compute running sales total per day.
     * <pre>
     *   SELECT DATE(o.created_at) AS sale_date,
     *          SUM(o.total_amount) AS daily_total,
     *          SUM(SUM(o.total_amount)) OVER (ORDER BY DATE(o.created_at)) AS running_total
     *   FROM orders o
     *   WHERE o.status != 'CANCELLED'
     *   GROUP BY DATE(o.created_at)
     *   ORDER BY sale_date;
     * </pre>
     */
    public List<Map<String, Object>> getRunningSalesTotal() throws DataAccessException {
        String sql =
                "SELECT DATE(o.created_at) AS sale_date, " +
                        "       SUM(o.total_amount) AS daily_total, " +
                        "       SUM(SUM(o.total_amount)) OVER (ORDER BY DATE(o.created_at)) AS running_total " +
                        "FROM orders o " +
                        "WHERE o.status != 'CANCELLED' " +
                        "GROUP BY DATE(o.created_at) " +
                        "ORDER BY sale_date";

        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Map<String, Object>> results = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("saleDate",      rs.getDate("sale_date").toLocalDate().toString());
                row.put("dailyTotal",    rs.getBigDecimal("daily_total"));
                row.put("runningTotal",  rs.getBigDecimal("running_total"));
                results.add(row);
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute running sales total", e);
        }
    }

    public void printRunningSalesTotal() throws DataAccessException {
        List<Map<String, Object>> data = getRunningSalesTotal();
        if (data.isEmpty()) {
            System.out.println("\n  No sales data available.");
            return;
        }

        System.out.println("\n╔══════════════════╦═══════════════╦═══════════════════╗");
        System.out.println("║ Date             │ Daily Total   │ Running Total     ║");
        System.out.println("╠══════════════════╬═══════════════╬═══════════════════╣");

        for (Map<String, Object> row : data) {
            System.out.printf("║ %-16s │ ₹%12.2f │ ₹%15.2f ║%n",
                    row.get("saleDate"),
                    row.get("dailyTotal"),
                    row.get("runningTotal"));
        }

        System.out.println("╚══════════════════╩═══════════════╩═══════════════════╝");
    }

    // ========== 3. Customer Ranking by Spending (Window Function) ==========

    /**
     * Ranks customers by total spending using DENSE_RANK().
     * <pre>
     *   SELECT c.id, CONCAT(c.first_name, ' ', c.last_name) AS name,
     *          SUM(o.total_amount) AS total_spent,
     *          COUNT(o.id) AS order_count,
     *          DENSE_RANK() OVER (ORDER BY SUM(o.total_amount) DESC) AS rank
     *   FROM customers c
     *     JOIN orders o ON c.id = o.customer_id
     *   WHERE o.status != 'CANCELLED'
     *   GROUP BY c.id, c.first_name, c.last_name
     *   ORDER BY rank;
     * </pre>
     */
    public List<Map<String, Object>> getCustomerRanking() throws DataAccessException {
        String sql =
                "SELECT c.id, CONCAT(c.first_name, ' ', c.last_name) AS name, " +
                        "       SUM(o.total_amount) AS total_spent, " +
                        "       COUNT(o.id) AS order_count, " +
                        "       DENSE_RANK() OVER (ORDER BY SUM(o.total_amount) DESC) AS `rank` " +
                        "FROM customers c " +
                        "  JOIN orders o ON c.id = o.customer_id " +
                        "WHERE o.status != 'CANCELLED' " +
                        "GROUP BY c.id, c.first_name, c.last_name " +
                        "ORDER BY `rank`";

        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Map<String, Object>> results = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("rank",       rs.getInt("rank"));
                row.put("customerId", rs.getInt("id"));
                row.put("name",       rs.getString("name"));
                row.put("totalSpent", rs.getBigDecimal("total_spent"));
                row.put("orderCount", rs.getInt("order_count"));
                results.add(row);
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute customer ranking", e);
        }
    }

    public void printCustomerRanking() throws DataAccessException {
        List<Map<String, Object>> data = getCustomerRanking();
        if (data.isEmpty()) {
            System.out.println("\n  No customer data available.");
            return;
        }

        System.out.println("\n╔══════╦═══════════════════════════╦═══════════════════╦═════════════╦═══════════════╗");
        System.out.println("║ Rank ║ Customer Name             │ Total Spent       │ Order Count │ Avg per Order ║");
        System.out.println("╠══════╬═══════════════════════════╬═══════════════════╬═════════════╬═══════════════╣");

        for (Map<String, Object> row : data) {
            BigDecimal totalSpent = (BigDecimal) row.get("totalSpent");
            int orderCount = (int) row.get("orderCount");
            BigDecimal avg = orderCount > 0
                    ? totalSpent.divide(BigDecimal.valueOf(orderCount), 2, BigDecimal.ROUND_HALF_UP)
                    : BigDecimal.ZERO;

            System.out.printf("║ %4d ║ %-26s │ ₹%15.2f │ %11d │ ₹%12.2f ║%n",
                    row.get("rank"),
                    truncate((String) row.get("name"), 26),
                    totalSpent,
                    orderCount,
                    avg);
        }

        System.out.println("╚══════╩═══════════════════════════╩═══════════════════╩═════════════╩═══════════════╝");
    }

    // ========== 4. Low Stock Report ==========

    public List<Inventory> getLowStockItems() throws DataAccessException {
        return inventoryDAO.findLowStock();
    }

    public void printLowStockReport() throws DataAccessException {
        List<Inventory> items = getLowStockItems();
        if (items.isEmpty()) {
            System.out.println("\n  ✓ All products are sufficiently stocked.");
            return;
        }

        System.out.println("\n╔══════════════════════════════════════════════════════╦══════════╦════════════╦══════════╗");
        System.out.println("║ Product                                              │ Stock    │ Threshold  │ Deficit  ║");
        System.out.println("╠══════════════════════════════════════════════════════╬══════════╬════════════╬══════════╣");

        for (Inventory inv : items) {
            int deficit = inv.getLowStockThreshold() - inv.getQuantity();
            System.out.printf("║ %-52s │ %8d │ %10d │ %8d ║%n",
                    truncate(inv.getProductName(), 52),
                    inv.getQuantity(),
                    inv.getLowStockThreshold(),
                    deficit);
        }

        System.out.println("╚══════════════════════════════════════════════════════╩══════════╩════════════╩══════════╝");
    }

    // ========== 5. Order Summary Stats (subquery + aggregate) ==========

    /**
     * Uses a subquery to get order count and average order value per status.
     * <pre>
     *   SELECT status,
     *          COUNT(*) AS order_count,
     *          SUM(total_amount) AS total_value,
     *          AVG(total_amount) AS avg_value,
     *          MIN(total_amount) AS min_value,
     *          MAX(total_amount) AS max_value
     *   FROM orders
     *   GROUP BY status
     *   ORDER BY total_value DESC;
     * </pre>
     */
    public List<Map<String, Object>> getOrderSummaryByStatus() throws DataAccessException {
        String sql =
                "SELECT status, " +
                        "       COUNT(*) AS order_count, " +
                        "       SUM(total_amount) AS total_value, " +
                        "       AVG(total_amount) AS avg_value, " +
                        "       MIN(total_amount) AS min_value, " +
                        "       MAX(total_amount) AS max_value " +
                        "FROM orders " +
                        "GROUP BY status " +
                        "ORDER BY total_value DESC";

        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Map<String, Object>> results = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("status",     rs.getString("status"));
                row.put("count",      rs.getInt("order_count"));
                row.put("totalValue", rs.getBigDecimal("total_value"));
                row.put("avgValue",   rs.getBigDecimal("avg_value"));
                row.put("minValue",   rs.getBigDecimal("min_value"));
                row.put("maxValue",   rs.getBigDecimal("max_value"));
                results.add(row);
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to compute order summary", e);
        }
    }

    public void printOrderSummaryByStatus() throws DataAccessException {
        List<Map<String, Object>> data = getOrderSummaryByStatus();
        if (data.isEmpty()) {
            System.out.println("\n  No order data available.");
            return;
        }

        System.out.println("\n╔═════════════╦═══════╦═══════════════╦═══════════════╦═══════════════╦═══════════════╗");
        System.out.println("║ Status      │ Count │ Total Value   │ Avg Value     │ Min Value     │ Max Value     ║");
        System.out.println("╠═════════════╬═══════╬═══════════════╬═══════════════╬═══════════════╬═══════════════╣");

        for (Map<String, Object> row : data) {
            System.out.printf("║ %-12s │ %5d │ ₹%12.2f │ ₹%12.2f │ ₹%12.2f │ ₹%12.2f ║%n",
                    row.get("status"),
                    row.get("count"),
                    row.get("totalValue"),
                    row.get("avgValue"),
                    row.get("minValue"),
                    row.get("maxValue"));
        }

        System.out.println("╚═════════════╩═══════╩═══════════════╩═══════════════╩═══════════════╩═══════════════╝");
    }

    // ========== Utility ==========

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen - 2) + ".." : s;
    }
}