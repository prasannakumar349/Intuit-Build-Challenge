package com.analysis.service;

import com.analysis.model.SaleRecord;
import com.analysis.model.SaleRecord.SaleChannel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/**
 * This class reads a CSV file and returns a list of SaleRecords.
 */
public class CsvReader {
    
    public static List<SaleRecord> readFromFile(Path filePath) throws IOException {
        try (Stream<String> lines = Files.lines(filePath)) {
            return lines
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(String::trim)
                    .map(line -> CsvReader.parseLine(line))
                    .filter(record -> record != null)
                    .toList();
        }
    }
    
    /**
     * Parses a CSV line into a SaleRecord.
     * @param line The CSV line to parse.
     * @return The SaleRecord, or null if parsing fails.
     */
    public static SaleRecord parseLine(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length != 10) {
                return null;
            }
            
            // CSV format: saleId,date,productName,category,genre,channel,quantity,unitPrice,storeName,customerId
            // Constructor: saleId,date,productName,category,genre,channel,quantity,unitPrice,storeName,customerId
            return new SaleRecord(
                    parts[0].trim(),                                      // saleId
                    LocalDate.parse(parts[1].trim()),                     // date
                    parts[2].trim(),                                      // productName
                    parts[3].trim(),                                      // category
                    parts[4].trim(),                                      // genre
                    SaleChannel.valueOf(parts[5].trim().toUpperCase()),   // channel
                    Integer.parseInt(parts[6].trim()),                    // quantity
                    Double.parseDouble(parts[7].trim()),                  // unitPrice
                    parts[8].trim(),                                      // storeName
                    parts[9].trim()                                       // customerId
            );
        } catch (Exception e) {
            return null;
        }
    }
}
