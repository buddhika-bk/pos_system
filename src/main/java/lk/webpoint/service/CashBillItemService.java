package lk.webpoint.service;

import lk.webpoint.entity.CashBillItem;
import lk.webpoint.repo.CashBillItemRepo;

import java.util.List;

public class CashBillItemService {
    private final CashBillItemRepo cashBillItemRepo;

    public CashBillItemService(CashBillItemRepo cashBillItemRepo) {
        this.cashBillItemRepo = cashBillItemRepo;
    }

    public List<CashBillItem> getItemsByCashBillId(int cashBillId) {
        return cashBillItemRepo.findByCashBillId(cashBillId);
    }
}