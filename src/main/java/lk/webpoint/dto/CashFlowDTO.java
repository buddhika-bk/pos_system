package lk.webpoint.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashFlowDTO {
    private String billid;
    private LocalDateTime dateTime;
    private String cashflowStatus;
    private BigDecimal totalprice;
    private BigDecimal cashBalance;

    // Constructors
    public CashFlowDTO() {}

    public CashFlowDTO(String billid, LocalDateTime dateTime, String cashflowStatus,
                       BigDecimal totalprice, BigDecimal cashBalance) {
        this.billid = billid;
        this.dateTime = dateTime;
        this.cashflowStatus = cashflowStatus;
        this.totalprice = totalprice;
        this.cashBalance = cashBalance;
    }

    // Getters and Setters
    public String getBillid() {
        return billid;
    }

    public void setBillid(String billid) {
        this.billid = billid;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getCashflowStatus() {
        return cashflowStatus;
    }

    public void setCashflowStatus(String cashflowStatus) {
        this.cashflowStatus = cashflowStatus;
    }

    public BigDecimal getTotalprice() {
        return totalprice;
    }

    public void setTotalprice(BigDecimal totalprice) {
        this.totalprice = totalprice;
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance;
    }

    @Override
    public String toString() {
        return "CashFlowDTO{" +
                "billid='" + billid + '\'' +
                ", dateTime=" + dateTime +
                ", cashflowStatus='" + cashflowStatus + '\'' +
                ", totalprice=" + totalprice +
                ", cashBalance=" + cashBalance +
                '}';
    }
}