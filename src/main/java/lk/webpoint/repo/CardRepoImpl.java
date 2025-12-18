package lk.webpoint.repo;

import lk.webpoint.dto.CardDTO;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardRepoImpl implements CardRepo {

    @Override
    public boolean saveCardBill(CardDTO cardDTO, Connection connection) throws SQLException {
        String sql = "INSERT INTO card (billdate, itemquantity, totalprice, netprice, paymentmethod) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setDate(1, Date.valueOf(cardDTO.getBillDate()));
            pst.setInt(2, cardDTO.getItemQuantity());
            pst.setDouble(3, cardDTO.getTotalPrice());
            pst.setDouble(4, cardDTO.getNetPrice());
            pst.setString(5, cardDTO.getPaymentMethod());

            int affectedRows = pst.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    cardDTO.setBillId(generatedKeys.getInt(1));
                }
            }
            return true;
        }
    }

    @Override
    public boolean save(Cardbill cardbill, Connection connection) throws SQLException {
        String sql = "INSERT INTO card (billdate, itemquantity, totalprice, netprice, paymentmethod) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setDate(1, Date.valueOf(cardbill.getBillDate()));
            pst.setInt(2, cardbill.getItemQuantity());
            pst.setDouble(3, cardbill.getTotalPrice());
            pst.setDouble(4, cardbill.getNetPrice());
            pst.setString(5, cardbill.getPaymentMethod());

            int affectedRows = pst.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    cardbill.setBillId(generatedKeys.getInt(1));
                }
            }
            return true;
        }
    }

    @Override
    public List<CardDTO> getAllCardBills() throws SQLException, ClassNotFoundException {
        List<CardDTO> cardBills = new ArrayList<>();
        String sql = "SELECT * FROM card ORDER BY billdate DESC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                CardDTO cardDTO = new CardDTO(
                        rs.getDate("billdate").toLocalDate(),
                        rs.getInt("itemquantity"),
                        rs.getDouble("totalprice"),
                        rs.getDouble("netprice"),
                        rs.getString("paymentmethod")
                );
                cardDTO.setBillId(rs.getInt("billid"));
                cardBills.add(cardDTO);
            }
        }
        return cardBills;
    }

    @Override
    public List<Cardbill> findAll() throws SQLException, ClassNotFoundException {
        List<Cardbill> cardBills = new ArrayList<>();
        String sql = "SELECT * FROM card ORDER BY billdate DESC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Cardbill cardbill = new Cardbill(
                        rs.getDate("billdate").toLocalDate(),
                        rs.getInt("itemquantity"),
                        rs.getDouble("totalprice"),
                        rs.getDouble("netprice"),
                        rs.getString("paymentmethod")
                );
                cardbill.setBillId(rs.getInt("billid"));
                cardBills.add(cardbill);
            }
        }
        return cardBills;
    }
}