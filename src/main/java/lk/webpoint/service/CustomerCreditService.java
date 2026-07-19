package lk.webpoint.service;

import lk.webpoint.dto.CustomerCreditDTO;
import lk.webpoint.repo.CustomerCreditRepo;
import lk.webpoint.repo.CustomerCreditRepoImpl;

import java.util.List;

public class CustomerCreditService {
    private final CustomerCreditRepo customerCreditRepo;

    public CustomerCreditService() {
        this.customerCreditRepo = new CustomerCreditRepoImpl();
    }

    /**
     * Get all customer credits with their payment details
     */
    public List<CustomerCreditDTO> getAllCustomerCredits() {
        try {
            List<CustomerCreditDTO> credits = customerCreditRepo.getAllCustomerCredits();

            // Validate and ensure data consistency
            for (CustomerCreditDTO credit : credits) {
                validateAndFixCreditData(credit);
            }

            return credits;
        } catch (Exception e) {
            System.err.println("Failed to get all customer credits: " + e.getMessage());
            throw new RuntimeException("Failed to load customer credit data. Please check database connection.", e);
        }
    }

    /**
     * Search customer credits by NIC (partial match)
     */
    public List<CustomerCreditDTO> searchCustomerCreditsByNic(String nic) {
        if (nic == null || nic.trim().isEmpty()) {
            throw new IllegalArgumentException("NIC cannot be null or empty");
        }

        try {
            String searchTerm = nic.trim();
            List<CustomerCreditDTO> credits = customerCreditRepo.getCustomerCreditByNic(searchTerm);

            // Validate and ensure data consistency
            for (CustomerCreditDTO credit : credits) {
                validateAndFixCreditData(credit);
            }

            return credits;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Failed to search customer credits by NIC '" + nic + "': " + e.getMessage());
            throw new RuntimeException("Search failed. Please try again.", e);
        }
    }

    /**
     * Process payment from Credit Page
     */
    public boolean processPayment(int customerId, double paymentAmount) {
        validatePaymentParameters(customerId, paymentAmount, "CREDIT_PAGE");

        try {
            // Get current balance
            double currentBalance = getTotalBalanceByCustomerId(customerId);

            // Validate that payment doesn't exceed balance
            if (paymentAmount > currentBalance) {
                throw new IllegalArgumentException(
                        String.format("Payment amount (Rs. %.2f) exceeds current balance (Rs. %.2f)",
                                paymentAmount, currentBalance)
                );
            }

            // Record the payment in customer_payments table
            boolean paymentRecorded = customerCreditRepo.recordCreditPagePayment(customerId, paymentAmount);

            if (!paymentRecorded) {
                System.err.println("Failed to record payment for customer ID: " + customerId);
                return false;
            }

            // Update credit balances in creditbill table (FIFO method)
            boolean balanceUpdated = customerCreditRepo.updateCreditBalance(customerId, paymentAmount);

            if (!balanceUpdated) {
                System.err.println("Warning: Credit balance update may have failed for customer ID: " + customerId);
                // Payment was recorded, so we still return true
            }

            System.out.println("Payment processed successfully for customer ID " + customerId +
                    ": Rs. " + paymentAmount);
            return true;

        } catch (IllegalArgumentException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            System.err.println("Failed to process payment for customer ID " + customerId + ": " + e.getMessage());
            throw new RuntimeException("Payment processing failed. Please try again.", e);
        }
    }

    /**
     * Process payment from Dashboard (during bill creation)
     */
    public boolean processDashboardPayment(int customerId, double paymentAmount, String billId) {
        validatePaymentParameters(customerId, paymentAmount, "DASHBOARD");

        if (billId == null || billId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill ID cannot be null or empty");
        }

        try {
            // Get current balance
            double currentBalance = getTotalBalanceByCustomerId(customerId);

            // Validate that payment doesn't exceed balance
            if (paymentAmount > currentBalance) {
                throw new IllegalArgumentException(
                        String.format("Payment amount (Rs. %.2f) exceeds current balance (Rs. %.2f)",
                                paymentAmount, currentBalance)
                );
            }

            // Record dashboard payment with bill reference
            boolean paymentRecorded = customerCreditRepo.recordDashboardPayment(
                    customerId, paymentAmount, billId.trim()
            );

            if (!paymentRecorded) {
                System.err.println("Failed to record dashboard payment for customer ID: " + customerId);
                return false;
            }

            // Also update credit balance
            customerCreditRepo.updateCreditBalance(customerId, paymentAmount);

            System.out.println("Dashboard payment processed successfully for customer ID " + customerId +
                    ": Rs. " + paymentAmount + " (Bill: " + billId + ")");
            return true;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Failed to process dashboard payment for customer ID " + customerId +
                    ": " + e.getMessage());
            throw new RuntimeException("Dashboard payment processing failed.", e);
        }
    }

    /**
     * Get total credit balance for a customer
     */
    public double getTotalBalanceByCustomerId(int customerId) {
        validateCustomerId(customerId);

        try {
            double balance = customerCreditRepo.getCustomerTotalCreditBalance(customerId);

            // Ensure non-negative balance
            if (balance < 0) {
                System.err.println("Negative balance detected for customer ID " + customerId +
                        ": " + balance + ". Setting to 0.");
                return 0.0;
            }

            return balance;
        } catch (Exception e) {
            System.err.println("Failed to get balance for customer ID " + customerId + ": " + e.getMessage());
            return 0.0; // Return 0 instead of throwing exception to prevent UI crashes
        }
    }

    /**
     * Get total paid amount from dashboard
     */
    public double getTotalPaidFromDashboard(int customerId) {
        validateCustomerId(customerId);

        try {
            return customerCreditRepo.getTotalPaidFromDashboard(customerId);
        } catch (Exception e) {
            System.err.println("Failed to get dashboard payments for customer ID " + customerId +
                    ": " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Get total paid amount from credit page
     */
    public double getTotalPaidFromCreditPage(int customerId) {
        validateCustomerId(customerId);

        try {
            return customerCreditRepo.getTotalPaidFromCreditPage(customerId);
        } catch (Exception e) {
            System.err.println("Failed to get credit page payments for customer ID " + customerId +
                    ": " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Get total paid amount from all sources
     */
    public double getTotalPaidAmount(int customerId) {
        validateCustomerId(customerId);

        try {
            return customerCreditRepo.getTotalPaidAmountByCustomerId(customerId);
        } catch (Exception e) {
            System.err.println("Failed to get total paid amount for customer ID " + customerId +
                    ": " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Get customer status (Completed/Pending)
     */
    public String getCustomerStatus(int customerId) {
        validateCustomerId(customerId);

        try {
            double balance = getTotalBalanceByCustomerId(customerId);
            if (balance <= 0) {
                return "Completed";
            } else {
                return "Pending";
            }
        } catch (Exception e) {
            System.err.println("Failed to get status for customer ID " + customerId + ": " + e.getMessage());
            return "Unknown";
        }
    }

    /**
     * Get total credit value for a customer
     */
    public double getTotalCreditValueByCustomerId(int customerId) {
        validateCustomerId(customerId);

        try {
            return customerCreditRepo.getTotalCreditValueByCustomerId(customerId);
        } catch (Exception e) {
            System.err.println("Failed to get total credit value for customer ID " + customerId +
                    ": " + e.getMessage());
            return 0.0;
        }
    }

    /**
     * Search customer credits by contact number
     */
    public List<CustomerCreditDTO> searchCustomerCreditsByContact(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact cannot be null or empty");
        }

        try {
            String searchTerm = contact.trim();
            List<CustomerCreditDTO> credits = customerCreditRepo.getCustomerCreditByContact(searchTerm);

            for (CustomerCreditDTO credit : credits) {
                validateAndFixCreditData(credit);
            }

            return credits;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Failed to search customer credits by contact '" + contact + "': " + e.getMessage());
            throw new RuntimeException("Search by contact failed.", e);
        }
    }

    /**
     * Check if customer has pending credits
     */
    public boolean hasPendingCredits(int customerId) {
        validateCustomerId(customerId);

        try {
            double balance = getTotalBalanceByCustomerId(customerId);
            return balance > 0;
        } catch (Exception e) {
            System.err.println("Failed to check pending credits for customer ID " + customerId +
                    ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Get customer credit summary
     */
    public String getCustomerCreditSummary(int customerId) {
        validateCustomerId(customerId);

        try {
            double totalCredit = getTotalCreditValueByCustomerId(customerId);
            double totalPaid = getTotalPaidAmount(customerId);
            double balance = getTotalBalanceByCustomerId(customerId);
            String status = getCustomerStatus(customerId);

            return String.format(
                    "Credit Summary:\n" +
                            "Total Credit: Rs. %,.2f\n" +
                            "Total Paid: Rs. %,.2f\n" +
                            "Current Balance: Rs. %,.2f\n" +
                            "Status: %s",
                    totalCredit, totalPaid, balance, status
            );
        } catch (Exception e) {
            System.err.println("Failed to get credit summary for customer ID " + customerId +
                    ": " + e.getMessage());
            return "Unable to load credit summary.";
        }
    }

    // ==================== PRIVATE HELPER METHODS ====================

    /**
     * Validate payment parameters
     */
    private void validatePaymentParameters(int customerId, double paymentAmount, String source) {
        validateCustomerId(customerId);

        if (paymentAmount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0");
        }

        if (paymentAmount > 1000000) { // Reasonable limit
            throw new IllegalArgumentException("Payment amount is too large");
        }

        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment source cannot be null or empty");
        }
    }

    /**
     * Validate customer ID
     */
    private void validateCustomerId(int customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID: " + customerId);
        }
    }

    /**
     * Validate and fix credit data consistency
     */
    private void validateAndFixCreditData(CustomerCreditDTO credit) {
        if (credit == null) return;

        // Ensure credit balance is non-negative
        double calculatedBalance = Math.max(0, credit.getCreditvalue() - credit.getPaybillamount());

        // Update if there's a discrepancy
        if (Math.abs(credit.getCreditbalance() - calculatedBalance) > 0.01) {
            System.err.println("Correcting credit balance for customer " + credit.getCusname() +
                    " (ID: " + credit.getCusid() + ")" +
                    " Old: " + credit.getCreditbalance() +
                    " New: " + calculatedBalance);
            credit.setCreditbalance(calculatedBalance);
        }

        // Update status based on corrected balance
        if (credit.getCreditbalance() <= 0) {
            credit.setStatus("Completed");
        } else {
            credit.setStatus("Pending");
        }

        // Ensure paybillamount doesn't exceed creditvalue
        if (credit.getPaybillamount() > credit.getCreditvalue()) {
            System.err.println("Paybill amount exceeds credit value for customer " + credit.getCusname());
            credit.setPaybillamount(credit.getCreditvalue());
            credit.setCreditbalance(0);
            credit.setStatus("Completed");
        }
    }

    /**
     * Refresh customer credit data (useful after payments)
     */
    public void refreshCustomerCredit(CustomerCreditDTO credit) {
        if (credit == null) return;

        try {
            // Get fresh data from repository
            List<CustomerCreditDTO> freshData = customerCreditRepo.getCustomerCreditByNic(credit.getCusnic());

            if (!freshData.isEmpty()) {
                CustomerCreditDTO freshCredit = freshData.get(0);
                credit.setCreditvalue(freshCredit.getCreditvalue());
                credit.setPaybillamount(freshCredit.getPaybillamount());
                credit.setCreditbalance(freshCredit.getCreditbalance());
                credit.setStatus(freshCredit.getStatus());
                credit.setLastbilldate(freshCredit.getLastbilldate());
            }
        } catch (Exception e) {
            System.err.println("Failed to refresh credit data for customer " + credit.getCusname() +
                    ": " + e.getMessage());
        }
    }
}