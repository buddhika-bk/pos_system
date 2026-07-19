// File name: BillMasterRepo.java
package lk.webpoint.repo;

import lk.webpoint.entity.BillMaster;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BillMasterRepo {
    public boolean saveBillMaster(BillMaster billMaster) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO bill_master (bill_id, bill_date, bill_time, customer_name, " +
                "user_name, item_quantity, total_price, discount_price, exchange, " +
                "net_price, payment_method, card_amount, cash_balance) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billMaster.getBillId());
            pstm.setDate(2, java.sql.Date.valueOf(billMaster.getBillDate()));
            pstm.setTime(3, java.sql.Time.valueOf(billMaster.getBillTime()));
            pstm.setString(4, billMaster.getCustomerName());
            pstm.setString(5, billMaster.getUserName());
            pstm.setInt(6, billMaster.getItemQuantity());
            pstm.setDouble(7, billMaster.getTotalPrice());
            pstm.setDouble(8, billMaster.getDiscountPrice());
            pstm.setDouble(9, billMaster.getExchange());
            pstm.setDouble(10, billMaster.getNetPrice());
            pstm.setString(11, billMaster.getPaymentMethod());
            pstm.setDouble(12, billMaster.getCardAmount());
            pstm.setDouble(13, billMaster.getCashBalance());

            return pstm.executeUpdate() > 0;
        }
    }

    public List<BillMaster> getAllBillMasters() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM bill_master ORDER BY bill_date DESC, bill_time DESC";
        List<BillMaster> billMasterList = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                BillMaster billMaster = new BillMaster();
                billMaster.setBillId(resultSet.getString("bill_id"));
                billMaster.setBillDate(resultSet.getDate("bill_date").toLocalDate());
                billMaster.setBillTime(resultSet.getTime("bill_time").toLocalTime());
                billMaster.setCustomerName(resultSet.getString("customer_name"));
                billMaster.setUserName(resultSet.getString("user_name"));
                billMaster.setItemQuantity(resultSet.getInt("item_quantity"));
                billMaster.setTotalPrice(resultSet.getDouble("total_price"));
                billMaster.setDiscountPrice(resultSet.getDouble("discount_price"));
                billMaster.setExchange(resultSet.getDouble("exchange"));
                billMaster.setNetPrice(resultSet.getDouble("net_price"));
                billMaster.setPaymentMethod(resultSet.getString("payment_method"));
                billMaster.setCardAmount(resultSet.getDouble("card_amount"));
                billMaster.setCashBalance(resultSet.getDouble("cash_balance"));

                billMasterList.add(billMaster);
            }
        }
        return billMasterList;
    }

    // Add these methods to BillMasterRepo.java

    // Get total income by date range
    public double getTotalIncomeByDateRange(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(net_price) as total_income FROM bill_master WHERE bill_date BETWEEN ? AND ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, java.sql.Date.valueOf(fromDate));
            pstm.setDate(2, java.sql.Date.valueOf(toDate));
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("total_income");
            }
            return 0.0;
        }
    }

    // Get income by payment method
    public double getIncomeByPaymentMethod(String paymentMethod, LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(net_price) as total_income FROM bill_master WHERE payment_method = ? AND bill_date BETWEEN ? AND ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, paymentMethod);
            pstm.setDate(2, java.sql.Date.valueOf(fromDate));
            pstm.setDate(3, java.sql.Date.valueOf(toDate));
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("total_income");
            }
            return 0.0;
        }
    }

    // Get all payment methods with amounts
    public java.util.Map<String, Double> getPaymentMethodBreakdown(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT payment_method, SUM(net_price) as total_amount FROM bill_master " +
                "WHERE bill_date BETWEEN ? AND ? GROUP BY payment_method ORDER BY total_amount DESC";

        java.util.Map<String, Double> breakdown = new java.util.HashMap<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, java.sql.Date.valueOf(fromDate));
            pstm.setDate(2, java.sql.Date.valueOf(toDate));
            ResultSet resultSet = pstm.executeQuery();

            while (resultSet.next()) {
                breakdown.put(
                        resultSet.getString("payment_method"),
                        resultSet.getDouble("total_amount")
                );
            }
        }
        return breakdown;
    }

    public BillMaster getBillMasterById(String billId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM bill_master WHERE bill_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, billId);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                BillMaster billMaster = new BillMaster();
                billMaster.setBillId(resultSet.getString("bill_id"));
                billMaster.setBillDate(resultSet.getDate("bill_date").toLocalDate());
                billMaster.setBillTime(resultSet.getTime("bill_time").toLocalTime());
                billMaster.setCustomerName(resultSet.getString("customer_name"));
                billMaster.setUserName(resultSet.getString("user_name"));
                billMaster.setItemQuantity(resultSet.getInt("item_quantity"));
                billMaster.setTotalPrice(resultSet.getDouble("total_price"));
                billMaster.setDiscountPrice(resultSet.getDouble("discount_price"));
                billMaster.setExchange(resultSet.getDouble("exchange"));
                billMaster.setNetPrice(resultSet.getDouble("net_price"));
                billMaster.setPaymentMethod(resultSet.getString("payment_method"));
                billMaster.setCardAmount(resultSet.getDouble("card_amount"));
                billMaster.setCashBalance(resultSet.getDouble("cash_balance"));

                return billMaster;
            }
        }
        return null;
    }
}