package lk.webpoint.repo;

import lk.webpoint.entity.CashBillItem;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CashBillItemRepoImpl implements CashBillItemRepo {

    @Override
    public void saveAll(List<CashBillItem> cashBillItems) {
        String sql = "INSERT INTO cashbillitems (cashbill_id, itemnamelist, itemnetpricelist, quantity) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (CashBillItem item : cashBillItems) {
                stmt.setInt(1, item.getCashBillId());
                stmt.setString(2, item.getItemName());
                stmt.setDouble(3, item.getOurPrice());
                stmt.setInt(4, item.getQuantity());
                stmt.addBatch();
            }

            stmt.executeBatch();
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to save cash bill items", e);
        }
    }

    @Override
    public List<CashBillItem> findByCashBillId(int cashBillId) {
        String sql = "SELECT * FROM cashbillitems WHERE cashbill_id = ?";
        List<CashBillItem> items = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cashBillId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CashBillItem item = new CashBillItem();
                    item.setCashBillItemId(rs.getInt("id"));
                    item.setCashBillId(rs.getInt("cashbill_id"));
                    item.setItemName(rs.getString("itemnamelist"));
                    item.setOurPrice(rs.getDouble("itemnetpricelist"));
                    item.setQuantity(rs.getInt("quantity"));
                    items.add(item);
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch cash bill items for ID: " + cashBillId, e);
        }

        return items;
    }
}