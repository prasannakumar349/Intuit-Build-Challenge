package com.analysis.service;

import com.analysis.model.SaleRecord;
import com.analysis.model.SaleRecord.SaleChannel;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 *  This class is used to perform various analytical operations on sales data.
 *  Using Java Streams API.
 *  performs aggregation, grouping, and filtering operations.
 */
public class SalesAnalysisService {
    
    private final List<SaleRecord> sales;
    
    public SalesAnalysisService(List<SaleRecord> sales) {
        this.sales = new ArrayList<>(sales);
    }
    

    
    /**
     *  Calculates the total sales amount across all records using Streams API.
     */
    public double getTotalSales() {
        return sales.stream()
                .mapToDouble(SaleRecord::totalValue)
                .sum();
    }
    
    /**
     *  Calculates the average sales amount per transaction.
     */
    public double getAverageSales() {
        return sales.stream()
                .mapToDouble(SaleRecord::totalValue)
                .average()
                .orElse(0.0);
    }
    
    /**
     *  Finds the maximum sales amount in a single transaction.
     */
    public double getMaxSales() {
        return sales.stream()
                .mapToDouble(SaleRecord::totalValue)
                .max()
                .orElse(0.0);
    }
    
    /**
     *  Finds the minimum sales amount in a single transaction.
     */
    public double getMinSales() {
        return sales.stream()
                .mapToDouble(SaleRecord::totalValue)
                .min()
                .orElse(0.0);
    }
    
    /**
     *  Gets the total number of records.
     */
    public long getTotalRecords() {
        return sales.stream().count();
    }
    
    /**
     * Get total quantity sold across all records.
     */
    public int getTotalQuantity() {
        return sales.stream()
                .mapToInt(SaleRecord::getQuantity)
                .sum();
    }
    
  
    
    /**
     * Group sales by category and calculate total sales amount per category.
     */
    public Map<String, Double> getSalesByCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    /**
     * Groups sales by category and calculates the total quantity per category. 
     */
    public Map<String, Integer> getQuantityByCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.summingInt(SaleRecord::getQuantity)
                ));
    }
    
    /**
     * Counts the number of transactions per category.
     */
    public Map<String, Long> getTransactionCountByCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.counting()
                ));
    }
    
    /**
     * Calculates the average unit price per category.
     */
    public Map<String, Double> getAverageUnitPriceByCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.averagingDouble(SaleRecord::getUnitPrice)
                ));
    }
    
    /**
     * Calculates the average order value per category.
     */
    public Map<String, Double> getAverageOrderValueByCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.averagingDouble(SaleRecord::totalValue)
                ));
    }
    
    
    
    /**
     * Group sales by product and calculate total sales amount per product.
     */
    public Map<String, Double> getSalesByProduct() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductName,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    /**
     * Group sales by product and calculate total quantity sold per product.
     */
    public Map<String, Integer> getQuantityByProduct() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductName,
                        Collectors.summingInt(SaleRecord::getQuantity)
                ));
    }
    
    /**
     * Counts the number of transactions per product.
     */
    public Map<String, Long> getTransactionCountByProduct() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductName,
                        Collectors.counting()
                ));
    }
    

    
    /**
     * Groups sales by store and calculates the total sales amount per store.
     */
    public Map<String, Double> getSalesByStore() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getStoreName,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    /**
     * Calculates the average order value per store.
     */
    public Map<String, Double> getAverageOrderValueByStore() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getStoreName,
                        Collectors.averagingDouble(SaleRecord::totalValue)
                ));
    }
    
    
    
    /**
     * Groups sales by channel and calculates the total sales amount per channel.
     */
    public Map<SaleChannel, Double> getSalesByChannel() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getChannel,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
   
    
    /**
     * Groups sales by customer and calculates the total sales amount per customer.
     */
    public Map<String, Double> getSalesByCustomer() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCustomerId,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    
    
    /**
     * Groups sales by date and calculates the total sales amount per date.
     */
    public Map<LocalDate, Double> getSalesByDate() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getDate,
                        TreeMap::new,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    /**
     * Groups sales by month and calculates the total sales amount per month.
     */
    public Map<Month, Double> getSalesByMonth() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getDate().getMonth(),
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    
    
    /**
     * Finds the top N products by total sales amount.
     */
    public List<String> getTopProductsBySales(int n) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductName,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Finds the top N categories by total sales amount.
     */
    public List<String> getTopCategoriesBySales(int n) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Finds the top N stores by total sales amount.
     */
    public List<String> getTopStoresBySales(int n) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getStoreName,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Finds the top N customers by total sales amount.
     */
    public List<String> getTopCustomersBySales(int n) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCustomerId,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Finds the top N dates by total sales amount.
     */
    public List<LocalDate> getTopDaysBySales(int n) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getDate,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<LocalDate, Double>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    
    
    /**
     * Calculates the total sales grouped by category and store.
     */
    public Map<String, Map<String, Double>> getSalesByCategoryAndStore() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.groupingBy(
                                SaleRecord::getStoreName,
                                Collectors.summingDouble(SaleRecord::totalValue)
                        )
                ));
    }
    
    /**
     * Calculates the total quantity grouped by month and category.
     */
    public Map<Month, Map<String, Integer>> getQuantityByMonthAndCategory() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getDate().getMonth(),
                        Collectors.groupingBy(
                                SaleRecord::getCategory,
                                Collectors.summingInt(SaleRecord::getQuantity)
                        )
                ));
    }
    
   
    
    /**
     * Filters sales records above a threshold and groups by category.
     */
    public Map<String, Double> getHighValueSalesByCategory(double threshold) {
        return sales.stream()
                .filter(record -> record.totalValue() > threshold)
                .collect(Collectors.groupingBy(
                        SaleRecord::getCategory,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ));
    }
    
    /**
     * Finds products with total sales above a threshold.
     */
    public Set<String> getProductsAboveThreshold(double threshold) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::getProductName,
                        Collectors.summingDouble(SaleRecord::totalValue)
                ))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > threshold)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
    
    /**
     * Filters sales by a custom predicate.
     */
    public List<SaleRecord> filter(Predicate<SaleRecord> predicate) {
        return sales.stream()
                .filter(predicate)
                .toList();
    }
    
    /**
     * Filters sales in a date range.
     */
    public List<SaleRecord> getSalesInDateRange(LocalDate start, LocalDate end) {
        return filter(s -> !s.getDate().isBefore(start) && !s.getDate().isAfter(end));
    }
    
    // Unique value queries
    
    public Set<String> getUniqueProducts() {
        return sales.stream()
                .map(SaleRecord::getProductName)
                .collect(Collectors.toSet());
    }
    
    public Set<String> getUniqueCategories() {
        return sales.stream()
                .map(SaleRecord::getCategory)
                .collect(Collectors.toSet());
    }
    
    public Set<String> getUniqueCustomers() {
        return sales.stream()
                .map(SaleRecord::getCustomerId)
                .collect(Collectors.toSet());
    }
    
    public Set<String> getUniqueStores() {
        return sales.stream()
                .map(SaleRecord::getStoreName)
                .collect(Collectors.toSet());
    }
    
    
    
    public DoubleSummaryStatistics getSalesStatistics() {
        return sales.stream()
                .mapToDouble(SaleRecord::totalValue)
                .summaryStatistics();
    }
    
   
    
    public String generateSummary() {
        return sales.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),
                        Collectors.summingDouble(SaleRecord::totalValue),
                        (count, total) -> String.format(
                                "Total: %d sales, Revenue: $%,.2f, Average: $%,.2f",
                                count, total, count > 0 ? total / count : 0
                        )
                ));
    }
}
