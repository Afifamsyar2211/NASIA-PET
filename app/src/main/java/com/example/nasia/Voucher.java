package com.example.nasia;

public class Voucher {
    private String id;
    private String name;
    private String code;
    private int discount_amount;

    public Voucher() {
        // Required for Firebase
    }

    public Voucher(String id, String name, String code, int discount_amount) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.discount_amount = discount_amount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public int getDiscount_amount() { return discount_amount; }
    public void setDiscount_amount(int discount_amount) { this.discount_amount = discount_amount; }
}
