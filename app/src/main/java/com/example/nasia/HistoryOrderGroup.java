package com.example.nasia;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistoryOrderGroup {
    private String orderId;
    private String status;
    private Date orderDate;
    private double totalAmount;
    private double amountPaid;
    private List<OrderItem> items;

    public HistoryOrderGroup() {
        this.items = new ArrayList<>();
    }

    public HistoryOrderGroup(String orderId, String status, Date orderDate, double totalAmount, double amountPaid) {
        this.orderId = orderId;
        this.status = status;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
        this.items = new ArrayList<>();
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public List<OrderItem> getItems() { return items; }
    public void addItem(OrderItem item) { this.items.add(item); }
}
