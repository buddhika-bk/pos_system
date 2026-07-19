package lk.webpoint.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashFlow {
    private Integer flowid;
    private String billid;
    private LocalDateTime dateTime;
    private String cashflowStatus;
    private BigDecimal totalprice;
    private BigDecimal cashBalance;
    private LocalDateTime createdAt;

    // Constructors
    public CashFlow() {}

    public CashFlow(String billid, LocalDateTime dateTime, String cashflowStatus,
                    BigDecimal totalprice, BigDecimal cashBalance) {
        this.billid = billid;
        this.dateTime = dateTime;
        this.cashflowStatus = cashflowStatus;
        this.totalprice = totalprice;
        this.cashBalance = cashBalance;
    }

    // Getters and Setters
    public Integer getFlowid() {
        return flowid;
    }

    public void setFlowid(Integer flowid) {
        this.flowid = flowid;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "CashFlow{" +
                "flowid=" + flowid +
                ", billid='" + billid + '\'' +
                ", dateTime=" + dateTime +
                ", cashflowStatus='" + cashflowStatus + '\'' +
                ", totalprice=" + totalprice +
                ", cashBalance=" + cashBalance +
                '}';
    }
}