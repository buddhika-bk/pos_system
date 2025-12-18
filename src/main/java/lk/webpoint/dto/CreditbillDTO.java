package lk.webpoint.dto;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lk.webpoint.entity.Creditbill;

import java.time.LocalDate;
import java.util.List;

public class CreditbillDTO {
    private final IntegerProperty creditbillId = new SimpleIntegerProperty();
    private final StringProperty creditcustomerName = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> creditbillDate = new SimpleObjectProperty<>();
    private final IntegerProperty credititemQuantity = new SimpleIntegerProperty();
    private final DoubleProperty credittotalPrice = new SimpleDoubleProperty();
    private final DoubleProperty creditnetPrice = new SimpleDoubleProperty();
    private final StringProperty creditpaymentMethod = new SimpleStringProperty();
    private final DoubleProperty creditbalance = new SimpleDoubleProperty();
    private List<BillItemDTO> items;

    public CreditbillDTO() {
    }

    public CreditbillDTO(Creditbill creditbill) {
        setCreditbillId(creditbill.getCreditbillId());
        setCreditcustomerName(creditbill.getCreditcustomerName());
        setCreditbillDate(creditbill.getCreditbillDate());
        setCredititemQuantity(creditbill.getCredititemQuantity());
        setCredittotalPrice(creditbill.getCredittotalPrice());
        setCreditnetPrice(creditbill.getCreditnetPrice());
        setCreditpaymentMethod(creditbill.getCreditpaymentMethod());
        calculateBalance();
    }

    private void calculateBalance() {
        creditbalance.set(getCredittotalPrice() - getCreditnetPrice());
    }

    // Property getters
    public IntegerProperty creditbillIdProperty() {
        return creditbillId;
    }

    public StringProperty creditcustomerNameProperty() {
        return creditcustomerName;
    }

    public ObjectProperty<LocalDate> creditbillDateProperty() {
        return creditbillDate;
    }

    public IntegerProperty credititemQuantityProperty() {
        return credititemQuantity;
    }

    public DoubleProperty credittotalPriceProperty() {
        return credittotalPrice;
    }

    public DoubleProperty creditnetPriceProperty() {
        return creditnetPrice;
    }

    public StringProperty creditpaymentMethodProperty() {
        return creditpaymentMethod;
    }

    public DoubleProperty creditbalanceProperty() {
        return creditbalance;
    }

    // Regular getters and setters
    public int getCreditbillId() {
        return creditbillId.get();
    }

    public void setCreditbillId(int creditbillId) {
        this.creditbillId.set(creditbillId);
    }

    public String getCreditcustomerName() {
        return creditcustomerName.get();
    }

    public void setCreditcustomerName(String creditcustomerName) {
        this.creditcustomerName.set(creditcustomerName);
    }

    public LocalDate getCreditbillDate() {
        return creditbillDate.get();
    }

    public void setCreditbillDate(LocalDate creditbillDate) {
        this.creditbillDate.set(creditbillDate);
    }

    public int getCredititemQuantity() {
        return credititemQuantity.get();
    }

    public void setCredititemQuantity(int credititemQuantity) {
        this.credititemQuantity.set(credititemQuantity);
    }

    public double getCredittotalPrice() {
        return credittotalPrice.get();
    }

    public void setCredittotalPrice(double credittotalPrice) {
        this.credittotalPrice.set(credittotalPrice);
        calculateBalance();
    }

    public double getCreditnetPrice() {
        return creditnetPrice.get();
    }

    public void setCreditnetPrice(double creditnetPrice) {
        this.creditnetPrice.set(creditnetPrice);
        calculateBalance();
    }

    public String getCreditpaymentMethod() {
        return creditpaymentMethod.get();
    }

    public void setCreditpaymentMethod(String creditpaymentMethod) {
        this.creditpaymentMethod.set(creditpaymentMethod);
    }

    public double getCreditbalance() {
        return creditbalance.get();
    }

    public void setCreditbalance(double creditbalance) {
        this.creditbalance.set(creditbalance);
    }

    public List<BillItemDTO> getItems() {
        return items;
    }

    public void setItems(List<BillItemDTO> items) {
        this.items = items;
    }
}