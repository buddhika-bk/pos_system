package lk.webpoint.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ItemDTO {
    private int id = 0;
    private String itemCode = "";
    private String name = "";
    private String barcode = "";
    private double labelPrice = 0.0;
    private double customerDiscount = 0.0;
    private double wholeDiscount = 0.0;
    private double wholePrice = 0.0;
    private double netPrice = 0.0;
    private String categoryName = "";
    private String unit = "";
    private String batchno = "";

    // Constructor with all fields
    public ItemDTO(int id, String itemCode, String name, String barcode,
                   double labelPrice, double customerDiscount, double wholeDiscount,
                   double wholePrice, double netPrice, String categoryName,
                   String unit, String batchno) {
        this.id = id;
        this.itemCode = itemCode != null ? itemCode : "";
        this.name = name != null ? name : "";
        this.barcode = barcode != null ? barcode : "";
        this.labelPrice = labelPrice;
        this.customerDiscount = customerDiscount;
        this.wholeDiscount = wholeDiscount;
        this.wholePrice = wholePrice;
        this.netPrice = netPrice;
        this.categoryName = categoryName != null ? categoryName : "";
        this.unit = unit != null ? unit : "";
        this.batchno = batchno != null ? batchno : "";
    }
}