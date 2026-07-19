package lk.webpoint.repo;

import lk.webpoint.entity.GrnSupply;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnSupplyRepo {

    public boolean saveGrnSupply(GrnSupply grnSupply) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "INSERT INTO grnsupply (supplier_name, bill_ref_no, grn_date, payment_method, " +
                        "cash_amount, card_amount, total_items, total_cost) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        );

        pstm.setString(1, grnSupply.getSupplierName());
        pstm.setString(2, grnSupply.getBillRefNo());
        pstm.setDate(3, Date.valueOf(grnSupply.getGrnDate()));
        pstm.setString(4, grnSupply.getPaymentMethod());
        pstm.setDouble(5, grnSupply.getCashAmount());
        pstm.setDouble(6, grnSupply.getCardAmount());
        pstm.setInt(7, grnSupply.getTotalItems());
        pstm.setDouble(8, grnSupply.getTotalCost());

        return pstm.executeUpdate() > 0;
    }

    public boolean updateGrnSupply(GrnSupply grnSupply) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "UPDATE grnsupply SET supplier_name=?, grn_date=?, payment_method=?, " +
                        "cash_amount=?, card_amount=?, total_items=?, total_cost=? WHERE bill_ref_no=?"
        );

        pstm.setString(1, grnSupply.getSupplierName());
        pstm.setDate(2, Date.valueOf(grnSupply.getGrnDate()));
        pstm.setString(3, grnSupply.getPaymentMethod());
        pstm.setDouble(4, grnSupply.getCashAmount());
        pstm.setDouble(5, grnSupply.getCardAmount());
        pstm.setInt(6, grnSupply.getTotalItems());
        pstm.setDouble(7, grnSupply.getTotalCost());
        pstm.setString(8, grnSupply.getBillRefNo());

        return pstm.executeUpdate() > 0;
    }

    public boolean deleteGrnSupply(String billRefNo) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "DELETE FROM grnsupply WHERE bill_ref_no=?"
        );
        pstm.setString(1, billRefNo);

        return pstm.executeUpdate() > 0;
    }

    public GrnSupply findGrnSupplyByBillRefNo(String billRefNo) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT * FROM grnsupply WHERE bill_ref_no=?"
        );
        pstm.setString(1, billRefNo);

        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return extractGrnSupplyFromResultSet(resultSet);
        }

        return null;
    }

    public List<GrnSupply> findAll() throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM grnsupply ORDER BY grn_date DESC");

        List<GrnSupply> grnSupplyList = new ArrayList<>();

        while (resultSet.next()) {
            grnSupplyList.add(extractGrnSupplyFromResultSet(resultSet));
        }

        return grnSupplyList;
    }

    public List<GrnSupply> searchBySupplierName(String keyword) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT * FROM grnsupply WHERE supplier_name LIKE ? ORDER BY grn_date DESC"
        );
        pstm.setString(1, "%" + keyword + "%");
        ResultSet resultSet = pstm.executeQuery();

        List<GrnSupply> grnSupplyList = new ArrayList<>();

        while (resultSet.next()) {
            grnSupplyList.add(extractGrnSupplyFromResultSet(resultSet));
        }

        return grnSupplyList;
    }

    public List<GrnSupply> findByDateRange(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT * FROM grnsupply WHERE grn_date BETWEEN ? AND ? ORDER BY grn_date"
        );
        pstm.setDate(1, Date.valueOf(fromDate));
        pstm.setDate(2, Date.valueOf(toDate));
        ResultSet resultSet = pstm.executeQuery();

        List<GrnSupply> grnSupplyList = new ArrayList<>();

        while (resultSet.next()) {
            grnSupplyList.add(extractGrnSupplyFromResultSet(resultSet));
        }

        return grnSupplyList;
    }

    public boolean isBillRefNoExists(String billRefNo) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT COUNT(*) FROM grnsupply WHERE bill_ref_no=?"
        );
        pstm.setString(1, billRefNo);

        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1) > 0;
        }

        return false;
    }

    public List<GrnSupply> findByPaymentMethod(String paymentMethod) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT * FROM grnsupply WHERE payment_method = ? ORDER BY grn_date DESC"
        );
        pstm.setString(1, paymentMethod);
        ResultSet resultSet = pstm.executeQuery();

        List<GrnSupply> grnSupplyList = new ArrayList<>();

        while (resultSet.next()) {
            grnSupplyList.add(extractGrnSupplyFromResultSet(resultSet));
        }

        return grnSupplyList;
    }

    public double getTotalCostBySupplier(String supplierName) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT SUM(total_cost) as total FROM grnsupply WHERE supplier_name = ?"
        );
        pstm.setString(1, supplierName);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return resultSet.getDouble("total");
        }

        return 0.0;
    }

    public double getTotalCostByDateRange(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT SUM(total_cost) as total FROM grnsupply WHERE grn_date BETWEEN ? AND ?"
        );
        pstm.setDate(1, Date.valueOf(fromDate));
        pstm.setDate(2, Date.valueOf(toDate));
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return resultSet.getDouble("total");
        }

        return 0.0;
    }

    public int getTotalItemsBySupplier(String supplierName) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(
                "SELECT SUM(total_items) as total FROM grnsupply WHERE supplier_name = ?"
        );
        pstm.setString(1, supplierName);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt("total");
        }

        return 0;
    }

    private GrnSupply extractGrnSupplyFromResultSet(ResultSet resultSet) throws SQLException {
        GrnSupply grnSupply = new GrnSupply();

        grnSupply.setGrnsupplyId(resultSet.getInt("grnsupply_id"));
        grnSupply.setSupplierName(resultSet.getString("supplier_name"));
        grnSupply.setBillRefNo(resultSet.getString("bill_ref_no"));

        Date grnDate = resultSet.getDate("grn_date");
        if (grnDate != null) {
            grnSupply.setGrnDate(grnDate.toLocalDate());
        }

        grnSupply.setPaymentMethod(resultSet.getString("payment_method"));
        grnSupply.setCashAmount(resultSet.getDouble("cash_amount"));
        grnSupply.setCardAmount(resultSet.getDouble("card_amount"));
        grnSupply.setTotalItems(resultSet.getInt("total_items"));
        grnSupply.setTotalCost(resultSet.getDouble("total_cost"));

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            grnSupply.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        if (updatedAt != null) {
            grnSupply.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return grnSupply;
    }

    // Method to find by ID (if needed)
    public GrnSupply findById(int id) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement("SELECT * FROM grnsupply WHERE grnsupply_id = ?");
        pstm.setInt(1, id);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return extractGrnSupplyFromResultSet(resultSet);
        }

        return null;
    }

    // Method to delete by ID (if needed)
    public boolean deleteById(int id) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement("DELETE FROM grnsupply WHERE grnsupply_id = ?");
        pstm.setInt(1, id);
        return pstm.executeUpdate() > 0;
    }

    // Method to get summary statistics
    public Object[] getSummaryStatistics() throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "SELECT " +
                "COUNT(*) as total_grns, " +
                "SUM(total_items) as total_items, " +
                "SUM(total_cost) as total_cost, " +
                "SUM(cash_amount) as total_cash, " +
                "SUM(card_amount) as total_card " +
                "FROM grnsupply";

        PreparedStatement pstm = connection.prepareStatement(sql);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return new Object[] {
                    resultSet.getInt("total_grns"),
                    resultSet.getInt("total_items"),
                    resultSet.getDouble("total_cost"),
                    resultSet.getDouble("total_cash"),
                    resultSet.getDouble("total_card")
            };
        }

        return new Object[] {0, 0, 0.0, 0.0, 0.0};
    }

    // Method to get monthly summary
    public List<Object[]> getMonthlySummary(int year) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        String sql = "SELECT " +
                "MONTH(grn_date) as month, " +
                "COUNT(*) as total_grns, " +
                "SUM(total_items) as total_items, " +
                "SUM(total_cost) as total_cost " +
                "FROM grnsupply " +
                "WHERE YEAR(grn_date) = ? " +
                "GROUP BY MONTH(grn_date) " +
                "ORDER BY month";

        PreparedStatement pstm = connection.prepareStatement(sql);
        pstm.setInt(1, year);
        ResultSet resultSet = pstm.executeQuery();

        List<Object[]> monthlySummary = new ArrayList<>();
        while (resultSet.next()) {
            monthlySummary.add(new Object[] {
                    resultSet.getInt("month"),
                    resultSet.getInt("total_grns"),
                    resultSet.getInt("total_items"),
                    resultSet.getDouble("total_cost")
            });
        }

        return monthlySummary;
    }
}