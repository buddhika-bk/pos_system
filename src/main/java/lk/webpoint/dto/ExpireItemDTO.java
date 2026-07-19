package lk.webpoint.dto;

import java.time.LocalDate;

public class ExpireItemDTO {
    private String itemCode;
    private String itemName;
    private int quantity;
    private double buyingCost;
    private String supplier;
    private double totalCost;
    private LocalDate expireDate;
    private String status;

    public ExpireItemDTO() {
    }

    public ExpireItemDTO(String itemCode, String itemName, int quantity, double buyingCost,
                         String supplier, double totalCost, LocalDate expireDate, String status) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.quantity = quantity;
        this.buyingCost = buyingCost;
        this.supplier = supplier;
        this.totalCost = totalCost;
        this.expireDate = expireDate;
        this.status = status;
    }

    // Getters and Setters
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getBuyingCost() {
        return buyingCost;
    }

    public void setBuyingCost(double buyingCost) {
        this.buyingCost = buyingCost;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public LocalDate getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(LocalDate expireDate) {
        this.expireDate = expireDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ExpireItemDTO{" +
                "itemCode='" + itemCode + '\'' +
                ", itemName='" + itemName + '\'' +
                ", quantity=" + quantity +
                ", buyingCost=" + buyingCost +
                ", supplier='" + supplier + '\'' +
                ", totalCost=" + totalCost +
                ", expireDate=" + expireDate +
                ", status='" + status + '\'' +
                '}';
    }
}