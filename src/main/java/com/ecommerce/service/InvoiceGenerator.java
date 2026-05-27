package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.util.FileExporter;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates invoices (TXT) and reports (CSV) using Java File I/O.
 */
public class InvoiceGenerator {

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String LINE =
            "═══════════════════════════════════════════════════════════════════";
    private static final String THIN =
            "───────────────────────────────────────────────────────────────────";

    /**
     * Generates a detailed TXT invoice for an order.
     *
     * @return Path to the generated file
     */
    public String generateInvoice(Order order) throws IOException {
        List<String> lines = new ArrayList<>();

        lines.add("");
        lines.add("  " + LINE);
        lines.add("                    INVOICE");
        lines.add("  " + LINE);
        lines.add("");
        lines.add("  Order ID:       " + order.getId());
        lines.add("  Customer:       " + (order.getCustomerName() != null ? order.getCustomerName() : "ID:" + order.getCustomerId()));
        lines.add("  Date:           " + (order.getCreatedAt() != null ? order.getCreatedAt().format(DT_FMT) : "N/A"));
        lines.add("  Status:         " + order.getStatus());
        lines.add("");
        lines.add("  " + THIN);
        lines.add(String.format("  %-5s %-30s %-6s %-12s %-12s",
                "No.", "Product", "Qty", "Unit Price", "Line Total"));
        lines.add("  " + THIN);

        int idx = 1;
        BigDecimal computedTotal = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            String pName = item.getProductName() != null ? item.getProductName() : "Product#" + item.getProductId();
            BigDecimal lineTotal = item.getLineTotal() != null ? item.getLineTotal() : BigDecimal.ZERO;
            computedTotal = computedTotal.add(lineTotal);

            lines.add(String.format("  %-5d %-30s %-6d ₹%-11.2f ₹%.2f",
                    idx++, pName, item.getQuantity(), item.getUnitPrice(), lineTotal));
        }

        lines.add("  " + THIN);
        lines.add(String.format("  %43s %-12s ₹%.2f", "", "TOTAL:", order.getTotalAmount()));
        lines.add("");
        lines.add("  " + LINE);
        lines.add("  Thank you for your purchase!");
        lines.add("  " + LINE);
        lines.add("");

        Path path = FileExporter.write("invoices", "invoice_" + order.getId(), "txt", lines);
        return path.toAbsolutePath().toString();
    }

    /**
     * Exports low-stock inventory report as CSV.
     */
    public String exportLowStockReport(List<Inventory> items) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Product_ID,Product_Name,Stock,Threshold,Deficit");

        for (Inventory inv : items) {
            int deficit = inv.getLowStockThreshold() - inv.getQuantity();
            lines.add(String.format("%d,\"%s\",%d,%d,%d",
                    inv.getProductId(),
                    escapeCsv(inv.getProductName()),
                    inv.getQuantity(),
                    inv.getLowStockThreshold(),
                    deficit));
        }

        Path path = FileExporter.write("reports", "low_stock_report", "csv", lines);
        return path.toAbsolutePath().toString();
    }

    /**
     * Exports a comprehensive sales report as CSV with multiple sections.
     */
    public String exportSalesReport(List<OrderItem> salesByProduct,
                                    List<Map<String, Object>> runningSales,
                                    List<Map<String, Object>> customerRanking)
            throws IOException {

        List<String> lines = new ArrayList<>();

        // Section 1: Sales by Product
        lines.add("=== SALES BY PRODUCT ===");
        lines.add("Product_Name,Total_Quantity,Total_Revenue");
        for (OrderItem item : salesByProduct) {
            lines.add(String.format("\"%s\",%d,%.2f",
                    escapeCsv(item.getProductName()),
                    item.getQuantity(),
                    item.getLineTotal()));
        }
        lines.add("");

        // Section 2: Running Sales Total
        lines.add("=== RUNNING SALES TOTAL ===");
        lines.add("Date,Daily_Total,Running_Total");
        for (Map<String, Object> row : runningSales) {
            lines.add(String.format("%s,%.2f,%.2f",
                    row.get("saleDate"),
                    row.get("dailyTotal"),
                    row.get("runningTotal")));
        }
        lines.add("");

        // Section 3: Customer Ranking
        lines.add("=== CUSTOMER RANKING ===");
        lines.add("Rank,Customer_ID,Customer_Name,Total_Spent,Order_Count");
        for (Map<String, Object> row : customerRanking) {
            lines.add(String.format("%d,%d,\"%s\",%.2f,%d",
                    row.get("rank"),
                    row.get("customerId"),
                    escapeCsv((String) row.get("name")),
                    row.get("totalSpent"),
                    row.get("orderCount")));
        }

        Path path = FileExporter.write("reports", "sales_report", "csv", lines);
        return path.toAbsolutePath().toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}