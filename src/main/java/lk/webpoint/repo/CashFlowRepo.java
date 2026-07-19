package lk.webpoint.repo;

import lk.webpoint.entity.CashFlow;
import lk.webpoint.util.DBConnection;  // Fixed import path

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class CashFlowRepo {

    // Get the latest cash balance
    public BigDecimal getLatestCashBalance() {
        String sql = "SELECT cash_balance FROM cash_flow ORDER BY date_time DESC LIMIT 1";

        try {
            Connection connection = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = connection.prepareStatement(sql);
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getBigDecimal("cash_balance");
            }

            // Close resources
            resultSet.close();
            pstm.close();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        // Return 0 if no records found
        return BigDecimal.ZERO;
    }

    // Save cash flow entry
    public boolean saveCashFlow(CashFlow cashFlow) {
        String sql = "INSERT INTO cash_flow (billid, date_time, cashflow_status, totalprice, cash_balance) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection connection = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, cashFlow.getBillid());
            pstm.setTimestamp(2, Timestamp.valueOf(cashFlow.getDateTime()));
            pstm.setString(3, cashFlow.getCashflowStatus());
            pstm.setBigDecimal(4, cashFlow.getTotalprice());
            pstm.setBigDecimal(5, cashFlow.getCashBalance());

            boolean result = pstm.executeUpdate() > 0;

            // Close resources
            pstm.close();

            return result;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Generate bill ID based on date
    public String generateBillId() {
        String sql = "SELECT CONCAT(DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(COALESCE(MAX(SUBSTRING(billid, 9)), '0') + 1, 4, '0')) as next_billid " +
                "FROM cash_flow WHERE billid LIKE CONCAT(DATE_FORMAT(NOW(), '%Y%m%d'), '%')";

        try {
            Connection connection = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = connection.prepareStatement(sql);
            ResultSet resultSet = pstm.executeQuery();

            String billId = null;
            if (resultSet.next()) {
                billId = resultSet.getString("next_billid");
            }

            // Close resources
            resultSet.close();
            pstm.close();

            if (billId != null) {
                return billId;
            } else {
                // First bill of the day
                return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + "0001";
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            // Fallback
            return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + "0001";
        }
    }

    // Get total inflow for today
    public BigDecimal getTodayTotalInflow() {
        String sql = "SELECT SUM(totalprice) as total_inflow FROM cash_flow " +
                "WHERE DATE(date_time) = CURDATE() AND cashflow_status = 'IN'";

        try {
            Connection connection = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = connection.prepareStatement(sql);
            ResultSet resultSet = pstm.executeQuery();

            BigDecimal totalInflow = BigDecimal.ZERO;
            if (resultSet.next()) {
                totalInflow = resultSet.getBigDecimal("total_inflow");
                if (totalInflow == null) {
                    totalInflow = BigDecimal.ZERO;
                }
            }

            // Close resources
            resultSet.close();
            pstm.close();

            return totalInflow;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }
}