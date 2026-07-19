package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.dto.CreditbillDTO;
import lk.webpoint.entity.CreditBillItem;
import lk.webpoint.entity.Creditbill;
import lk.webpoint.repo.CreditBillItemRepo;
import lk.webpoint.repo.CreditbillRepo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CreditbillService {
    private final CreditbillRepo creditbillRepo;
    private final CreditBillItemRepo creditBillItemRepo;

    public CreditbillService(CreditbillRepo creditbillRepo, CreditBillItemRepo creditBillItemRepo) {
        this.creditbillRepo = creditbillRepo;
        this.creditBillItemRepo = creditBillItemRepo;
    }

    public boolean saveCreditBill(CreditbillDTO creditbillDTO, List<BillItemDTO> billItems) {
        if (!"CREDIT".equalsIgnoreCase(creditbillDTO.getCreditpaymentMethod())) {
            return false;
        }

        // Convert DTO to entity
        Creditbill creditbill = new Creditbill(
                creditbillDTO.getCreditcustomerName(),
                creditbillDTO.getCreditbillDate(),
                creditbillDTO.getCredititemQuantity(),
                creditbillDTO.getCredittotalPrice(),
                creditbillDTO.getCreditnetPrice(),
                creditbillDTO.getCreditpaymentMethod()
        );

        // Save the credit bill first
        creditbillRepo.save(creditbill);

        // Set the generated ID back to the DTO
        creditbillDTO.setCreditbillId(creditbill.getCreditbillId());

        // Convert bill items to credit bill items
        List<CreditBillItem> creditBillItems = billItems.stream()
                .map(item -> new CreditBillItem(
                        creditbill.getCreditbillId(),
                        item.getItemName(),
                        item.getOurPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        // Save all items
        creditBillItemRepo.saveAll(creditBillItems);

        return true;
    }

    // Method to get all credit bills
    public List<CreditbillDTO> getAllCreditBills() {
        List<Creditbill> creditbills = creditbillRepo.findAll();
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }

    // Method to get total net price by date
    public double getTotalNetPriceByDate(LocalDate date) {
        List<Creditbill> creditbills = creditbillRepo.findByDate(date);
        return creditbills.stream()
                .mapToDouble(Creditbill::getCreditnetPrice)
                .sum();
    }

    // Method to get total net price by date range
    public double getTotalNetPriceByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Creditbill> creditbills = creditbillRepo.findByDateRange(fromDate, toDate);
        return creditbills.stream()
                .mapToDouble(Creditbill::getCreditnetPrice)
                .sum();
    }

    // Method to get credit bills by date range
    public List<CreditbillDTO> getCreditBillsByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Creditbill> creditbills = creditbillRepo.findByDateRange(fromDate, toDate);
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }

    // Method to update credit balance for a customer
    public boolean updateCreditBalance(int customerId, double paymentAmount) {
        return creditbillRepo.updateCreditBalanceForCustomer(customerId, paymentAmount);
    }

    // Method to get credit bills by customer name
    public List<CreditbillDTO> getCreditBillsByCustomerName(String customerName) {
        List<Creditbill> creditbills = creditbillRepo.findByCustomerName(customerName);
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }

    // Method to get total credit balance by customer
    public double getTotalCreditBalanceByCustomer(String customerName) {
        return creditbillRepo.getTotalCreditBalanceByCustomer(customerName);
    }

    // Method to get pending bills by customer
    public List<CreditbillDTO> getPendingBillsByCustomer(String customerName) {
        List<Creditbill> creditbills = creditbillRepo.findPendingBillsByCustomer(customerName);
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }

    // Method to mark bill as paid
    public boolean markBillAsPaid(int billId) {
        return creditbillRepo.markBillAsPaid(billId);
    }

    // Method to get credit bill by ID
    public CreditbillDTO getCreditBillById(int billId) {
        Creditbill creditbill = creditbillRepo.findByIdWithBalance(billId);
        if (creditbill != null) {
            return new CreditbillDTO(creditbill);
        }
        return null;
    }
}