package lk.webpoint.dto;

import javafx.beans.property.*;

public class BillItemDTO {
    private final IntegerProperty itemNo = new SimpleIntegerProperty();
    private final StringProperty itemName = new SimpleStringProperty();
    private final StringProperty itemCode = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty unitPrice = new SimpleDoubleProperty();
    private final DoubleProperty discount = new SimpleDoubleProperty();
    private final DoubleProperty ourPrice = new SimpleDoubleProperty();
    private final DoubleProperty wholePrice = new SimpleDoubleProperty();
    private final DoubleProperty totalPrice = new SimpleDoubleProperty();
    private final StringProperty action = new SimpleStringProperty();

    public BillItemDTO() {
    }

    // Constructor without wholePrice
    public BillItemDTO(int itemNo, String itemName, String itemCode, int quantity,
                       double unitPrice, double discount,
                       double ourPrice, double totalPrice) {
        this.itemNo.set(itemNo);
        this.itemName.set(itemName);
        this.itemCode.set(itemCode);
        this.quantity.set(quantity);
        this.unitPrice.set(unitPrice);
        this.discount.set(discount);
        this.ourPrice.set(ourPrice);
        this.totalPrice.set(totalPrice);
    }

    // Full constructor with wholePrice
    public BillItemDTO(int itemNo, String itemName, String itemCode, int quantity,
                       double unitPrice, double discount,
                       double ourPrice, double wholePrice, double totalPrice) {
        this.itemNo.set(itemNo);
        this.itemName.set(itemName);
        this.itemCode.set(itemCode);
        this.quantity.set(quantity);
        this.unitPrice.set(unitPrice);
        this.discount.set(discount);
        this.ourPrice.set(ourPrice);
        this.wholePrice.set(wholePrice);
        this.totalPrice.set(totalPrice);
    }

    // Property getters
    public IntegerProperty itemNoProperty() {
        return itemNo;
    }

    public StringProperty itemNameProperty() {
        return itemName;
    }

    public StringProperty itemCodeProperty() {
        return itemCode;
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public DoubleProperty unitPriceProperty() {
        return unitPrice;
    }

    public DoubleProperty discountProperty() {
        return discount;
    }

    public DoubleProperty ourPriceProperty() {
        return ourPrice;
    }

    public DoubleProperty wholePriceProperty() {
        return wholePrice;
    }

    public DoubleProperty totalPriceProperty() {
        return totalPrice;
    }

    public StringProperty actionProperty() {
        return action;
    }

    // Regular getters
    public int getItemNo() {
        return itemNo.get();
    }

    public String getItemName() {
        return itemName.get();
    }

    public String getItemCode() {
        return itemCode.get();
    }

    public int getQuantity() {
        return quantity.get();
    }

    public double getUnitPrice() {
        return unitPrice.get();
    }

    public double getDiscount() {
        return discount.get();
    }

    public double getOurPrice() {
        return ourPrice.get();
    }

    public double getWholePrice() {
        return wholePrice.get();
    }

    public double getTotalPrice() {
        return totalPrice.get();
    }

    public String getAction() {
        return action.get();
    }

    // Setters
    public void setItemNo(int itemNo) {
        this.itemNo.set(itemNo);
    }

    public void setItemName(String itemName) {
        this.itemName.set(itemName);
    }

    public void setItemCode(String itemCode) {
        this.itemCode.set(itemCode);
    }

    public void setQuantity(int quantity) {
        this.quantity.set(quantity);
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice.set(unitPrice);
    }

    public void setDiscount(double discount) {
        this.discount.set(discount);
    }

    public void setOurPrice(double ourPrice) {
        this.ourPrice.set(ourPrice);
    }

    public void setWholePrice(double wholePrice) {
        this.wholePrice.set(wholePrice);
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice.set(totalPrice);
    }

    public void setAction(String action) {
        this.action.set(action);
    }

    // Helper method to calculate total price
    public void calculateTotalPrice() {
        double total = (unitPrice.get() * quantity.get()) - discount.get();
        if (total < 0) total = 0;
        this.totalPrice.set(total);
    }

    // Helper method to check if item is valid
    public boolean isValid() {
        return itemName.get() != null && !itemName.get().isEmpty() &&
                quantity.get() > 0 &&
                unitPrice.get() >= 0;
    }

    @Override
    public String toString() {
        return "BillItemDTO{" +
                "itemNo=" + itemNo.get() +
                ", itemName='" + itemName.get() + '\'' +
                ", itemCode='" + itemCode.get() + '\'' +
                ", quantity=" + quantity.get() +
                ", unitPrice=" + unitPrice.get() +
                ", discount=" + discount.get() +
                ", ourPrice=" + ourPrice.get() +
                ", wholePrice=" + wholePrice.get() +
                ", totalPrice=" + totalPrice.get() +
                '}';
    }
}