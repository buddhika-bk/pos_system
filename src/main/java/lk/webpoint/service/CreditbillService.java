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

    // Add this new method to get all credit bills
    public List<CreditbillDTO> getAllCreditBills() {
        List<Creditbill> creditbills = creditbillRepo.findAll();
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }

    // In CreditbillService.java
    public double getTotalNetPriceByDate(LocalDate date) {
        List<Creditbill> creditbills = creditbillRepo.findByDate(date);
        return creditbills.stream()
                .mapToDouble(Creditbill::getCreditnetPrice)
                .sum();
    }

    public double getTotalNetPriceByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Creditbill> creditbills = creditbillRepo.findByDateRange(fromDate, toDate);
        return creditbills.stream()
                .mapToDouble(Creditbill::getCreditnetPrice)
                .sum();
    }

    public List<CreditbillDTO> getCreditBillsByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Creditbill> creditbills = creditbillRepo.findByDateRange(fromDate, toDate);
        return creditbills.stream()
                .map(CreditbillDTO::new)
                .collect(Collectors.toList());
    }
}