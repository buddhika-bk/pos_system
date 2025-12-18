// File name: BillItemRepo.java
package lk.webpoint.repo;

import lk.webpoint.entity.BillItems;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BillItemRepo {
    public boolean saveBillItem(BillItems billItem) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO bill_items (bill_id, item_code, item_name, quantity, " +
                "unit_price, discount, our_price, total_price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billItem.getBillId());
            pstm.setString(2, billItem.getItemCode());
            pstm.setString(3, billItem.getItemName());
            pstm.setInt(4, billItem.getQuantity());
            pstm.setDouble(5, billItem.getUnitPrice());
            pstm.setDouble(6, billItem.getDiscount());
            pstm.setDouble(7, billItem.getOurPrice());
            pstm.setDouble(8, billItem.getTotalPrice());

            return pstm.executeUpdate() > 0;
        }
    }

    // New method to save bill item with existing connection for transaction management
    public boolean saveBillItem(BillItems billItem, Connection connection) throws SQLException {
        String sql = "INSERT INTO bill_items (bill_id, item_code, item_name, quantity, " +
                "unit_price, discount, our_price, total_price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setString(1, billItem.getBillId());
            pstm.setString(2, billItem.getItemCode());
            pstm.setString(3, billItem.getItemName());
            pstm.setInt(4, billItem.getQuantity());
            pstm.setDouble(5, billItem.getUnitPrice());
            pstm.setDouble(6, billItem.getDiscount());
            pstm.setDouble(7, billItem.getOurPrice());
            pstm.setDouble(8, billItem.getTotalPrice());

            return pstm.executeUpdate() > 0;
        }
    }

    public List<BillItems> getBillItemsByBillId(String billId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM bill_items WHERE bill_id = ?";
        List<BillItems> billItemsList = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            ResultSet resultSet = pstm.executeQuery();

            while (resultSet.next()) {
                BillItems billItem = new BillItems();
                billItem.setId(resultSet.getInt("id"));
                billItem.setBillId(resultSet.getString("bill_id"));
                billItem.setItemCode(resultSet.getString("item_code"));
                billItem.setItemName(resultSet.getString("item_name"));
                billItem.setQuantity(resultSet.getInt("quantity"));
                billItem.setUnitPrice(resultSet.getDouble("unit_price"));
                billItem.setDiscount(resultSet.getDouble("discount"));
                billItem.setOurPrice(resultSet.getDouble("our_price"));
                billItem.setTotalPrice(resultSet.getDouble("total_price"));

                billItemsList.add(billItem);
            }
        }
        return billItemsList;
    }
}