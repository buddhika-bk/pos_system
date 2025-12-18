package lk.webpoint.entity;

public class Item {
    private int id;
    private String itemCode;
    private String name;
    private String barcode;
    private double labelPrice;
    private double customerDiscount;
    private double wholeDiscount;
    private double wholePrice;
    private double netPrice;
    private int categoryId;
    private String unit;
    private String batchno;

//    public Item(int id, String itemCode, String name, String barcode, double labelPrice, double customerDiscount,
//                double wholeDiscount, double wholePrice, double netPrice, int categoryId, String unit, String batchno) {
//        this.setId(id);
//        this.setItemCode(itemCode);
//        this.setName(name);
//        this.setBarcode(barcode);
//        this.setLabelPrice(labelPrice);
//        this.setCustomerDiscount(customerDiscount);
//        this.setWholeDiscount(wholeDiscount);
//        this.setWholePrice(wholePrice);
//        this.setNetPrice(netPrice);
//        this.setCategoryId(categoryId);
//        this.setUnit(unit);
//        this.setBatchno(batchno);
//    }

    // Add this constructor to match how you're creating it in the service
    public Item(int id, String itemCode, String name, String barcode, double labelPrice, double customerDiscount,
                double wholeDiscount, double wholePrice, double netPrice, int categoryId, String unit, String batchno) {
        this.id = id;
        this.itemCode = itemCode != null ? itemCode : "";
        this.name = name != null ? name : "";
        this.barcode = barcode != null ? barcode : "";
        this.labelPrice = labelPrice;
        this.customerDiscount = customerDiscount;
        this.wholeDiscount = wholeDiscount;
        this.wholePrice = wholePrice;
        this.netPrice = netPrice;
        this.categoryId = categoryId;
        this.unit = unit != null ? unit : "";
        this.batchno = batchno != null ? batchno : "";
    }

    public Item() {
    }

    // Remove or fix this problematic constructor
    public Item(String itemCode, String name, String address, String nic, String contact,
                String customerDiscount, String wholeDiscount, String wholePrice,
                String netPrice, String categoryName) {
        // This constructor doesn't make sense for an Item
        // Consider removing it or fixing the parameters
    }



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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public double getLabelPrice() {
        return labelPrice;
    }

    public void setLabelPrice(double labelPrice) {
        this.labelPrice = labelPrice;
    }

    public double getCustomerDiscount() {
        return customerDiscount;
    }

    public void setCustomerDiscount(double customerDiscount) {
        this.customerDiscount = customerDiscount;
    }

    public double getWholeDiscount() {
        return wholeDiscount;
    }

    public void setWholeDiscount(double wholeDiscount) {
        this.wholeDiscount = wholeDiscount;
    }

    public double getWholePrice() {
        return wholePrice;
    }

    public void setWholePrice(double wholePrice) {
        this.wholePrice = wholePrice;
    }

    public double getNetPrice() {
        return netPrice;
    }

    public void setNetPrice(double netPrice) {
        this.netPrice = netPrice;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }



    public void setBatchno(String batchno) {
        this.batchno = batchno;
    }

    public String getBatchno() {
        return batchno;
    }
}
