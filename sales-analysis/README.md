# Sales Analysis - Java Streams & Functional Programming

A comprehensive sales analysis application built with Java, demonstrating functional programming concepts using the Java Streams API. This project performs various analytical operations on sales data including aggregations, groupings, filtering, and statistical analysis.

##  Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Data Model](#data-model)
- [Setup Instructions](#setup-instructions)
- [Quick Start (Using Scripts)](#quick-start-using-scripts)
- [Manual Compilation & Running](#manual-compilation--running)
- [Testing](#testing)
- [Available Operations](#available-operations)
- [Usage Examples](#usage-examples)

##  Features

- **CSV Data Import**: Read and parse sales data from CSV files
- **Functional Programming**: Utilizes Java Streams API for data processing
- **Comprehensive Analytics**: 30+ analytical operations
- **Robust Testing**: Complete test coverage with JUnit 5
- **Type-Safe**: Strong typing with custom data models
- **Error Handling**: Graceful handling of invalid CSV data

##  Prerequisites

- **Java Development Kit (JDK)**: Version 17 or higher
- **Operating System**: macOS
- **Terminal/Command Line**: Basic command line knowledge

##  Project Structure

```
sales-analysis/
├── src/com/analysis/                    # Source code
│   ├── Main.java                        # Application entry point
│   ├── model/
│   │   └── SaleRecord.java              # Sale record data model
│   └── service/
│       ├── CsvReader.java               # CSV file reader & parser
│       └── SalesAnalysisService.java    # Analytics operations
│
├── test/com/analysis/service/           # Test code
│   ├── CsvReaderTest.java               # CSV reader tests
│   └── SalesAnalysisServiceTest.java    # Analytics service tests
│
├── data/
│   └── sales.csv                        # Sample sales data
│
├── lib/
│   └── junit-platform-console-standalone-1.10.1.jar  # JUnit testing library
│
├── out/                                 # Compiled output
│   ├── main/                            # Compiled source code
│   └── test/                            # Compiled test code
│
├── compile.sh                           # Script to compile source & tests
├── run.sh                               # Script to run the application
├── test.sh                              # Script to run tests
├── clean.sh                             # Script to clean build
│
└── README.md                            # This file
```

##  Data Model

### SaleRecord Fields

| Field        | Type         | Description                              |
|--------------|--------------|------------------------------------------|
| `saleId`     | String       | Unique identifier for the sale           |
| `date`       | LocalDate    | Date of the sale                         |
| `productName`| String       | Name of the product sold                 |
| `category`   | String       | Product category (e.g., Tech, Fiction)   |
| `genre`      | String       | Product genre/subcategory                |
| `channel`    | SaleChannel  | Sales channel (ONLINE or STORE)          |
| `quantity`   | int          | Number of units sold                     |
| `unitPrice`  | double       | Price per unit                           |
| `storeName`  | String       | Name of the store                        |
| `customerId` | String       | Customer identifier                      |

### CSV Format

```csv
saleId,date,productName,category,genre,channel,quantity,unitPrice,storeName,customerId
SALE001,2024-01-15,Clean Code,Technology,Programming,STORE,2,45.99,Barnes Noble,CUST001
```

##  Setup Instructions

### Step 1: Download JUnit (One-Time Setup)

The JUnit JAR is already included in the `lib/` folder. If you need to download it again:

```bash
cd /path/to/sales-analysis/lib
curl -L -O https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.1/junit-platform-console-standalone-1.10.1.jar
cd ..
```

### Step 2: Verify Directory Structure

Ensure you have the following structure:
```bash
ls -la
# Should show: data/, lib/, src/, test/, README.md
```

##  Quick Start (Using Scripts)

**Recommended for beginners!** These are the shell scripts to simplify building and running the project.

**Note:** First, navigate to the project directory:
```bash
cd /path/to/sales-analysis
```
Replace `/path/to/sales-analysis` with your actual project location.

### Available Scripts

| Script | Description |
|--------|-------------|
| `./compile.sh` | Compiles source code and tests |
| `./run.sh` | Runs the application (auto-compiles if needed) |
| `./test.sh` | Runs all tests (auto-compiles if needed) |
| `./clean.sh` | Cleans compiled output |

### Quick Commands

**1. Compile everything:**
```bash
./compile.sh
```

**2. Run the application:**
```bash
./run.sh
```

**3. Run all tests:**
```bash
./test.sh
```

**4. Run specific tests:**
```bash
./test.sh csv       # Run CsvReaderTest only
./test.sh service   # Run SalesAnalysisServiceTest only
```

**5. Clean build:**
```bash
./clean.sh
```

### All-in-One Quick Start

```bash
# Navigate to project and run
cd /path/to/sales-analysis
./compile.sh    # Compile everything
./test.sh       # Run all tests
./run.sh        # Run the application
```

**Note:** The scripts will automatically check if compilation is needed and compile if necessary before running/testing.

##  Manual Compilation & Running

**For advanced users who prefer manual control:**

### Clean Build (Recommended First Time)

```bash
# Navigate to project directory
cd /path/to/sales-analysis

# Clean previous builds and create output directories
rm -rf out/*
mkdir -p out/main out/test

# Compile source code
javac -d out/main src/com/analysis/model/*.java src/com/analysis/service/*.java src/com/analysis/*.java

# Compile tests
javac -cp "lib/junit-platform-console-standalone-1.10.1.jar:out/main" -d out/test test/com/analysis/service/*.java
```

### Run the Application

```bash
java -cp out/main com.analysis.Main
```

##  Testing

### Run All Tests

```bash
java -jar lib/junit-platform-console-standalone-1.10.1.jar --class-path out/main:out/test --scan-class-path
```

### Run Specific Test Class

**CsvReaderTest only:**
```bash
java -jar lib/junit-platform-console-standalone-1.10.1.jar --class-path out/main:out/test --select-class com.analysis.service.CsvReaderTest
```

**SalesAnalysisServiceTest only:**
```bash
java -jar lib/junit-platform-console-standalone-1.10.1.jar --class-path out/main:out/test --select-class com.analysis.service.SalesAnalysisServiceTest
```
### Expected Output

The application will read `data/sales.csv` and display comprehensive analytics:

```
  SALES DATA ANALYSIS
  Java Functional Programming

 Loaded 50 sales records
========================================

BASIC STATISTICS
----------------------------------------
Total Sales:        $4,433.25
Average Sale:       $88.67
Max Sale:           $214.95
Min Sale:           $31.98
Total Records:      50
Total Quantity:     175

SALES BY CATEGORY
----------------------------------------
  Technology      $2,284.54
  Fiction         $746.45
  Thriller        $415.75
  SciFi           $357.82
  Fantasy         $351.80
  Business        $276.89

TOP 5 PRODUCTS BY SALES
----------------------------------------
  1. JavaScript Guide          $767.85
  2. Clean Code                $713.84
  3. The Pragmatic Programmer  $503.90
  4. The Da Vinci Code         $415.75
  5. 1984                      $380.70

SALES BY STORE
----------------------------------------
  Amazon          $2,875.90
  Barnes Noble    $819.69
  Waterstones     $737.66

SALES BY CHANNEL
----------------------------------------
  STORE      $1,557.35
  ONLINE     $2,875.90

TOP 5 CUSTOMERS
----------------------------------------
  1. CUST002    $535.86
  2. CUST006    $429.86
  3. CUST001    $371.82
  4. CUST008    $366.85
  5. CUST003    $364.83

SALES BY MONTH
----------------------------------------
  JANUARY    $3,356.67
  FEBRUARY   $1,076.58

TRANSACTION COUNT BY CATEGORY
----------------------------------------
  Thriller        5
  Technology      19
  Fantasy         5
  SciFi           6
  Fiction         11
  Business        4

AVERAGE UNIT PRICE BY CATEGORY
----------------------------------------
  Thriller        $16.99
  Technology      $51.73
  Fantasy         $17.99
  SciFi           $19.82
  Fiction         $13.90
  Business        $25.49

SUMMARY
----------------------------------------
  Total: 50 sales, Revenue: $4,433.25, Average: $88.67
  Products:   10
  Categories: [Technology, Thriller, Fantasy, SciFi, Fiction, Business]
  Customers:  17
  Stores:     [Waterstones, Amazon, Barnes Noble]

========================================
       ANALYSIS COMPLETE
```

### Expected Test Output

When running `./test.sh`, you should see all 44 tests pass:

```
Test run finished after 86 ms
[         5 containers found      ]
[         0 containers skipped    ]
[         5 containers started    ]
[         0 containers aborted    ]
[         5 containers successful ]
[         0 containers failed     ]
[        44 tests found           ]
[         0 tests skipped         ]
[        44 tests started         ]
[         0 tests aborted         ]
[        44 tests successful      ]
[         0 tests failed          ]

✓ All tests passed!
```


### Test Coverage

- **Total Tests**: 44
- **CsvReaderTest**: 7 tests
  - CSV parsing validation
  - Error handling (invalid dates, enums, numbers)
  - File reading operations
  
- **SalesAnalysisServiceTest**: 37 tests
  - Basic aggregations
  - Grouping operations
  - Filtering and sorting
  - Statistical analysis

##  Available Operations

### Basic Aggregations
```java
getTotalSales()              // Total revenue
getAverageSales()            // Average sale value
getMaxSales()                // Maximum sale value
getMinSales()                // Minimum sale value
getTotalRecords()            // Count of sales records
getTotalQuantity()           // Total units sold
getSalesStatistics()         // Summary statistics
```

### Grouping by Category
```java
getSalesByCategory()                    // Revenue per category
getQuantityByCategory()                 // Units sold per category
getTransactionCountByCategory()         // Transaction count per category
getAverageUnitPriceByCategory()        // Avg unit price per category
getAverageOrderValueByCategory()       // Avg order value per category
getTopCategoriesBySales(n)             // Top N categories
```

### Grouping by Product
```java
getSalesByProduct()                     // Revenue per product
getQuantityByProduct()                  // Units sold per product
getTransactionCountByProduct()          // Transaction count per product
getTopProductsBySales(n)                // Top N products
getProductsAboveThreshold(threshold)    // Products above revenue threshold
```

### Grouping by Store
```java
getSalesByStore()                       // Revenue per store
getAverageOrderValueByStore()           // Avg order value per store
getTopStoresBySales(n)                  // Top N stores
```

### Grouping by Customer
```java
getSalesByCustomer()                    // Revenue per customer
getTopCustomersBySales(n)               // Top N customers
```

### Grouping by Channel
```java
getSalesByChannel()                     // Revenue by channel (ONLINE vs STORE)
```

### Time-Based Analysis
```java
getSalesByDate()                        // Daily sales (TreeMap)
getSalesByMonth()                       // Monthly sales
getTopDaysBySales(n)                    // Top N days by revenue
getSalesInDateRange(start, end)         // Sales within date range
```

### Advanced Operations
```java
getSalesByCategoryAndStore()            // Nested grouping
getQuantityByMonthAndCategory()         // Nested grouping by time & category
getHighValueSalesByCategory(threshold)  // Filter + group
filter(predicate)                       // Custom filtering
```

### Unique Value Queries
```java
getUniqueProducts()                     // Distinct products
getUniqueCategories()                   // Distinct categories
getUniqueCustomers()                    // Distinct customers
getUniqueStores()                       // Distinct stores
```

### Summary & Reports
```java
generateSummary()                       // Formatted summary string
```

##  Usage Examples

### Example 1: Basic Analytics

```java
// Create service from CSV data
Path csvPath = Paths.get("data/sales.csv");
List<SaleRecord> sales = CsvReader.readFromFile(csvPath);
SalesAnalysisService service = new SalesAnalysisService(sales);

// Get total revenue
double totalRevenue = service.getTotalSales();
System.out.println("Total Revenue: $" + totalRevenue);

// Get top 5 products
List<String> topProducts = service.getTopProductsBySales(5);
System.out.println("Top Products: " + topProducts);
```

### Example 2: Category Analysis

```java
// Revenue by category
Map<String, Double> categoryRevenue = service.getSalesByCategory();
categoryRevenue.forEach((category, revenue) -> 
    System.out.printf("%s: $%.2f%n", category, revenue)
);

// Average order value by category
Map<String, Double> avgOrderValue = service.getAverageOrderValueByCategory();
```

### Example 3: Filtering

```java
// Sales in date range
LocalDate start = LocalDate.of(2024, 1, 1);
LocalDate end = LocalDate.of(2024, 1, 31);
List<SaleRecord> januarySales = service.getSalesInDateRange(start, end);

// High-value sales by category
Map<String, Double> highValueSales = service.getHighValueSalesByCategory(100.0);

// Custom filtering
List<SaleRecord> onlineSales = service.filter(
    sale -> sale.getChannel() == SaleChannel.ONLINE
);
```

##  Troubleshooting

### Issue: "class file not found"
**Solution**: Make sure to compile source code before tests
```bash
javac -d out/main src/com/analysis/model/*.java src/com/analysis/service/*.java src/com/analysis/*.java
```

### Issue: "Invalid CSV line"
**Solution**: Ensure CSV file has exactly 10 fields per line matching the format:
```
saleId,date,productName,category,genre,channel,quantity,unitPrice,storeName,customerId
```

### Issue: Tests failing
**Solution**: Clean and rebuild:
```bash
rm -rf out/*
mkdir -p out/main out/test
# Then recompile as shown above
```


