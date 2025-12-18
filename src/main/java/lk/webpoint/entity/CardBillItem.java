package lk.webpoint.entity;

public class CardBillItem {
    private int id;
    private int billId;
    private String itemCode;
    private String itemName;
    private int quantity;
    private double unitPrice;
    private double discount;
    private double ourPrice;
    private double totalPrice;

    // Constructors
    public CardBillItem() {}

    public CardBillItem(int billId, String itemCode, String itemName,
                        int quantity, double unitPrice, double discount,
                        double ourPrice, double totalPrice) {
        this.billId = billId;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discount = discount;
        this.ourPrice = ourPrice;
        this.totalPrice = totalPrice;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }
    public double getOurPrice() { return ourPrice; }
    public void setOurPrice(double ourPrice) { this.ourPrice = ourPrice; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}