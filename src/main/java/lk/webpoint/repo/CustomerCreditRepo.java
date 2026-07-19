package lk.webpoint.repo;

import lk.webpoint.dto.CustomerCreditDTO;
import java.util.List;

public interface CustomerCreditRepo {
    List<CustomerCreditDTO> getAllCustomerCredits();
    List<CustomerCreditDTO> getCustomerCreditByNic(String nic);
    boolean recordDashboardPayment(int customerId, double amount, String billId);
    boolean recordCreditPagePayment(int customerId, double amount);
    double getTotalPaidFromDashboard(int customerId);
    double getTotalPaidFromCreditPage(int customerId);
    double getTotalPaidAmountByCustomerId(int customerId);

    // Add these missing methods
    double getTotalCreditValueByCustomerId(int customerId);
    boolean updateCreditBalance(int customerId, double paymentAmount);

    // Optional: Add search by contact if needed
    List<CustomerCreditDTO> getCustomerCreditByContact(String contact);
    double getCustomerTotalCreditBalance(int customerId);
}