package lk.webpoint.repo;

import lk.webpoint.entity.CardBillItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface CardBillItemRepo {
    boolean saveAll(List<CardBillItem> items, Connection connection) throws SQLException;
    List<CardBillItem> findByBillId(int billId) throws SQLException, ClassNotFoundException;
}