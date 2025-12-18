// File name: BillMaster.java
package lk.webpoint.entity;

import java.time.LocalDate;
import java.time.LocalTime;

public class BillMaster {
    private String billId;
    private LocalDate billDate;
    private LocalTime billTime;
    private String customerName;
    private String userName;
    private int itemQuantity;
    private double totalPrice;
    private double discountPrice;
    private double exchange;
    private double netPrice;
    private String paymentMethod;
    private double cardAmount;
    private double cashBalance;

    public BillMaster() {
    }

    public BillMaster(String billId, LocalDate billDate, LocalTime billTime,
                      String customerName, String userName, int itemQuantity,
                      double totalPrice, double discountPrice, double exchange,
                      double netPrice, String paymentMethod, double cardAmount,
                      double cashBalance) {
        this.billId = billId;
        this.billDate = billDate;
        this.billTime = billTime;
        this.customerName = customerName;
        this.userName = userName;
        this.itemQuantity = itemQuantity;
        this.totalPrice = totalPrice;
        this.discountPrice = discountPrice;
        this.exchange = exchange;
        this.netPrice = netPrice;
        this.paymentMethod = paymentMethod;
        this.cardAmount = cardAmount;
        this.cashBalance = cashBalance;
    }

    // Getters and Setters
    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public LocalTime getBillTime() {
        return billTime;
    }

    public void setBillTime(LocalTime billTime) {
        this.billTime = billTime;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(double discountPrice) {
        this.discountPrice = discountPrice;
    }

    public double getExchange() {
        return exchange;
    }

    public void setExchange(double exchange) {
        this.exchange = exchange;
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

    public double getCardAmount() {
        return cardAmount;
    }

    public void setCardAmount(double cardAmount) {
        this.cardAmount = cardAmount;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(double cashBalance) {
        this.cashBalance = cashBalance;
    }
}