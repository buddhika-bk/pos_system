package lk.webpoint.repo;

import lk.webpoint.entity.Creditbill;

import java.time.LocalDate;
import java.util.List;

// In CreditbillRepo.java
public interface CreditbillRepo {
    void save(Creditbill creditbill);
    List<Creditbill> findAll();
    List<Creditbill> findByDate(LocalDate date); // Add this method
    List<Creditbill> findByDateRange(LocalDate fromDate, LocalDate toDate);
}