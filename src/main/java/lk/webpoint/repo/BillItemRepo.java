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

    // NEW METHOD: Delete bill item by ID
    public boolean deleteBillItem(int itemId) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM bill_items WHERE id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, itemId);
            return pstm.executeUpdate() > 0;
        }
    }

    // NEW METHOD: Get bill item by bill ID and item code
    public BillItems getBillItemByBillIdAndItemCode(String billId, String itemCode, Connection connection)
            throws SQLException {
        String sql = "SELECT * FROM bill_items WHERE bill_id = ? AND item_code = ?";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            pstm.setString(2, itemCode);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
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

                return billItem;
            }
        }
        return null;
    }

    // NEW METHOD: Update bill item
    public boolean updateBillItem(BillItems billItem, Connection connection) throws SQLException {
        String sql = "UPDATE bill_items SET quantity = ?, unit_price = ?, discount = ?, " +
                "our_price = ?, total_price = ? WHERE id = ?";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, billItem.getQuantity());
            pstm.setDouble(2, billItem.getUnitPrice());
            pstm.setDouble(3, billItem.getDiscount());
            pstm.setDouble(4, billItem.getOurPrice());
            pstm.setDouble(5, billItem.getTotalPrice());
            pstm.setInt(6, billItem.getId());

            return pstm.executeUpdate() > 0;
        }
    }

    // NEW METHOD: Get total bill amount
    public double getTotalBillAmount(String billId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(total_price) as total FROM bill_items WHERE bill_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("total");
            }
        }
        return 0.0;
    }

    // NEW METHOD: Get total item quantity
    public int getTotalItemQuantity(String billId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(quantity) as total_quantity FROM bill_items WHERE bill_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("total_quantity");
            }
        }
        return 0;
    }

    // NEW METHOD: Get bill item by ID
    public BillItems getBillItemById(int itemId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM bill_items WHERE id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, itemId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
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

                return billItem;
            }
        }
        return null;
    }

    // NEW METHOD: Check if bill exists
    public boolean billExists(String billId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) as count FROM bill_items WHERE bill_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
        }
        return false;
    }

    // NEW METHOD: Get all bill IDs (for validation)
    public List<String> getAllBillIds() throws SQLException, ClassNotFoundException {
        String sql = "SELECT DISTINCT bill_id FROM bill_items ORDER BY bill_id";
        List<String> billIds = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                billIds.add(resultSet.getString("bill_id"));
            }
        }
        return billIds;
    }

    // NEW METHOD: Update bill item quantity only
    public boolean updateBillItemQuantity(int itemId, int newQuantity, Connection connection)
            throws SQLException {
        // First get the current item to calculate new total price
        BillItems billItem = getBillItemByIdForUpdate(itemId, connection);
        if (billItem == null) {
            return false;
        }

        // Calculate new total price
        double newTotalPrice = billItem.getUnitPrice() * newQuantity;

        String sql = "UPDATE bill_items SET quantity = ?, total_price = ? WHERE id = ?";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, newQuantity);
            pstm.setDouble(2, newTotalPrice);
            pstm.setInt(3, itemId);

            return pstm.executeUpdate() > 0;
        }
    }

    // NEW METHOD: Get bill item by ID for update (with connection)
    private BillItems getBillItemByIdForUpdate(int itemId, Connection connection)
            throws SQLException {
        String sql = "SELECT * FROM bill_items WHERE id = ? FOR UPDATE";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, itemId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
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

                return billItem;
            }
        }
        return null;
    }
}