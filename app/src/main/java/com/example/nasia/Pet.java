package com.example.nasia;

public class Pet {
    private String id;
    private String name;
    private String category;
    private double price;
    private double rentPrice;
    private String status;

    public Pet() {
        // Default constructor required for calls to DataSnapshot.getValue(Pet.class)
    }

    public Pet(String id, String name, String category, double price, double rentPrice, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.rentPrice = rentPrice;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getRentPrice() { return rentPrice; }
    public void setRentPrice(double rentPrice) { this.rentPrice = rentPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
