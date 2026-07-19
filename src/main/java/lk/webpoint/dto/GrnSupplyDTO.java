package lk.webpoint.dto;

import java.time.LocalDate;

public class GrnSupplyDTO {
    private int grnsupplyId;
    private String supplierName;
    private String billRefNo;
    private LocalDate grnDate;
    private String paymentMethod;
    private double cashAmount;
    private double cardAmount;
    private int totalItems;
    private double totalCost;

    // Constructors
    public GrnSupplyDTO() {
    }

    public GrnSupplyDTO(String supplierName, String billRefNo, LocalDate grnDate,
                        String paymentMethod, double cashAmount, double cardAmount,
                        int totalItems, double totalCost) {
        this.supplierName = supplierName;
        this.billRefNo = billRefNo;
        this.grnDate = grnDate;
        this.paymentMethod = paymentMethod;
        this.cashAmount = cashAmount;
        this.cardAmount = cardAmount;
        this.totalItems = totalItems;
        this.totalCost = totalCost;
    }

    public GrnSupplyDTO(int grnsupplyId, String supplierName, String billRefNo, LocalDate grnDate,
                        String paymentMethod, double cashAmount, double cardAmount,
                        int totalItems, double totalCost) {
        this.grnsupplyId = grnsupplyId;
        this.supplierName = supplierName;
        this.billRefNo = billRefNo;
        this.grnDate = grnDate;
        this.paymentMethod = paymentMethod;
        this.cashAmount = cashAmount;
        this.cardAmount = cardAmount;
        this.totalItems = totalItems;
        this.totalCost = totalCost;
    }

    // Getters and Setters
    public int getGrnsupplyId() {
        return grnsupplyId;
    }

    public void setGrnsupplyId(int grnsupplyId) {
        this.grnsupplyId = grnsupplyId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getBillRefNo() {
        return billRefNo;
    }

    public void setBillRefNo(String billRefNo) {
        this.billRefNo = billRefNo;
    }

    public LocalDate getGrnDate() {
        return grnDate;
    }

    public void setGrnDate(LocalDate grnDate) {
        this.grnDate = grnDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getCashAmount() {
        return cashAmount;
    }

    public void setCashAmount(double cashAmount) {
        this.cashAmount = cashAmount;
    }

    public double getCardAmount() {
        return cardAmount;
    }

    public void setCardAmount(double cardAmount) {
        this.cardAmount = cardAmount;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return "GrnSupplyDTO{" +
                "supplierName='" + supplierName + '\'' +
                ", billRefNo='" + billRefNo + '\'' +
                ", grnDate=" + grnDate +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", cashAmount=" + cashAmount +
                ", cardAmount=" + cardAmount +
                ", totalItems=" + totalItems +
                ", totalCost=" + totalCost +
                '}';
    }
}