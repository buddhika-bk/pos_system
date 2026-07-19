package lk.webpoint.entity;

import java.time.LocalDate;

public class SupplierCredit {
    private int supplierId;
    private String companyName;
    private String contact;
    private LocalDate lastBillDate;
    private double amount;
    private double payAmount;
    private double creditBalance;
    private String status;
    private String paymentMethod;

    // Constructors
    public SupplierCredit() {}

    public SupplierCredit(int supplierId, String companyName, String contact,
                          LocalDate lastBillDate, double amount, double payAmount,
                          double creditBalance, String status, String paymentMethod) {
        this.supplierId = supplierId;
        this.companyName = companyName;
        this.contact = contact;
        this.lastBillDate = lastBillDate;
        this.amount = amount;
        this.payAmount = payAmount;
        this.creditBalance = creditBalance;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public LocalDate getLastBillDate() {
        return lastBillDate;
    }

    public void setLastBillDate(LocalDate lastBillDate) {
        this.lastBillDate = lastBillDate;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(double payAmount) {
        this.payAmount = payAmount;
    }

    public double getCreditBalance() {
        return creditBalance;
    }

    public void setCreditBalance(double creditBalance) {
        this.creditBalance = creditBalance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}