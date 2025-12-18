package lk.webpoint.dto;

import java.time.LocalDate;

public class StockDTO {
    private int stockId;
    private LocalDate stockDate;
    private String itemCode;
    private String itemName;
    private double labelPrice;
    private int stockAmount;
    private boolean addStock;
    private boolean outStock;
    private String purpose;

    public StockDTO() {
    }

    public StockDTO(int stockId, LocalDate stockDate, String itemCode, String itemName,
                    double labelPrice, int stockAmount, boolean addStock,
                    boolean outStock, String purpose) {
        this.stockId = stockId;
        this.stockDate = stockDate;
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.labelPrice = labelPrice;
        this.stockAmount = stockAmount;
        this.addStock = addStock;
        this.outStock = outStock;
        this.purpose = purpose;
    }

    // Getters and Setters
    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public LocalDate getStockDate() { return stockDate; }
    public void setStockDate(LocalDate stockDate) { this.stockDate = stockDate; }

    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public double getLabelPrice() { return labelPrice; }
    public void setLabelPrice(double labelPrice) { this.labelPrice = labelPrice; }

    public int getStockAmount() { return stockAmount; }
    public void setStockAmount(int stockAmount) { this.stockAmount = stockAmount; }

    public boolean isAddStock() { return addStock; }
    public void setAddStock(boolean addStock) { this.addStock = addStock; }

    public boolean isOutStock() { return outStock; }
    public void setOutStock(boolean outStock) { this.outStock = outStock; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}