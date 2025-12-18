package lk.webpoint.dto;

import java.time.LocalDate;

public class CashbillDTO {
    private int billId; // Add this field
    private LocalDate billDate;
    private int itemQuantity;
    private double totalPrice;
    private double netPrice;
    private String paymentMethod;

    // Constructors, getters, and setters
    public CashbillDTO() {
    }

    public CashbillDTO(LocalDate billDate, int itemQuantity, double totalPrice, double netPrice, String paymentMethod) {
        this.billDate = billDate;
        this.itemQuantity = itemQuantity;
        this.totalPrice = totalPrice;
        this.netPrice = netPrice;
        this.paymentMethod = paymentMethod;
    }

    // Add getter and setter for billId
    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }


    // Getters and setters
    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public int getItemQuantity() {
        return itemQuantity;
    }

    public void setItemQuantity(int itemQuantity) {
        this.itemQuantity = itemQuantity;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getNetPrice() {
        return netPrice;
    }

    public void setNetPrice(double netPrice) {
        this.netPrice = netPrice;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}