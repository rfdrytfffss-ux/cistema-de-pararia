package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Sale implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Date timestamp;
    private List<SaleItem> items;
    private double total;
    private String paymentMethod;
    private User operator;

    public Sale(int id, User operator) {
        this.id = id;
        this.timestamp = new Date();
        this.items = new ArrayList<>();
        this.operator = operator;
    }

    public void addItem(Product product, double quantity) {
        items.add(new SaleItem(product, quantity));
        calculateTotal();
    }

    private void calculateTotal() {
        total = 0;
        for (SaleItem item : items) {
            total += item.getSubtotal();
        }
    }

    public int getId() { return id; }
    public Date getTimestamp() { return timestamp; }
    public List<SaleItem> getItems() { return items; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String method) { this.paymentMethod = method; }
    public User getOperator() { return operator; }
}
