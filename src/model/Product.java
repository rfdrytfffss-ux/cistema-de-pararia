package model;

import java.io.Serializable;
import java.util.Date;

public class Product implements Serializable {
    private static final long serialVersionUID = 2L;

    private String barcode;
    private String name;
    private String category;
    private double price;
    private double costPrice;
    private double stock;
    private double minStock;
    private Date expirationDate;
    private boolean isWeighted;

    public Product(String barcode, String name, String category, double price, double stock, Date expirationDate) {
        this.barcode = barcode;
        this.name = name;
        this.category = category;
        this.price = price;
        this.costPrice = price * 0.7; // Default 70% of selling price
        this.stock = stock;
        this.minStock = 1.0;
        this.expirationDate = expirationDate;
        this.isWeighted = false;
    }

    // Getters and Setters
    public String getBarcode() { return barcode; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public double getCostPrice() { return costPrice; }
    public double getStock() { return stock; }
    public double getMinStock() { return minStock; }
    public Date getExpirationDate() { return expirationDate; }
    public boolean isWeighted() { return isWeighted; }

    public void setStock(double stock) { this.stock = stock; }
    public void setMinStock(double minStock) { this.minStock = minStock; }
    public void setPrice(double price) { this.price = price; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }
    public void setWeighted(boolean weighted) { this.isWeighted = weighted; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public void setExpirationDate(Date expirationDate) { this.expirationDate = expirationDate; }

    public boolean isLowStock() {
        return this.stock <= this.minStock;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - R$ %.2f (Qtd: %.2f)", barcode, name, price, stock);
    }
}
