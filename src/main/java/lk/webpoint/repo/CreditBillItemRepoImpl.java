package lk.webpoint.repo;

import lk.webpoint.entity.CreditBillItem;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditBillItemRepoImpl implements CreditBillItemRepo {

    @Override
    public void save(CreditBillItem item) {
        String sql = "INSERT INTO creditbillitems (creditbill_id, itemnamelist, itemnetpricelist, quantity) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, item.getCreditbillId());
            stmt.setString(2, item.getItemNameList());
            stmt.setDouble(3, item.getItemNetPriceList());
            stmt.setInt(4, item.getQuantity());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to save credit bill item", e);
        }
    }

    @Override
    public void saveAll(List<CreditBillItem> items) {
        String sql = "INSERT INTO creditbillitems (creditbill_id, itemnamelist, itemnetpricelist, quantity) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (CreditBillItem item : items) {
                stmt.setInt(1, item.getCreditbillId());
                stmt.setString(2, item.getItemNameList());
                stmt.setDouble(3, item.getItemNetPriceList());
                stmt.setInt(4, item.getQuantity());
                stmt.addBatch();
            }

            stmt.executeBatch();
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to save credit bill items", e);
        }
    }

    @Override
    public List<CreditBillItem> findByCreditBillId(int creditbillId) {
        List<CreditBillItem> items = new ArrayList<>();
        String sql = "SELECT * FROM creditbillitems WHERE creditbill_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, creditbillId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CreditBillItem item = new CreditBillItem();
                    item.setId(rs.getInt("id"));
                    item.setCreditbillId(rs.getInt("creditbill_id"));
                    item.setItemNameList(rs.getString("itemnamelist"));
                    item.setItemNetPriceList(rs.getDouble("itemnetpricelist"));
                    item.setQuantity(rs.getInt("quantity"));

                    items.add(item);
                }
            }
            return items;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to find credit bill items", e);
        }
    }

}