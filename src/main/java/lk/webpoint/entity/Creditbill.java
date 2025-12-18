package lk.webpoint.entity;

import java.time.LocalDate;
import java.util.List;

public class Creditbill {
    private int creditbillId;
    private String creditcustomerName;
    private LocalDate creditbillDate;
    private int credititemQuantity;
    private double credittotalPrice;
    private double creditnetPrice;
    private String creditpaymentMethod;
    private List<CreditBillItem> items;

    // Constructors
    public Creditbill() {
    }

    public Creditbill(String creditcustomerName, LocalDate creditbillDate,
                      int credititemQuantity, double credittotalPrice,
                      double creditnetPrice, String creditpaymentMethod) {
        this.creditcustomerName = creditcustomerName;
        this.creditbillDate = creditbillDate;
        this.credititemQuantity = credititemQuantity;
        this.credittotalPrice = credittotalPrice;
        this.creditnetPrice = creditnetPrice;
        this.creditpaymentMethod = creditpaymentMethod;
    }

    public List<CreditBillItem> getItems() {
        return items;
    }

    public void setItems(List<CreditBillItem> items) {
        this.items = items;
    }

    // Getters and setters
    public int getCreditbillId() {
        return creditbillId;
    }

    public void setCreditbillId(int creditbillId) {
        this.creditbillId = creditbillId;
    }

    public String getCreditcustomerName() {
        return creditcustomerName;
    }

    public void setCreditcustomerName(String creditcustomerName) {
        this.creditcustomerName = creditcustomerName;
    }

    public LocalDate getCreditbillDate() {
        return creditbillDate;
    }

    public void setCreditbillDate(LocalDate creditbillDate) {
        this.creditbillDate = creditbillDate;
    }

    public int getCredititemQuantity() {
        return credititemQuantity;
    }

    public void setCredititemQuantity(int credititemQuantity) {
        this.credititemQuantity = credititemQuantity;
    }

    public double getCredittotalPrice() {
        return credittotalPrice;
    }

    public void setCredittotalPrice(double credittotalPrice) {
        this.credittotalPrice = credittotalPrice;
    }

    public double getCreditnetPrice() {
        return creditnetPrice;
    }

    public void setCreditnetPrice(double creditnetPrice) {
        this.creditnetPrice = creditnetPrice;
    }

    public String getCreditpaymentMethod() {
        return creditpaymentMethod;
    }

    public void setCreditpaymentMethod(String creditpaymentMethod) {
        this.creditpaymentMethod = creditpaymentMethod;
    }
}
