package lk.webpoint.repo;

import lk.webpoint.entity.CardBillItem;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardBillItemRepoImpl implements CardBillItemRepo {
    @Override
    public boolean saveAll(List<CardBillItem> items, Connection connection) throws SQLException {
        String sql = "INSERT INTO card_bill_items (billid, itemcode, itemname, quantity, " +
                "unitprice, discount, ourprice, totalprice) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            for (CardBillItem item : items) {
                pst.setInt(1, item.getBillId());
                pst.setString(2, item.getItemCode());
                pst.setString(3, item.getItemName());
                pst.setInt(4, item.getQuantity());
                pst.setDouble(5, item.getUnitPrice());
                pst.setDouble(6, item.getDiscount());
                pst.setDouble(7, item.getOurPrice());
                pst.setDouble(8, item.getTotalPrice());
                pst.addBatch();
            }

            int[] results = pst.executeBatch();
            for (int result : results) {
                if (result <= 0) {
                    return false;
                }
            }
            return true;
        }
    }

    @Override
    public List<CardBillItem> findByBillId(int billId) throws SQLException, ClassNotFoundException {
        List<CardBillItem> items = new ArrayList<>();
        String sql = "SELECT * FROM card_bill_items WHERE billid = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, billId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    CardBillItem item = new CardBillItem(
                            rs.getInt("billid"),
                            rs.getString("itemcode"),
                            rs.getString("itemname"),
                            rs.getInt("quantity"),
                            rs.getDouble("unitprice"),
                            rs.getDouble("discount"),
                            rs.getDouble("ourprice"),
                            rs.getDouble("totalprice")
                    );
                    item.setId(rs.getInt("id"));
                    items.add(item);
                }
            }
        }
        return items;
    }
}