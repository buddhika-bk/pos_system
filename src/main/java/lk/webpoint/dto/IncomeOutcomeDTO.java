package lk.webpoint.dto;

import java.time.LocalDate;

public class IncomeOutcomeDTO {
    private double amount;
    private LocalDate date;
    private String paymentMethod;
    private String billId;
    private String itemName;
    private String period;
    private String category;

    public IncomeOutcomeDTO() {}

    public IncomeOutcomeDTO(double amount, LocalDate date, String paymentMethod, String billId) {
        this.amount = amount;
        this.date = date;
        this.paymentMethod = paymentMethod;
        this.billId = billId;
    }

    // Getters and Setters
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}