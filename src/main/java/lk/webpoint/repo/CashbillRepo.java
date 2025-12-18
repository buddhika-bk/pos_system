package lk.webpoint.repo;

import lk.webpoint.entity.Cashbill;
import java.time.LocalDate;
import java.util.List;

public interface CashbillRepo {
    void save(Cashbill cashbill);
    List<Cashbill> findAll();

    // Add this method
    List<Cashbill> findByDateRange(LocalDate fromDate, LocalDate toDate);
}