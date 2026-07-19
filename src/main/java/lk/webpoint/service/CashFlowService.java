package lk.webpoint.service;

import lk.webpoint.entity.CashFlow;
import lk.webpoint.repo.CashFlowRepo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashFlowService {
    private final CashFlowRepo cashFlowRepo = new CashFlowRepo();

    public String saveCashInFlow(BigDecimal cashAmount) {
        try {
            // Get latest cash balance
            BigDecimal oldBalance = cashFlowRepo.getLatestCashBalance();

            // Generate bill ID
            String billId = cashFlowRepo.generateBillId();

            // Calculate new cash balance
            BigDecimal newBalance = oldBalance.add(cashAmount);

            // Create cash flow entity
            CashFlow cashFlow = new CashFlow(
                    billId,
                    LocalDateTime.now(),
                    "IN",
                    cashAmount,
                    newBalance
            );

            // Save to database
            boolean isSaved = cashFlowRepo.saveCashFlow(cashFlow);

            if (isSaved) {
                return String.format("Cash flow saved successfully!\nBill ID: %s\nAmount: %s\nOld Balance: %s\nNew Balance: %s",
                        billId, cashAmount, oldBalance, newBalance);
            } else {
                return "Failed to save cash flow!";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    // Get current cash balance
    public BigDecimal getCurrentCashBalance() {
        return cashFlowRepo.getLatestCashBalance();
    }

    // Get today's total inflow
    public BigDecimal getTodayTotalInflow() {
        return cashFlowRepo.getTodayTotalInflow();
    }
}