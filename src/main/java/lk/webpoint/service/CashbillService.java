package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.dto.CashbillDTO;
import lk.webpoint.entity.CashBillItem;
import lk.webpoint.entity.Cashbill;
import lk.webpoint.repo.CashbillRepo;
import lk.webpoint.repo.CashBillItemRepo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CashbillService {
    private final CashbillRepo cashbillRepo;
    private final CashBillItemRepo cashBillItemRepo; // Required for saving items

    public CashbillService(CashbillRepo cashbillRepo, CashBillItemRepo cashBillItemRepo) {
        this.cashbillRepo = cashbillRepo;
        this.cashBillItemRepo = cashBillItemRepo;
    }

    public boolean saveCashBill(CashbillDTO cashbillDTO, List<BillItemDTO> billItems, double customNetPrice) {
        if (!"CASH".equalsIgnoreCase(cashbillDTO.getPaymentMethod()) &&
                !"CARD AND CASH".equalsIgnoreCase(cashbillDTO.getPaymentMethod())) {
            return false;
        }

        // Save Cashbill with custom net price
        Cashbill cashbill = new Cashbill(
                cashbillDTO.getBillDate(),
                cashbillDTO.getItemQuantity(),
                cashbillDTO.getTotalPrice(),
                customNetPrice,  // Use the custom net price
                cashbillDTO.getPaymentMethod()
        );
        cashbillRepo.save(cashbill);

        // Map and save CashBillItems
        List<CashBillItem> cashBillItems = billItems.stream()
                .map(item -> new CashBillItem(
                        cashbill.getBillId(),  // Link to the saved bill
                        item.getItemName(),
                        item.getOurPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        cashBillItemRepo.saveAll(cashBillItems);  // Save all items
        return true;
    }

    // Overload for backward compatibility
    public boolean saveCashBill(CashbillDTO cashbillDTO, List<BillItemDTO> billItems) {
        return saveCashBill(cashbillDTO, billItems, cashbillDTO.getNetPrice());
    }

    // Add this new method
    public List<Cashbill> getAllCashBills() {
        return cashbillRepo.findAll();
    }

    // Add this method to your CashbillService class
    // Update the getTotalNetPriceByDateRange method
    public double getTotalNetPriceByDateRange(LocalDate fromDate, LocalDate toDate) {
        List<Cashbill> billsInRange = cashbillRepo.findByDateRange(fromDate, toDate);

        return billsInRange.stream()
                .mapToDouble(Cashbill::getNetPrice)
                .sum();
    }
}