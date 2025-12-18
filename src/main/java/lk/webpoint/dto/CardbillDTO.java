package lk.webpoint.dto;

import java.time.LocalDate;
import java.util.List;

public class CardbillDTO {
    private int billId;
    private LocalDate billDate;
    private int itemQuantity;
    private double totalPrice;
    private double netPrice;
    private String paymentMethod;
    private List<BillItemDTO> billItems;

    // Constructors
    public CardbillDTO() {
    }

    public CardbillDTO(LocalDate billDate, int itemQuantity,
                       double totalPrice, double netPrice,
                       String paymentMethod, List<BillItemDTO> billItems) {
        this.billDate = billDate;
        this.itemQuantity = itemQuantity;
        this.totalPrice = totalPrice;
        this.netPrice = netPrice;
        this.paymentMethod = paymentMethod;
        this.billItems = billItems;
    }

    // Getters and Setters
    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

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

    public List<BillItemDTO> getBillItems() {
        return billItems;
    }

    public void setBillItems(List<BillItemDTO> billItems) {
        this.billItems = billItems;
    }
}