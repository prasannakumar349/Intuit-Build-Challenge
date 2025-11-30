package com.analysis.service;

import com.analysis.model.SaleRecord;
import com.analysis.model.SaleRecord.SaleChannel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 *  Unit tests for CsvReader.
 */
class CsvReaderTest {


    @Test
    void parseLine_validLine_returnsSaleRecord() {
        String line = "O_001,2024-11-10,The Pragmatic Programmer,Technology,Programming,ONLINE,2,49.99,Amazon,USA";

        SaleRecord record = CsvReader.parseLine(line);

        assertNotNull(record, "Record should not be null for a valid line");

        // If SaleRecord has equals/hashCode, this is the cleanest way:
        SaleRecord expected = new SaleRecord(
                "O_001",
                LocalDate.parse("2024-11-10"),
                "The Pragmatic Programmer",
                "Technology",
                "Programming",
                SaleChannel.ONLINE,
                2,
                49.99,
                "Amazon",
                "USA"
        );

        assertEquals(expected, record, "Parsed SaleRecord does not match expected");
    }

    @Test
    void parseLine_invalidFieldCount_returnsNull() {
        // Invalid field count
        String line = "O_002,2024-11-10,Incomplete";

        SaleRecord record = CsvReader.parseLine(line);

        assertNull(record, "Record should be null when CSV line has invalid field count");
    }

    @Test
    void parseLine_invalidDate_returnsNull() {
        // Invalid Sales Record date format
        String line = "O_003,10-11-2024,Book,Category,Genre,ONLINE,1,19.99,Store,Region";

        SaleRecord record = CsvReader.parseLine(line);

        assertNull(record, "Record should be null when date cannot be parsed");
    }

    @Test
    void parseLine_invalidEnum_returnsNull() {
        // Invalid Sales Record SaleChannel enum value
        String line = "O_004,2024-11-10,Book,Category,Genre,MOBILE,1,19.99,Store,Region";

        SaleRecord record = CsvReader.parseLine(line);

        assertNull(record, "Record should be null when SaleChannel enum value is invalid");
    }

    @Test
    void parseLine_invalidNumber_returnsNull() {
        // Non-numeric Sales Record quantity
        String line = "O_005,2024-11-10,Book,Category,Genre,ONLINE,abc,19.99,Store,Region";

        SaleRecord record = CsvReader.parseLine(line);

        assertNull(record, "Record should be null when numeric fields cannot be parsed");
    }



    @Test
    void readFromFile_validFile_returnsListOfSaleRecords(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("sales.csv");

        // Header + 2 valid lines + 1 blank + 1 invalid (wrong field count)
        String content = String.join(System.lineSeparator(),
                "orderId,orderDate,productName,category,genre,channel,quantity,unitPrice,store,region",
                "O_001,2024-11-10,The Pragmatic Programmer,Technology,Programming,ONLINE,2,49.99,Amazon,USA",
                "O_002,2024-11-11,Clean Code,Technology,Programming,STORE,1,39.99,Barnes & Noble,USA",
                "",  // blank line
                "BAD_LINE,2024-11-12,Too,Few,Fields" // invalid, only 5 fields
        );

        Files.writeString(csvFile, content);

        List<SaleRecord> records = CsvReader.readFromFile(csvFile);

        assertEquals(2, records.size(), "Only the 2 valid data lines should be parsed");

        SaleRecord expected1 = new SaleRecord(
                "O_001",
                LocalDate.parse("2024-11-10"),
                "The Pragmatic Programmer",
                "Technology",
                "Programming",
                SaleChannel.ONLINE,
                2,
                49.99,
                "Amazon",
                "USA"
        );

        SaleRecord expected2 = new SaleRecord(
            "O_002",
            LocalDate.parse("2024-11-11"),
            "Clean Code",
            "Technology",
            "Programming",
            SaleChannel.STORE,
            1,
            39.99,
            "Barnes & Noble",
            "USA"
        );

        assertTrue(records.contains(expected1), "Records should contain first expected SaleRecord");
        assertTrue(records.contains(expected2), "Records should contain second expected SaleRecord");
    }

    @Test
    void readFromFile_emptyFile_returnsEmptyList(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("empty.csv");

        // Only Sales Record header, no data
        String content = "orderId,orderDate,productName,category,genre,channel,quantity,unitPrice,store,region";
        Files.writeString(csvFile, content);

        List<SaleRecord> records = CsvReader.readFromFile(csvFile);

        assertNotNull(records, "Result should never be null");
        assertTrue(records.isEmpty(), "No data rows -> empty list");
    }
}
