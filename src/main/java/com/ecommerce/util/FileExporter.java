package com.ecommerce.util;

import com.ecommerce.config.ApplicationProperties;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility for exporting reports and invoices to files (TXT / CSV).
 */
public final class FileExporter {

    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private FileExporter() { /* prevent instantiation */ }

    /**
     * Writes lines to a file in the configured output directory.
     * Creates parent directories if they don't exist.
     *
     * @param subDir  e.g. "invoices" or "reports"
     * @param prefix  e.g. "invoice" or "low_stock_report"
     * @param ext     e.g. "txt" or "csv"
     * @param lines   content lines
     * @return the Path of the written file
     */
    public static Path write(String subDir, String prefix, String ext, List<String> lines)
            throws IOException {

        String baseDir = ApplicationProperties.getInstance().get("app.output.dir", "output");
        Path dir = Paths.get(baseDir, subDir);
        Files.createDirectories(dir);

        String timestamp = LocalDateTime.now().format(TS_FMT);
        Path file = dir.resolve(prefix + "_" + timestamp + "." + ext);

        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
        return file;
    }
}