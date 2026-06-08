package com.example.nasia;

public class Booking {
    private String id;
    private String userId;
    private String userName;
    private String itemName;
    private String itemId;
    private String type; // rent_pet, buy_pet, buy_product
    private double totalPrice;
    private int quantity;
    private String date;
    private String status;

    public Booking() {}

    public Booking(String id, String userId, String userName, String itemName, String itemId, String type, double totalPrice, int quantity, String date, String status) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.itemName = itemName;
        this.itemId = itemId;
        this.type = type;
        this.totalPrice = totalPrice;
        this.quantity = quantity;
        this.date = date;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
