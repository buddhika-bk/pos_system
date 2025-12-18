package lk.webpoint.repo;

import lk.webpoint.entity.CashBillItem;
import java.util.List;

public interface CashBillItemRepo {
    void saveAll(List<CashBillItem> cashBillItems);
    List<CashBillItem> findByCashBillId(int cashBillId);
}