package com.example.nasia;

public class OrderItem {
    private String id; // Subcollection doc ID
    private String parentOrderId; // Parent "order" collection doc ID
    private String itemId; // pet_id or product_id
    private String itemName;
    private String type; // Buy Pet, Rent Pet, Buy Product
    private double totalPrice;
    private int quantity;
    private String details;

    public OrderItem() {}

    public OrderItem(String id, String parentOrderId, String itemId, String itemName, String type, double totalPrice, int quantity, String details) {
        this.id = id;
        this.parentOrderId = parentOrderId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.type = type;
        this.totalPrice = totalPrice;
        this.quantity = quantity;
        this.details = details;
    }

    public String getId() { return id; }
    public String getParentOrderId() { return parentOrderId; }
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getType() { return type; }
    public double getTotalPrice() { return totalPrice; }
    public int getQuantity() { return quantity; }
    public String getDetails() { return details; }
}
