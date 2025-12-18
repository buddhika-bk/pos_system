package lk.webpoint.dto;

import java.time.LocalDate;

public class GrnDTO {
    private int id;
    private String itemCode;
    private String itemName;
    private String supplier;
    private String billRefNo;
    private int quantity;
    private double netPrice;
    private double buyingCost;
    private double buyDiscount;
    private double totalCost;
    private double labelPrice;
    private double discountPrice;
    private double wholePrice;
    private String batchNo;
    private LocalDate grnDate;
    private String barcode;
    private LocalDate expireDate; // Added expire date field

    public GrnDTO() {
    }

    public GrnDTO(int id, String itemCode, String itemName, String supplier, String billRefNo,
                  int quantity, double netPrice, double buyingCost, double buyDiscount,
                  double totalCost, double labelPrice, double discountPrice, double wholePrice,
                  String batchNo, LocalDate grnDate, String barcode, LocalDate expireDate) { // Added expireDate parameter
        this.id = id;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.supplier = supplier;
        this.billRefNo = billRefNo;
        this.quantity = quantity;
        this.netPrice = netPrice;
        this.buyingCost = buyingCost;
        this.buyDiscount = buyDiscount;
        this.totalCost = totalCost;
        this.labelPrice = labelPrice;
        this.discountPrice = discountPrice;
        this.wholePrice = wholePrice;
        this.batchNo = batchNo;
        this.grnDate = grnDate;
        this.barcode = barcode;
        this.expireDate = expireDate; // Initialize expireDate
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getBillRefNo() {
        return billRefNo;
    }

    public void setBillRefNo(String billRefNo) {
        this.billRefNo = billRefNo;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getNetPrice() {
        return netPrice;
    }

    public void setNetPrice(double netPrice) {
        this.netPrice = netPrice;
    }

    public double getBuyingCost() {
        return buyingCost;
    }

    public void setBuyingCost(double buyingCost) {
        this.buyingCost = buyingCost;
    }

    public double getBuyDiscount() {
        return buyDiscount;
    }

    public void setBuyDiscount(double buyDiscount) {
        this.buyDiscount = buyDiscount;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public double getLabelPrice() {
        return labelPrice;
    }

    public void setLabelPrice(double labelPrice) {
        this.labelPrice = labelPrice;
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(double discountPrice) {
        this.discountPrice = discountPrice;
    }

    public double getWholePrice() {
        return wholePrice;
    }

    public void setWholePrice(double wholePrice) {
        this.wholePrice = wholePrice;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public LocalDate getGrnDate() {
        return grnDate;
    }

    public void setGrnDate(LocalDate grnDate) {
        this.grnDate = grnDate;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public LocalDate getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(LocalDate expireDate) {
        this.expireDate = expireDate;
    }

    @Override
    public String toString() {
        return "GrnDTO{" +
                "id=" + id +
                ", itemCode='" + itemCode + '\'' +
                ", itemName='" + itemName + '\'' +
                ", supplier='" + supplier + '\'' +
                ", billRefNo='" + billRefNo + '\'' +
                ", quantity=" + quantity +
                ", netPrice=" + netPrice +
                ", buyingCost=" + buyingCost +
                ", buyDiscount=" + buyDiscount +
                ", totalCost=" + totalCost +
                ", labelPrice=" + labelPrice +
                ", discountPrice=" + discountPrice +
                ", wholePrice=" + wholePrice +
                ", batchNo='" + batchNo + '\'' +
                ", grnDate=" + grnDate +
                ", barcode='" + barcode + '\'' +
                ", expireDate=" + expireDate +
                '}';
    }
}