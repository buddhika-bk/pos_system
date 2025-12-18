package lk.webpoint.service;

import lk.webpoint.entity.CreditBillItem;
import lk.webpoint.repo.CreditBillItemRepo;
import java.util.List;

public class CreditBillItemService {
    private final CreditBillItemRepo creditBillItemRepo;

    public CreditBillItemService(CreditBillItemRepo creditBillItemRepo) {
        this.creditBillItemRepo = creditBillItemRepo;
    }

    public void saveCreditBillItem(CreditBillItem item) {
        creditBillItemRepo.save(item);
    }


    public void saveAllItems(List<CreditBillItem> items) {
        creditBillItemRepo.saveAll(items);
    }

    public List<CreditBillItem> getItemsByCreditBillId(int creditbillId) {
        return creditBillItemRepo.findByCreditBillId(creditbillId);
    }
}