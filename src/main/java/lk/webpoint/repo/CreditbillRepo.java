package lk.webpoint.repo;

import lk.webpoint.entity.Creditbill;

import java.time.LocalDate;
import java.util.List;

public interface CreditbillRepo {
    void save(Creditbill creditbill);
    List<Creditbill> findAll();
    List<Creditbill> findByDate(LocalDate date);
    List<Creditbill> findByDateRange(LocalDate fromDate, LocalDate toDate);

    // Additional methods for customer credit management
    List<Creditbill> findByCustomerName(String customerName);
    double getTotalCreditByCustomer(String customerName);
    double getTotalCreditBalanceByCustomer(String customerName);
    LocalDate getLastBillDateByCustomer(String customerName);
    boolean updateCreditBalance(int billId, double newBalance);
    List<Creditbill> findPendingBillsByCustomer(String customerName);
    boolean markBillAsPaid(int billId);
    double getTotalNetPriceByCustomerAndDate(String customerName, LocalDate date);
    double getTotalNetPriceByCustomerAndDateRange(String customerName, LocalDate fromDate, LocalDate toDate);
    Creditbill findByIdWithBalance(int billId);
    boolean deleteById(int billId);
    boolean update(Creditbill creditbill);
    boolean updateCreditBalanceForCustomer(int customerId, double paymentAmount);
}