package com.analysis.service;

import com.analysis.model.SaleRecord;
import com.analysis.model.SaleRecord.SaleChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.Month;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 *  Unit tests for SalesAnalysisService.
 *  Performs aggregation, grouping, and filtering operations.
 */
class SalesAnalysisServiceTest {

    private List<SaleRecord> sales;
    private SalesAnalysisService service;

    @BeforeEach
    void setUp() {
        // Dataset (6 Sales Records) chosen so that groupings & top-N logic are easy to reason about.
        sales = List.of(
                // saleId, date, productName, category, genre, channel, quantity, unitPrice, storeName, customerId
                new SaleRecord("O1",
                        LocalDate.of(2024, 1, 10),
                        "Book A", "Tech", "Programming",
                        SaleChannel.ONLINE, 2, 50.0,
                        "Amazon", "C1"),          // total = 100

                new SaleRecord("O2",
                        LocalDate.of(2024, 1, 11),
                        "Book B", "Fiction", "Novel",
                        SaleChannel.STORE, 1, 30.0,
                        "Barnes", "C2"),          // total = 30

                new SaleRecord("O3",
                        LocalDate.of(2024, 2, 5),
                        "Book A", "Tech", "Programming",
                        SaleChannel.ONLINE, 1, 50.0,
                        "Amazon", "C1"),          // total = 50

                new SaleRecord("O4",
                        LocalDate.of(2024, 2, 20),
                        "Book C", "Tech", "Programming",
                        SaleChannel.ONLINE, 3, 40.0,
                        "Waterstones", "C3"),     // total = 120

                new SaleRecord("O5",
                        LocalDate.of(2024, 3, 15),
                        "Book D", "Business", "Mgmt",
                        SaleChannel.STORE, 4, 25.0,
                        "Barnes", "C1"),          // total = 100

                new SaleRecord("O6",
                        LocalDate.of(2024, 3, 20),
                        "Book E", "Fiction", "Novel",
                        SaleChannel.ONLINE, 2, 15.0,
                        "Amazon", "C2")           // total = 30
        );

        service = new SalesAnalysisService(sales);
    }

    /* Basic aggregations */

    @Test
    void getTotalSales_returnsSumOfTotals() {
        // 100 + 30 + 50 + 120 + 100 + 30 = 430
        assertEquals(430.0, service.getTotalSales(), 1e-6);
    }

    @Test
    void getAverageSales_returnsAverageOfTotals() {
        // 430 / 6 = 71.666...
        assertEquals(71.6667, service.getAverageSales(), 1e-3);
    }

    @Test
    void getMaxSales_returnsMaxTransactionValue() {
        // Max of [100, 30, 50, 120, 100, 30] = 120
        assertEquals(120.0, service.getMaxSales(), 1e-6);
    }

    @Test
    void getMinSales_returnsMinTransactionValue() {
        // Min is 30
        assertEquals(30.0, service.getMinSales(), 1e-6);
    }

    @Test
    void getTotalRecords_returnsNumberOfRecords() {
        assertEquals(6L, service.getTotalRecords());
    }

    @Test
    void getTotalQuantity_returnsSumOfQuantities() {
        // 2 + 1 + 1 + 3 + 4 + 2 = 13
        assertEquals(13, service.getTotalQuantity());
    }

    /* Category-based aggregations */

    @Test
    void getSalesByCategory_groupsAndSumsCorrectly() {
        Map<String, Double> byCategory = service.getSalesByCategory();

        // Tech: 100 + 50 + 120 = 270
        assertEquals(270.0, byCategory.get("Tech"), 1e-6);
        // Fiction: 30 + 30 = 60
        assertEquals(60.0, byCategory.get("Fiction"), 1e-6);
        // Business: 100
        assertEquals(100.0, byCategory.get("Business"), 1e-6);
    }

    @Test
    void getQuantityByCategory_groupsAndSumsQuantities() {
        Map<String, Integer> qtyByCategory = service.getQuantityByCategory();

        assertEquals(6, qtyByCategory.get("Tech"));      // 2 + 1 + 3
        assertEquals(3, qtyByCategory.get("Fiction"));   // 1 + 2
        assertEquals(4, qtyByCategory.get("Business"));  // 4
    }

    @Test
    void getTransactionCountByCategory_countsTransactions() {
        Map<String, Long> countByCategory = service.getTransactionCountByCategory();

        assertEquals(3L, countByCategory.get("Tech"));
        assertEquals(2L, countByCategory.get("Fiction"));
        assertEquals(1L, countByCategory.get("Business"));
    }

    @Test
    void getAverageUnitPriceByCategory_computesCorrectly() {
        Map<String, Double> avgUnitPriceByCategory = service.getAverageUnitPriceByCategory();

        // Tech: average unit price = (50 + 50 + 40) / 3 = 46.666...
        assertEquals(46.6667, avgUnitPriceByCategory.get("Tech"), 1e-3);

        assertEquals(22.5, avgUnitPriceByCategory.get("Fiction"), 1e-6);
        // Business: average unit price = (25) / 1 = 25
        assertEquals(25.0, avgUnitPriceByCategory.get("Business"), 1e-6);
    }

    @Test
    void getAverageOrderValueByCategory_computesCorrectly() {
        Map<String, Double> avgOrderByCategory = service.getAverageOrderValueByCategory();

        // Tech: average order value = (100 + 50 + 120) / 3 = 90
        assertEquals(90.0, avgOrderByCategory.get("Tech"), 1e-6);
        // Fiction: average order value = (30 + 30) / 2 = 30
        assertEquals(30.0, avgOrderByCategory.get("Fiction"), 1e-6);
        // Business: average order value = 100
        assertEquals(100.0, avgOrderByCategory.get("Business"), 1e-6);
    }

    /* Product-based aggregations */

    @Test
    void getSalesByProduct_groupsAndSumsCorrectly() {
        Map<String, Double> byProduct = service.getSalesByProduct();

        assertEquals(150.0, byProduct.get("Book A"), 1e-6); // 100 + 50
        assertEquals(30.0, byProduct.get("Book B"), 1e-6);
        assertEquals(120.0, byProduct.get("Book C"), 1e-6);
        assertEquals(100.0, byProduct.get("Book D"), 1e-6);
        assertEquals(30.0, byProduct.get("Book E"), 1e-6);
    }

    @Test
    void getQuantityByProduct_groupsAndSumsQuantities() {
        Map<String, Integer> qtyByProduct = service.getQuantityByProduct();

        assertEquals(3, qtyByProduct.get("Book A")); // 2 + 1
        assertEquals(1, qtyByProduct.get("Book B"));
        assertEquals(3, qtyByProduct.get("Book C"));
        assertEquals(4, qtyByProduct.get("Book D"));
        assertEquals(2, qtyByProduct.get("Book E"));
    }

    @Test
    void getTransactionCountByProduct_countsTransactions() {
        Map<String, Long> countByProduct = service.getTransactionCountByProduct();

        assertEquals(2L, countByProduct.get("Book A"));
        assertEquals(1L, countByProduct.get("Book B"));
        assertEquals(1L, countByProduct.get("Book C"));
        assertEquals(1L, countByProduct.get("Book D"));
        assertEquals(1L, countByProduct.get("Book E"));
    }

    /* Store / Channel / Customer aggregations */

    @Test
    void getSalesByStore_groupsAndSumsCorrectly() {
        Map<String, Double> byStore = service.getSalesByStore();

        assertEquals(180.0, byStore.get("Amazon"), 1e-6);      // 100 + 50 + 30
        assertEquals(130.0, byStore.get("Barnes"), 1e-6);      // 30 + 100
        assertEquals(120.0, byStore.get("Waterstones"), 1e-6); // 120
    }

    @Test
    void getAverageOrderValueByStore_computesCorrectly() {
        Map<String, Double> avgByStore = service.getAverageOrderValueByStore();

        // Amazon: average order value = [100, 50, 30] -> 180 / 3 = 60
        assertEquals(60.0, avgByStore.get("Amazon"), 1e-6);
        // Barnes: average order value = [30, 100] -> 130 / 2 = 65
        assertEquals(65.0, avgByStore.get("Barnes"), 1e-6);
        // Waterstones: average order value = [120] -> 120
        assertEquals(120.0, avgByStore.get("Waterstones"), 1e-6);
    }

    @Test
    void getSalesByChannel_groupsAndSumsCorrectly() {
        Map<SaleChannel, Double> byChannel = service.getSalesByChannel();

        assertEquals(300.0, byChannel.get(SaleChannel.ONLINE), 1e-6); // 100 + 50 + 120 + 30
        assertEquals(130.0, byChannel.get(SaleChannel.STORE), 1e-6);  // 30 + 100
    }

    @Test
    void getSalesByCustomer_groupsAndSumsCorrectly() {
        Map<String, Double> byCustomer = service.getSalesByCustomer();

        assertEquals(250.0, byCustomer.get("C1"), 1e-6); // 100 + 50 + 100
        assertEquals(60.0, byCustomer.get("C2"), 1e-6);  // 30 + 30
        assertEquals(120.0, byCustomer.get("C3"), 1e-6); // 120
    }

    /* Date-based aggregations */

    @Test
    void getSalesByDate_groupsByDateUsingTreeMap() {
        Map<LocalDate, Double> byDate = service.getSalesByDate();

        assertEquals(6, byDate.size());
        assertEquals(100.0, byDate.get(LocalDate.of(2024, 1, 10)), 1e-6);
        assertEquals(30.0, byDate.get(LocalDate.of(2024, 1, 11)), 1e-6);
        assertEquals(50.0, byDate.get(LocalDate.of(2024, 2, 5)), 1e-6);
        assertEquals(120.0, byDate.get(LocalDate.of(2024, 2, 20)), 1e-6);
        assertEquals(100.0, byDate.get(LocalDate.of(2024, 3, 15)), 1e-6);
        assertEquals(30.0, byDate.get(LocalDate.of(2024, 3, 20)), 1e-6);
    }

    @Test
    void getSalesByMonth_groupsAndSumsCorrectly() {
        Map<Month, Double> byMonth = service.getSalesByMonth();

        assertEquals(130.0, byMonth.get(Month.JANUARY), 1e-6);  // 100 + 30
        assertEquals(170.0, byMonth.get(Month.FEBRUARY), 1e-6); // 50 + 120
        assertEquals(130.0, byMonth.get(Month.MARCH), 1e-6);    // 100 + 30
    }

    /* Top-N methods */

    @Test
    void getTopProductsBySales_returnsProductsInDescendingOrder() {
        List<String> top2 = service.getTopProductsBySales(2);

        // Totals: Book A=150, Book C=120, Book D=100, Book B=30, Book E=30
        assertEquals(List.of("Book A", "Book C"), top2);
    }

    @Test
    void getTopCategoriesBySales_returnsCategoriesInDescendingOrder() {
        List<String> top2 = service.getTopCategoriesBySales(2);

        // Tech=270, Business=100, Fiction=60
        assertEquals(List.of("Tech", "Business"), top2);
    }

    @Test
    void getTopStoresBySales_returnsStoresInDescendingOrder() {
        List<String> top2 = service.getTopStoresBySales(2);

        // Amazon=180, Barnes=130, Waterstones=120
        assertEquals(List.of("Amazon", "Barnes"), top2);
    }

    @Test
    void getTopCustomersBySales_returnsCustomersInDescendingOrder() {
        List<String> top2 = service.getTopCustomersBySales(2);

        // C1=250, C3=120, C2=60
        assertEquals(List.of("C1", "C3"), top2);
    }

    @Test
    void getTopDaysBySales_returnsHighestSalesDay() {
        List<LocalDate> top1 = service.getTopDaysBySales(1);

        // Highest is 120 on 2024-02-20
        assertEquals(1, top1.size());
        assertEquals(LocalDate.of(2024, 2, 20), top1.get(0));
    }

    /* Nested groupings */

    /* Category-based and store-based aggregations */
    @Test
    void getSalesByCategoryAndStore_groupsByCategoryThenStore() {
        Map<String, Map<String, Double>> result = service.getSalesByCategoryAndStore();

        // Tech: Amazon=150 (100 + 50), Waterstones=120
        assertEquals(150.0, result.get("Tech").get("Amazon"), 1e-6);
        assertEquals(120.0, result.get("Tech").get("Waterstones"), 1e-6);

        // Fiction: Barnes=30, Amazon=30
        assertEquals(30.0, result.get("Fiction").get("Barnes"), 1e-6);
        assertEquals(30.0, result.get("Fiction").get("Amazon"), 1e-6);

        // Business: Barnes=100
        assertEquals(100.0, result.get("Business").get("Barnes"), 1e-6);
    }

    @Test
    void getQuantityByMonthAndCategory_groupsCorrectly() {
        Map<Month, Map<String, Integer>> result = service.getQuantityByMonthAndCategory();

        // JAN: Tech=2, Fiction=1
        assertEquals(2, result.get(Month.JANUARY).get("Tech"));
        assertEquals(1, result.get(Month.JANUARY).get("Fiction"));

        // FEB: Tech=1+3=4
        assertEquals(4, result.get(Month.FEBRUARY).get("Tech"));

        // MAR: Business=4, Fiction=2
        assertEquals(4, result.get(Month.MARCH).get("Business"));
        assertEquals(2, result.get(Month.MARCH).get("Fiction"));
    }

    /* Filters & thresholds */

    @Test
    void getHighValueSalesByCategory_filtersByThresholdAndGroups() {
        // threshold=90 -> keep transactions > 90: O1(100), O4(120), O5(100)
        Map<String, Double> result = service.getHighValueSalesByCategory(90.0);

        // Tech: 100 + 120 = 220
        assertEquals(220.0, result.get("Tech"), 1e-6);
        // Business: 100
        assertEquals(100.0, result.get("Business"), 1e-6);
        // Fiction should be absent
        assertFalse(result.containsKey("Fiction"));
    }

    @Test
    void getProductsAboveThreshold_returnsProductsWithAggregatedTotalAboveThreshold() {
        // Totals: Book A=150, Book C=120, Book D=100, Book B=30, Book E=30
        Set<String> result = service.getProductsAboveThreshold(110.0);

        assertEquals(Set.of("Book A", "Book C"), result);
    }

    @Test
    void filter_appliesCustomPredicate() {
        // Only "Tech" category
        List<SaleRecord> techSales = service.filter(s -> "Tech".equals(s.getCategory()));

        assertEquals(3, techSales.size());
        assertTrue(techSales.stream().allMatch(s -> "Tech".equals(s.getCategory())));
    }

    @Test
    void getSalesInDateRange_returnsInclusiveRange() {
        // Range: 2024-02-01 to 2024-03-01 -> O3(2024-02-05), O4(2024-02-20)
        List<SaleRecord> result = service.getSalesInDateRange(
                LocalDate.of(2024, 2, 1),
                LocalDate.of(2024, 3, 1)
        );

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(s ->
                !s.getDate().isBefore(LocalDate.of(2024, 2, 1)) &&
                !s.getDate().isAfter(LocalDate.of(2024, 3, 1))
        ));
    }

    /* Unique-value helpers */

    @Test
    void getUniqueProducts_returnsAllDistinctProducts() {
        Set<String> products = service.getUniqueProducts();
        assertEquals(Set.of("Book A", "Book B", "Book C", "Book D", "Book E"), products);
    }

    @Test
    void getUniqueCategories_returnsAllDistinctCategories() {
        Set<String> categories = service.getUniqueCategories();
        assertEquals(Set.of("Tech", "Fiction", "Business"), categories);
    }

    @Test
    void getUniqueCustomers_returnsAllDistinctCustomers() {
        Set<String> customers = service.getUniqueCustomers();
        assertEquals(Set.of("C1", "C2", "C3"), customers);
    }

    @Test
    void getUniqueStores_returnsAllDistinctStores() {
        Set<String> stores = service.getUniqueStores();
        assertEquals(Set.of("Amazon", "Barnes", "Waterstones"), stores);
    }

    /* DoubleSummaryStatistics */

    @Test
    void getSalesStatistics_returnsCorrectDoubleSummaryStatistics() {
        DoubleSummaryStatistics stats = service.getSalesStatistics();

        assertEquals(6L, stats.getCount());
        assertEquals(430.0, stats.getSum(), 1e-6);
        assertEquals(120.0, stats.getMax(), 1e-6);
        assertEquals(30.0, stats.getMin(), 1e-6);
        assertEquals(71.6667, stats.getAverage(), 1e-3);
    }

    @Test
    void generateSummary_returnsFormattedString() {
        String summary = service.generateSummary();

        // Expected: "Total: 6 sales, Revenue: $430.00, Average: $71.67"
        assertTrue(summary.startsWith("Total: 6 sales"));
        assertTrue(summary.contains("Revenue: $430.00"));
        assertTrue(summary.contains("Average: $71.67"));
    }
}
