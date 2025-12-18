// File name: BillMasterDTO.java
package lk.webpoint.dto;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class BillMasterDTO {
    private final StringProperty billId = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> billDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalTime> billTime = new SimpleObjectProperty<>();
    private final StringProperty customerName = new SimpleStringProperty();
    private final StringProperty userName = new SimpleStringProperty();
    private final IntegerProperty itemQuantity = new SimpleIntegerProperty();
    private final DoubleProperty totalPrice = new SimpleDoubleProperty();
    private final DoubleProperty discountPrice = new SimpleDoubleProperty();
    private final DoubleProperty exchange = new SimpleDoubleProperty();
    private final DoubleProperty netPrice = new SimpleDoubleProperty();
    private final StringProperty paymentMethod = new SimpleStringProperty();
    private final DoubleProperty cardAmount = new SimpleDoubleProperty();
    private final DoubleProperty cashBalance = new SimpleDoubleProperty();

    public BillMasterDTO() {
    }

    public BillMasterDTO(String billId, LocalDate billDate, LocalTime billTime,
                         String customerName, String userName, int itemQuantity,
                         double totalPrice, double discountPrice, double exchange,
                         double netPrice, String paymentMethod, double cardAmount,
                         double cashBalance) {
        this.billId.set(billId);
        this.billDate.set(billDate);
        this.billTime.set(billTime);
        this.customerName.set(customerName);
        this.userName.set(userName);
        this.itemQuantity.set(itemQuantity);
        this.totalPrice.set(totalPrice);
        this.discountPrice.set(discountPrice);
        this.exchange.set(exchange);
        this.netPrice.set(netPrice);
        this.paymentMethod.set(paymentMethod);
        this.cardAmount.set(cardAmount);
        this.cashBalance.set(cashBalance);
    }

    // Property getters
    public StringProperty billIdProperty() { return billId; }
    public ObjectProperty<LocalDate> billDateProperty() { return billDate; }
    public ObjectProperty<LocalTime> billTimeProperty() { return billTime; }
    public StringProperty customerNameProperty() { return customerName; }
    public StringProperty userNameProperty() { return userName; }
    public IntegerProperty itemQuantityProperty() { return itemQuantity; }
    public DoubleProperty totalPriceProperty() { return totalPrice; }
    public DoubleProperty discountPriceProperty() { return discountPrice; }
    public DoubleProperty exchangeProperty() { return exchange; }
    public DoubleProperty netPriceProperty() { return netPrice; }
    public StringProperty paymentMethodProperty() { return paymentMethod; }
    public DoubleProperty cardAmountProperty() { return cardAmount; }
    public DoubleProperty cashBalanceProperty() { return cashBalance; }

    // Regular getters
    public String getBillId() { return billId.get(); }
    public LocalDate getBillDate() { return billDate.get(); }
    public LocalTime getBillTime() { return billTime.get(); }
    public String getCustomerName() { return customerName.get(); }
    public String getUserName() { return userName.get(); }
    public int getItemQuantity() { return itemQuantity.get(); }
    public double getTotalPrice() { return totalPrice.get(); }
    public double getDiscountPrice() { return discountPrice.get(); }
    public double getExchange() { return exchange.get(); }
    public double getNetPrice() { return netPrice.get(); }
    public String getPaymentMethod() { return paymentMethod.get(); }
    public double getCardAmount() { return cardAmount.get(); }
    public double getCashBalance() { return cashBalance.get(); }

    // Setters
    public void setBillId(String billId) { this.billId.set(billId); }
    public void setBillDate(LocalDate billDate) { this.billDate.set(billDate); }
    public void setBillTime(LocalTime billTime) { this.billTime.set(billTime); }
    public void setCustomerName(String customerName) { this.customerName.set(customerName); }
    public void setUserName(String userName) { this.userName.set(userName); }
    public void setItemQuantity(int itemQuantity) { this.itemQuantity.set(itemQuantity); }
    public void setTotalPrice(double totalPrice) { this.totalPrice.set(totalPrice); }
    public void setDiscountPrice(double discountPrice) { this.discountPrice.set(discountPrice); }
    public void setExchange(double exchange) { this.exchange.set(exchange); }
    public void setNetPrice(double netPrice) { this.netPrice.set(netPrice); }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod.set(paymentMethod); }
    public void setCardAmount(double cardAmount) { this.cardAmount.set(cardAmount); }
    public void setCashBalance(double cashBalance) { this.cashBalance.set(cashBalance); }
}