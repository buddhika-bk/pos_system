package lk.webpoint.util;

import lk.webpoint.dto.CustomerCreditDTO;
import lk.webpoint.dto.BillMasterDTO;
import lk.webpoint.dto.SupplierCreditDTO;
import lk.webpoint.service.CustomerCreditService;
import lk.webpoint.service.BillMasterService;
import lk.webpoint.service.SupplierCreditService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportUtils {

    private final BillMasterService billMasterService = new BillMasterService();
    private final CustomerCreditService customerCreditService = new CustomerCreditService();
    private final SupplierCreditService supplierCreditService = new SupplierCreditService();

    // 1. FIXED: Payment Process Analysis - Properly handles combined payments
    public Map<String, Double> getPaymentProcessData(String duration) {
        Map<String, Double> paymentData = new HashMap<>();
        List<BillMasterDTO> allBills = billMasterService.getAllBillMasters();

        LocalDateTime startDate = getStartDateForDuration(duration);

        for (BillMasterDTO bill : allBills) {
            LocalDateTime billDateTime = LocalDateTime.of(bill.getBillDate(),
                    bill.getBillTime() != null ? bill.getBillTime() : LocalTime.MIDNIGHT);

            if (billDateTime.isAfter(startDate) || billDateTime.isEqual(startDate)) {
                String paymentMethod = bill.getPaymentMethod();
                double netPrice = bill.getNetPrice();

                if (paymentMethod != null && !paymentMethod.trim().isEmpty()) {
                    String method = paymentMethod.trim();

                    // Check if this is a combined payment
                    if (isCombinedPayment(method)) {
                        // Handle combined payments properly
                        handleCombinedPayment(method, netPrice, paymentData);
                    } else {
                        // Handle single payment method
                        String cleanMethod = cleanPaymentMethod(method);
                        if (!cleanMethod.isEmpty()) {
                            paymentData.put(cleanMethod,
                                    paymentData.getOrDefault(cleanMethod, 0.0) + netPrice);
                        }
                    }
                }
            }
        }

        // Ensure all categories exist (even if zero)
        ensureAllPaymentCategories(paymentData);

        return paymentData;
    }

    // Check if payment method contains multiple payment types
    private boolean isCombinedPayment(String paymentMethod) {
        if (paymentMethod == null) return false;

        String lowerMethod = paymentMethod.toLowerCase();
        return lowerMethod.contains(" and ") ||
                lowerMethod.contains(" & ") ||
                lowerMethod.contains("+") ||
                lowerMethod.contains("/");
    }

    // Handle combined payments like "Card and Cash", "Cash & Card", etc.
    private void handleCombinedPayment(String paymentMethod, double totalAmount, Map<String, Double> paymentData) {
        String lowerMethod = paymentMethod.toLowerCase();

        // Extract individual payment methods
        String[] parts;

        if (lowerMethod.contains(" and ")) {
            parts = paymentMethod.split("(?i)\\s+and\\s+");
        } else if (lowerMethod.contains(" & ")) {
            parts = paymentMethod.split("\\s*&\\s*");
        } else if (lowerMethod.contains("+")) {
            parts = paymentMethod.split("\\s*\\+\\s*");
        } else if (lowerMethod.contains("/")) {
            parts = paymentMethod.split("\\s*/\\s*");
        } else {
            // Default to splitting by space if no separator found
            parts = paymentMethod.split("\\s+");
        }

        // Get card and cash amounts from the bill
        double cardAmount = 0;
        double cashAmount = 0;

        // Try to extract amounts from the bill data
        BillMasterDTO bill = findBillByPaymentMethod(paymentMethod);
        if (bill != null) {
            cardAmount = bill.getCardAmount();
            cashAmount = bill.getCashBalance();

            // If specific amounts are available, use them
            if (cardAmount > 0 || cashAmount > 0) {
                String cleanCard = cleanPaymentMethod("Card");
                String cleanCash = cleanPaymentMethod("Cash");

                if (cardAmount > 0) {
                    paymentData.put(cleanCard, paymentData.getOrDefault(cleanCard, 0.0) + cardAmount);
                }
                if (cashAmount > 0) {
                    paymentData.put(cleanCash, paymentData.getOrDefault(cleanCash, 0.0) + cashAmount);
                }
                return;
            }
        }

        // If we can't get specific amounts, split equally or based on method names
        int cardMethods = 0;
        int cashMethods = 0;
        int creditMethods = 0;
        int otherMethods = 0;

        for (String part : parts) {
            String cleanPart = cleanPaymentMethod(part);
            switch (cleanPart) {
                case "Card":
                    cardMethods++;
                    break;
                case "Cash":
                    cashMethods++;
                    break;
                case "Credit":
                    creditMethods++;
                    break;
                default:
                    otherMethods++;
                    break;
            }
        }

        int totalMethods = cardMethods + cashMethods + creditMethods + otherMethods;

        if (totalMethods > 0) {
            // Distribute amount proportionally
            for (String part : parts) {
                String cleanMethod = cleanPaymentMethod(part);
                if (!cleanMethod.isEmpty()) {
                    double methodCount = 0;
                    switch (cleanMethod) {
                        case "Card": methodCount = cardMethods; break;
                        case "Cash": methodCount = cashMethods; break;
                        case "Credit": methodCount = creditMethods; break;
                        default: methodCount = otherMethods; break;
                    }

                    if (methodCount > 0) {
                        double methodAmount = totalAmount * (methodCount / totalMethods);
                        paymentData.put(cleanMethod,
                                paymentData.getOrDefault(cleanMethod, 0.0) + methodAmount);
                    }
                }
            }
        }
    }

    // Helper method to find a bill by payment method (for demonstration)
    private BillMasterDTO findBillByPaymentMethod(String paymentMethod) {
        try {
            List<BillMasterDTO> allBills = billMasterService.getAllBillMasters();
            for (BillMasterDTO bill : allBills) {
                if (paymentMethod.equals(bill.getPaymentMethod())) {
                    return bill;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String cleanPaymentMethod(String method) {
        if (method == null || method.trim().isEmpty()) return "";

        String clean = method.trim().toLowerCase();

        if (clean.contains("cash")) return "Cash";
        if (clean.contains("card") || clean.contains("debit") || clean.contains("credit card") || clean.contains("visa") || clean.contains("mastercard"))
            return "Card";
        if (clean.contains("credit") && !clean.contains("credit card")) return "Credit";
        if (clean.contains("cheque") || clean.contains("check")) return "Cheque";
        if (clean.contains("online") || clean.contains("digital") || clean.contains("bank") || clean.contains("transfer"))
            return "Online";

        // Check for common misspellings
        if (clean.equals("crdit")) return "Credit";
        if (clean.equals("cas")) return "Cash";
        if (clean.equals("crad")) return "Card";

        return "Other";
    }

    private void ensureAllPaymentCategories(Map<String, Double> paymentData) {
        String[] categories = {"Cash", "Card", "Credit", "Online", "Cheque", "Other"};
        for (String category : categories) {
            paymentData.putIfAbsent(category, 0.0);
        }
    }

    // 2. Supply Management Analysis
    public Map<String, Double> getSupplyManagementData(String duration) {
        Map<String, Double> supplyData = new HashMap<>();
        List<SupplierCreditDTO> allSuppliers = supplierCreditService.getAllSupplierCredits();

        LocalDate startDate = getStartDateForDuration(duration).toLocalDate();
        LocalDate endDate = LocalDate.now();

        double totalPaid = 0;
        double totalCredit = 0;

        for (SupplierCreditDTO supplier : allSuppliers) {
            LocalDate lastBillDate = supplier.getLastBillDate();
            if (lastBillDate != null &&
                    !lastBillDate.isBefore(startDate) &&
                    !lastBillDate.isAfter(endDate)) {

                if ("Complete".equalsIgnoreCase(supplier.getStatus()) ||
                        "Paid".equalsIgnoreCase(supplier.getStatus())) {
                    totalPaid += supplier.getPayAmount();
                } else if (supplier.getCreditBalance() > 0) {
                    totalCredit += supplier.getCreditBalance();
                }
            }
        }

        supplyData.put("Paid", totalPaid);
        supplyData.put("Credit", totalCredit);

        return supplyData;
    }

    // 3. Customer Management Analysis
    public Map<String, Double> getCustomerManagementData(String duration) {
        Map<String, Double> customerData = new HashMap<>();

        try {
            List<CustomerCreditDTO> allCustomers = customerCreditService.getAllCustomerCredits();

            double totalPaid = 0;
            double totalCredit = 0;
            int paidCount = 0;
            int creditCount = 0;

            for (CustomerCreditDTO customer : allCustomers) {
                double creditBalance = customer.getCreditbalance();
                double paidAmount = customer.getPaybillamount();

                if (creditBalance <= 0) {
                    totalPaid += paidAmount;
                    paidCount++;
                } else if (creditBalance > 0) {
                    totalCredit += creditBalance;
                    creditCount++;
                }
            }

            customerData.put("Paid", totalPaid);
            customerData.put("Credit", totalCredit);
            customerData.put("PaidCount", (double) paidCount);
            customerData.put("CreditCount", (double) creditCount);

        } catch (Exception e) {
            e.printStackTrace();
            customerData.put("Paid", 0.0);
            customerData.put("Credit", 0.0);
            customerData.put("PaidCount", 0.0);
            customerData.put("CreditCount", 0.0);
        }

        return customerData;
    }

    // Alternative simpler method that directly uses credit balance
    public Map<String, Double> getCustomerCreditData() {
        Map<String, Double> customerData = new HashMap<>();

        try {
            List<CustomerCreditDTO> allCustomers = customerCreditService.getAllCustomerCredits();

            double completedTotal = 0;
            double pendingTotal = 0;
            int completedCount = 0;
            int pendingCount = 0;

            for (CustomerCreditDTO customer : allCustomers) {
                String status = customer.getStatus();
                double balance = customer.getCreditbalance();

                if ("Completed".equalsIgnoreCase(status) || balance <= 0) {
                    completedTotal += customer.getPaybillamount();
                    completedCount++;
                } else if ("Pending".equalsIgnoreCase(status) || balance > 0) {
                    pendingTotal += balance;
                    pendingCount++;
                }
            }

            customerData.put("Completed", completedTotal);
            customerData.put("Pending", pendingTotal);
            customerData.put("CompletedCount", (double) completedCount);
            customerData.put("PendingCount", (double) pendingCount);

        } catch (Exception e) {
            e.printStackTrace();
            customerData.put("Completed", 0.0);
            customerData.put("Pending", 0.0);
            customerData.put("CompletedCount", 0.0);
            customerData.put("PendingCount", 0.0);
        }

        return customerData;
    }

    private LocalDateTime getStartDateForDuration(String duration) {
        LocalDateTime now = LocalDateTime.now();

        switch (duration.toLowerCase()) {
            case "today":
                return LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
            case "weekly":
                return now.minus(7, ChronoUnit.DAYS);
            case "monthly":
                LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
                return LocalDateTime.of(firstDayOfMonth, LocalTime.MIDNIGHT);
            case "annually":
                LocalDate firstDayOfYear = LocalDate.now().withDayOfYear(1);
                return LocalDateTime.of(firstDayOfYear, LocalTime.MIDNIGHT);
            default:
                return now.minus(30, ChronoUnit.DAYS);
        }
    }

    // Get chart data for PieChart
    public Map<String, Double> getChartDataForPaymentMethods(String duration) {
        Map<String, Double> rawData = getPaymentProcessData(duration);
        Map<String, Double> chartData = new HashMap<>();

        // Filter out zero values and format for display
        for (Map.Entry<String, Double> entry : rawData.entrySet()) {
            if (entry.getValue() > 0) {
                chartData.put(entry.getKey(), entry.getValue());
            }
        }

        // If all are zero, at least show Cash with 0
        if (chartData.isEmpty()) {
            chartData.put("Cash", 0.0);
        }

        return chartData;
    }

    // Get data freshness info
    public String getDataFreshnessInfo() {
        try {
            List<BillMasterDTO> bills = billMasterService.getAllBillMasters();
            if (bills.isEmpty()) {
                return "No transaction data";
            }

            // Get latest bill date
            LocalDate latestDate = null;
            for (BillMasterDTO bill : bills) {
                LocalDate billDate = bill.getBillDate();
                if (latestDate == null || (billDate != null && billDate.isAfter(latestDate))) {
                    latestDate = billDate;
                }
            }

            if (latestDate == null) {
                return "No dates found";
            }

            long daysSinceLastUpdate = ChronoUnit.DAYS.between(latestDate, LocalDate.now());

            if (daysSinceLastUpdate == 0) {
                return "Updated today";
            } else if (daysSinceLastUpdate == 1) {
                return "Updated yesterday";
            } else if (daysSinceLastUpdate < 7) {
                return String.format("Updated %d days ago", daysSinceLastUpdate);
            } else {
                return String.format("Updated on %s", latestDate.toString());
            }
        } catch (Exception e) {
            return "Data status unknown";
        }
    }

    // NEW METHOD: Get payment method counts for display
    public Map<String, Integer> getPaymentMethodCounts(String duration) {
        Map<String, Integer> counts = new HashMap<>();
        List<BillMasterDTO> allBills = billMasterService.getAllBillMasters();

        LocalDateTime startDate = getStartDateForDuration(duration);

        // Initialize all categories
        String[] categories = {"Cash", "Card", "Credit", "Online", "Cheque", "Other"};
        for (String category : categories) {
            counts.put(category, 0);
        }

        for (BillMasterDTO bill : allBills) {
            LocalDateTime billDateTime = LocalDateTime.of(bill.getBillDate(),
                    bill.getBillTime() != null ? bill.getBillTime() : LocalTime.MIDNIGHT);

            if (billDateTime.isAfter(startDate) || billDateTime.isEqual(startDate)) {
                String paymentMethod = bill.getPaymentMethod();

                if (paymentMethod != null && !paymentMethod.trim().isEmpty()) {
                    String method = paymentMethod.trim();

                    // Check if this is a combined payment
                    if (isCombinedPayment(method)) {
                        // Handle combined payment by incrementing counts for each method
                        handleCombinedPaymentCount(method, counts);
                    } else {
                        // Handle single payment method
                        String cleanMethod = cleanPaymentMethod(method);
                        if (!cleanMethod.isEmpty()) {
                            counts.put(cleanMethod, counts.getOrDefault(cleanMethod, 0) + 1);
                        }
                    }
                }
            }
        }

        return counts;
    }

    // Handle combined payment counts
    private void handleCombinedPaymentCount(String paymentMethod, Map<String, Integer> counts) {
        String lowerMethod = paymentMethod.toLowerCase();
        String[] parts;

        if (lowerMethod.contains(" and ")) {
            parts = paymentMethod.split("(?i)\\s+and\\s+");
        } else if (lowerMethod.contains(" & ")) {
            parts = paymentMethod.split("\\s*&\\s*");
        } else if (lowerMethod.contains("+")) {
            parts = paymentMethod.split("\\s*\\+\\s*");
        } else if (lowerMethod.contains("/")) {
            parts = paymentMethod.split("\\s*/\\s*");
        } else {
            parts = paymentMethod.split("\\s+");
        }

        for (String part : parts) {
            String cleanMethod = cleanPaymentMethod(part);
            if (!cleanMethod.isEmpty()) {
                counts.put(cleanMethod, counts.getOrDefault(cleanMethod, 0) + 1);
            }
        }
    }
}