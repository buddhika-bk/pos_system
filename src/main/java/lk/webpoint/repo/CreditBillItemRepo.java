package lk.webpoint.repo;

import lk.webpoint.entity.CreditBillItem;
import java.util.List;

public interface CreditBillItemRepo {
    void save(CreditBillItem item);
    void saveAll(List<CreditBillItem> creditBillItems);
    List<CreditBillItem> findByCreditBillId(int creditBillId);
}