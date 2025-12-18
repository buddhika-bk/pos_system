package lk.webpoint.repo;

import lk.webpoint.dto.CardDTO;
import lk.webpoint.entity.Cardbill;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface CardRepo {
    boolean saveCardBill(CardDTO cardDTO, Connection connection) throws SQLException;
    boolean save(Cardbill cardbill, Connection connection) throws SQLException; // Added this method
    List<CardDTO> getAllCardBills() throws SQLException, ClassNotFoundException;
    List<Cardbill> findAll() throws SQLException, ClassNotFoundException; // Added this method
}