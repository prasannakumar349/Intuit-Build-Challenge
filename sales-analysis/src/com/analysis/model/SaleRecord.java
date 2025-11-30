package com.analysis.model;

import java.time.LocalDate;

/**
 * This class represents a sale record.
 */
public class SaleRecord {
    
    public enum SaleChannel {
        ONLINE, STORE
    }
    
    private String saleId;
    private LocalDate date;
    private String productName;
    private String category;
    private String genre;
    private SaleChannel channel;
    private int quantity;
    private double unitPrice;
    private String storeName;
    private String customerId;
    
    public SaleRecord(String saleId, LocalDate date, String productName, String category,
                      String genre, SaleChannel channel, int quantity, double unitPrice,
                      String storeName, String customerId) {
        this.saleId = saleId;
        this.date = date;
        this.productName = productName;
        this.category = category;
        this.genre = genre;
        this.channel = channel;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.storeName = storeName;
        this.customerId = customerId;
    }
    
    // Getters
    public String getSaleId() { return saleId; }
    public LocalDate getDate() { return date; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public String getGenre() { return genre; }
    public SaleChannel getChannel() { return channel; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public String getStoreName() { return storeName; }
    public String getCustomerId() { return customerId; }
    
    /**
     * Calculates the total value of the sale.
     */
    public double totalValue() {
        return quantity * unitPrice;
    }
    
    @Override
    public String toString() {
        return String.format("SaleRecord{id='%s', product='%s', qty=%d, total=%.2f}",
                saleId, productName, quantity, totalValue());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        SaleRecord that = (SaleRecord) obj;
        
        if (quantity != that.quantity) return false;
        if (Double.compare(that.unitPrice, unitPrice) != 0) return false;
        if (saleId != null ? !saleId.equals(that.saleId) : that.saleId != null) return false;
        if (date != null ? !date.equals(that.date) : that.date != null) return false;
        if (productName != null ? !productName.equals(that.productName) : that.productName != null) return false;
        if (category != null ? !category.equals(that.category) : that.category != null) return false;
        if (genre != null ? !genre.equals(that.genre) : that.genre != null) return false;
        if (channel != that.channel) return false;
        if (storeName != null ? !storeName.equals(that.storeName) : that.storeName != null) return false;
        return customerId != null ? customerId.equals(that.customerId) : that.customerId == null;
    }
    
    @Override
    public int hashCode() {
        int result;
        long temp;
        result = saleId != null ? saleId.hashCode() : 0;
        result = 31 * result + (date != null ? date.hashCode() : 0);
        result = 31 * result + (productName != null ? productName.hashCode() : 0);
        result = 31 * result + (category != null ? category.hashCode() : 0);
        result = 31 * result + (genre != null ? genre.hashCode() : 0);
        result = 31 * result + (channel != null ? channel.hashCode() : 0);
        result = 31 * result + quantity;
        temp = Double.doubleToLongBits(unitPrice);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        result = 31 * result + (storeName != null ? storeName.hashCode() : 0);
        result = 31 * result + (customerId != null ? customerId.hashCode() : 0);
        return result;
    }
}
