package model;

import java.io.Serializable;

public class SaleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Product product;
    private double quantity;
    private double unitPrice;

    public SaleItem(Product product, double quantity) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    public Product getProduct() { return product; }
    public double getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
}
