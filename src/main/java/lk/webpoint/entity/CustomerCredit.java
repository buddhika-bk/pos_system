package lk.webpoint.entity;

import java.time.LocalDate;

public class CustomerCredit {
    private int id;
    private String name;
    private String nic;
    private String contact;
    private LocalDate lastBillDate;
    private double creditValue;
    private double payBillAmount;
    private double creditBalance;
    private String status;

    public CustomerCredit() {
    }

    public CustomerCredit(int id, String name, String nic, String contact,
                          LocalDate lastBillDate, double creditValue,
                          double payBillAmount, double creditBalance, String status) {
        this.id = id;
        this.name = name;
        this.nic = nic;
        this.contact = contact;
        this.lastBillDate = lastBillDate;
        this.creditValue = creditValue;
        this.payBillAmount = payBillAmount;
        this.creditBalance = creditBalance;
        this.status = status;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public LocalDate getLastBillDate() {
        return lastBillDate;
    }

    public void setLastBillDate(LocalDate lastBillDate) {
        this.lastBillDate = lastBillDate;
    }

    public double getCreditValue() {
        return creditValue;
    }

    public void setCreditValue(double creditValue) {
        this.creditValue = creditValue;
    }

    public double getPayBillAmount() {
        return payBillAmount;
    }

    public void setPayBillAmount(double payBillAmount) {
        this.payBillAmount = payBillAmount;
    }

    public double getCreditBalance() {
        return creditBalance;
    }

    public void setCreditBalance(double creditBalance) {
        this.creditBalance = creditBalance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "CustomerCredit{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", nic='" + nic + '\'' +
                ", contact='" + contact + '\'' +
                ", lastBillDate=" + lastBillDate +
                ", creditValue=" + creditValue +
                ", payBillAmount=" + payBillAmount +
                ", creditBalance=" + creditBalance +
                ", status='" + status + '\'' +
                '}';
    }
}