package lk.webpoint.entity;

import java.time.LocalDateTime;

public class CreditBillItem {
    private int id;
    private int creditbillId;
    private String itemNameList;
    private double itemNetPriceList;
    private int quantity;
    private LocalDateTime createdAt;

    // Constructors
    public CreditBillItem() {
    }

    public CreditBillItem(int creditbillId, String itemNameList,
                          double itemNetPriceList, int quantity) {
        this.creditbillId = creditbillId;
        this.itemNameList = itemNameList;
        this.itemNetPriceList = itemNetPriceList;
        this.quantity = quantity;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCreditbillId() {
        return creditbillId;
    }

    public void setCreditbillId(int creditbillId) {
        this.creditbillId = creditbillId;
    }

    public String getItemNameList() {
        return itemNameList;
    }

    public void setItemNameList(String itemNameList) {
        this.itemNameList = itemNameList;
    }

    public double getItemNetPriceList() {
        return itemNetPriceList;
    }

    public void setItemNetPriceList(double itemNetPriceList) {
        this.itemNetPriceList = itemNetPriceList;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}