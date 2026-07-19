package lk.webpoint.dto;

import javafx.beans.property.*;
import java.time.LocalDate;

public class CustomerCreditDTO {
    private final IntegerProperty cusid = new SimpleIntegerProperty();
    private final StringProperty cusname = new SimpleStringProperty();
    private final StringProperty cusnic = new SimpleStringProperty();
    private final StringProperty cuscontact = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> lastbilldate = new SimpleObjectProperty<>();
    private final DoubleProperty creditvalue = new SimpleDoubleProperty();
    private final DoubleProperty paybillamount = new SimpleDoubleProperty();
    private final DoubleProperty creditbalance = new SimpleDoubleProperty();
    private final StringProperty status = new SimpleStringProperty();

    public CustomerCreditDTO() {
    }

    // Property getters
    public IntegerProperty cusidProperty() {
        return cusid;
    }

    public StringProperty cusnameProperty() {
        return cusname;
    }

    public StringProperty cusnicProperty() {
        return cusnic;
    }

    public StringProperty cuscontactProperty() {
        return cuscontact;
    }

    public ObjectProperty<LocalDate> lastbilldateProperty() {
        return lastbilldate;
    }

    public DoubleProperty creditvalueProperty() {
        return creditvalue;
    }

    public DoubleProperty paybillamountProperty() {
        return paybillamount;
    }

    public DoubleProperty creditbalanceProperty() {
        return creditbalance;
    }

    public StringProperty statusProperty() {
        return status;
    }

    // Regular getters and setters
    public int getCusid() {
        return cusid.get();
    }

    public void setCusid(int cusid) {
        this.cusid.set(cusid);
    }

    public String getCusname() {
        return cusname.get();
    }

    public void setCusname(String cusname) {
        this.cusname.set(cusname);
    }

    public String getCusnic() {
        return cusnic.get();
    }

    public void setCusnic(String cusnic) {
        this.cusnic.set(cusnic);
    }

    public String getCuscontact() {
        return cuscontact.get();
    }

    public void setCuscontact(String cuscontact) {
        this.cuscontact.set(cuscontact);
    }

    public LocalDate getLastbilldate() {
        return lastbilldate.get();
    }

    public void setLastbilldate(LocalDate lastbilldate) {
        this.lastbilldate.set(lastbilldate);
    }

    public double getCreditvalue() {
        return creditvalue.get();
    }

    public void setCreditvalue(double creditvalue) {
        this.creditvalue.set(creditvalue);
    }

    public double getPaybillamount() {
        return paybillamount.get();
    }

    public void setPaybillamount(double paybillamount) {
        this.paybillamount.set(paybillamount);
    }

    public double getCreditbalance() {
        return creditbalance.get();
    }

    public void setCreditbalance(double creditbalance) {
        this.creditbalance.set(creditbalance);
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }
}