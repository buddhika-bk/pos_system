package lk.webpoint.entity;

public class CashBillItem {
    private int cashBillItemId;
    private int cashBillId;
    private String itemName;
    private double ourPrice;
    private int quantity;

    // Constructors, getters, and setters
    public CashBillItem() {
    }

    public CashBillItem(int cashBillId, String itemName, double ourPrice, int quantity) {
        this.cashBillId = cashBillId;
        this.itemName = itemName;
        this.ourPrice = ourPrice;
        this.quantity = quantity;
    }

    // Getters and setters for all fields
    public int getCashBillItemId() {
        return cashBillItemId;
    }

    public void setCashBillItemId(int cashBillItemId) {
        this.cashBillItemId = cashBillItemId;
    }

    public int getCashBillId() {
        return cashBillId;
    }

    public void setCashBillId(int cashBillId) {
        this.cashBillId = cashBillId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getOurPrice() {
        return ourPrice;
    }

    public void setOurPrice(double ourPrice) {
        this.ourPrice = ourPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}