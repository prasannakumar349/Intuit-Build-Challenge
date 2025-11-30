package com.analysis;

import com.analysis.model.SaleRecord;
import com.analysis.service.CsvReader;
import com.analysis.service.SalesAnalysisService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 *   The Main Class For the Sales Data Analysis
 *   Reads the sales data from a CSV file and performs various analytical operations on the data.
 */
public class Main {
    
   
    
    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("  SALES DATA ANALYSIS");
        System.out.println("  Java Functional Programming");
        
        System.out.println();
        
        try {
            List<SaleRecord> sales = CsvReader.readFromFile(Path.of("data/sales.csv"));
            System.out.println(" Loaded " + sales.size() + " sales records");
            System.out.println("========================================");
            
            SalesAnalysisService analyzer = new SalesAnalysisService(sales);
            
            // Basic Statistics of the sales data
            printSection("BASIC STATISTICS");
            System.out.printf("Total Sales:        $%,.2f%n", analyzer.getTotalSales());
            System.out.printf("Average Sale:       $%,.2f%n", analyzer.getAverageSales());
            System.out.printf("Max Sale:           $%,.2f%n", analyzer.getMaxSales());
            System.out.printf("Min Sale:           $%,.2f%n", analyzer.getMinSales());
            System.out.printf("Total Records:      %d%n", analyzer.getTotalRecords());
            System.out.printf("Total Quantity:     %d%n", analyzer.getTotalQuantity());
            
            // Sales by Category in descending order of sales amount
            printSection("SALES BY CATEGORY");
            analyzer.getSalesByCategory().entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(e -> System.out.printf("  %-15s $%,.2f%n", e.getKey(), e.getValue()));
            
            // Top 5 Products by Sales
            printSection("TOP 5 PRODUCTS BY SALES");
            int rank = 1;
            for (String product : analyzer.getTopProductsBySales(5)) {
                Double sales_amt = analyzer.getSalesByProduct().get(product);
                System.out.printf("  %d. %-25s $%,.2f%n", rank++, product, sales_amt);
            }
            
            // Sorted Sales by Store in descending order of sales amount
            printSection("SALES BY STORE");
            analyzer.getSalesByStore().entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(e -> System.out.printf("  %-15s $%,.2f%n", e.getKey(), e.getValue()));
            
            // Sales by Channel in descending order of sales amount
            printSection("SALES BY CHANNEL");
            analyzer.getSalesByChannel()
                    .forEach((ch, rev) -> System.out.printf("  %-10s $%,.2f%n", ch, rev));
            
            // Top 5 Customers by Sales in descending order of sales amount
            printSection("TOP 5 CUSTOMERS");
            rank = 1;
            for (String customer : analyzer.getTopCustomersBySales(5)) {
                Double spent = analyzer.getSalesByCustomer().get(customer);
                System.out.printf("  %d. %-10s $%,.2f%n", rank++, customer, spent);
            }
            
            // Sales by Month in descending order of sales amount
            printSection("SALES BY MONTH");
            analyzer.getSalesByMonth().entrySet().stream()
                    .sorted(Comparator.comparing(e -> e.getKey().getValue()))
                    .forEach(e -> System.out.printf("  %-10s $%,.2f%n", e.getKey(), e.getValue()));
            
            // The number of transactions per category
            printSection("TRANSACTION COUNT BY CATEGORY");
            analyzer.getTransactionCountByCategory()
                    .forEach((cat, count) -> System.out.printf("  %-15s %d%n", cat, count));
            
            // Average Unit Price per Category
            printSection("AVERAGE UNIT PRICE BY CATEGORY");
            analyzer.getAverageUnitPriceByCategory()
                    .forEach((cat, avg) -> System.out.printf("  %-15s $%,.2f%n", cat, avg));
            
            //  Summary of the sales data
            printSection("SUMMARY");
            System.out.println("  " + analyzer.generateSummary());
            System.out.println("  Products:   " + analyzer.getUniqueProducts().size());
            System.out.println("  Categories: " + analyzer.getUniqueCategories());
            System.out.println("  Customers:  " + analyzer.getUniqueCustomers().size());
            System.out.println("  Stores:     " + analyzer.getUniqueStores());
            
            System.out.println();
            System.out.println("========================================");
            System.out.println("       ANALYSIS COMPLETE");
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Prints a section title with a line separator.
     * @param title The title of the section.
     */
    private static void printSection(String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("----------------------------------------");
    }
}
