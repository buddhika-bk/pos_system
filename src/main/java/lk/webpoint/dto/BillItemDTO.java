package lk.webpoint.dto;

import javafx.beans.property.*;

public class BillItemDTO {
    private final IntegerProperty itemNo = new SimpleIntegerProperty();
    private final StringProperty itemName = new SimpleStringProperty();
    private final StringProperty itemCode = new SimpleStringProperty(); // Added item code
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty unitPrice = new SimpleDoubleProperty();
    private final DoubleProperty discount = new SimpleDoubleProperty();
    private final DoubleProperty ourPrice = new SimpleDoubleProperty();
    private final DoubleProperty totalPrice = new SimpleDoubleProperty();

    public BillItemDTO() {
    }

    public BillItemDTO(int itemNo, String itemName, String itemCode, int quantity,
                       double unitPrice, double discount,
                       double ourPrice, double totalPrice) {
        this.itemNo.set(itemNo);
        this.itemName.set(itemName);
        this.itemCode.set(itemCode); // Set item code
        this.quantity.set(quantity);
        this.unitPrice.set(unitPrice);
        this.discount.set(discount);
        this.ourPrice.set(ourPrice);
        this.totalPrice.set(totalPrice);
    }

    // Property getters
    public StringProperty itemCodeProperty() { return itemCode; }
    public IntegerProperty itemNoProperty() { return itemNo; }
    public StringProperty itemNameProperty() { return itemName; }
    public IntegerProperty quantityProperty() { return quantity; }
    public DoubleProperty unitPriceProperty() { return unitPrice; }
    public DoubleProperty discountProperty() { return discount; }
    public DoubleProperty ourPriceProperty() { return ourPrice; }
    public DoubleProperty totalPriceProperty() { return totalPrice; }

    // Regular getters
    public String getItemCode() { return itemCode.get(); }
    public int getItemNo() { return itemNo.get(); }
    public String getItemName() { return itemName.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getUnitPrice() { return unitPrice.get(); }
    public double getDiscount() { return discount.get(); }
    public double getOurPrice() { return ourPrice.get(); }
    public double getTotalPrice() { return totalPrice.get(); }

    // Setters
    public void setItemCode(String itemCode) { this.itemCode.set(itemCode); }
    public void setItemNo(int itemNo) { this.itemNo.set(itemNo); }
    public void setItemName(String itemName) { this.itemName.set(itemName); }
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
    public void setUnitPrice(double unitPrice) { this.unitPrice.set(unitPrice); }
    public void setDiscount(double discount) { this.discount.set(discount); }
    public void setOurPrice(double ourPrice) { this.ourPrice.set(ourPrice); }
    public void setTotalPrice(double totalPrice) { this.totalPrice.set(totalPrice); }
}