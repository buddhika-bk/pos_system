package lk.webpoint.repo;

import lk.webpoint.entity.SupplierCredit;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SupplierCreditRepo {

    // Get all supplier credits
    public List<SupplierCredit> getAllSupplierCredits() throws SQLException, ClassNotFoundException {
        List<SupplierCredit> credits = new ArrayList<>();
        Connection connection = DBConnection.getInstance().getConnection();

        // Query to get supplier details and their latest GRN bill information
        String sql = "SELECT s.id AS supplier_id, s.Companyname, s.Contact, " +
                "MAX(g.grn_date) AS last_bill_date, " +
                "SUM(g.total_cost) AS total_amount, " +
                "SUM(g.cash_amount + g.card_amount) AS paid_amount, " +
                "SUM(g.total_cost) - SUM(g.cash_amount + g.card_amount) AS credit_balance, " +
                "g.payment_method " +
                "FROM supplier s " +
                "LEFT JOIN grnsupply g ON s.Companyname = g.supplier_name " +
                "GROUP BY s.id, s.Companyname, s.Contact, g.payment_method " +
                "HAVING credit_balance > 0 OR total_amount > 0 " +
                "ORDER BY s.Companyname";

        PreparedStatement pstm = connection.prepareStatement(sql);
        ResultSet resultSet = pstm.executeQuery();

        while (resultSet.next()) {
            SupplierCredit credit = new SupplierCredit();
            credit.setSupplierId(resultSet.getInt("supplier_id"));
            credit.setCompanyName(resultSet.getString("Companyname"));
            credit.setContact(resultSet.getString("Contact"));

            Date lastBillDate = resultSet.getDate("last_bill_date");
            if (lastBillDate != null) {
                credit.setLastBillDate(lastBillDate.toLocalDate());
            }

            credit.setAmount(resultSet.getDouble("total_amount"));
            credit.setPayAmount(resultSet.getDouble("paid_amount"));
            credit.setCreditBalance(resultSet.getDouble("credit_balance"));

            // Set status based on credit balance
            if (resultSet.getDouble("credit_balance") > 0) {
                credit.setStatus("Pending");
            } else {
                credit.setStatus("Complete");
            }

            credit.setPaymentMethod(resultSet.getString("payment_method"));
            credits.add(credit);
        }

        return credits;
    }

    // Get supplier credit by company name
    public SupplierCredit getSupplierCreditByCompanyName(String companyName) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT s.id AS supplier_id, s.Companyname, s.Contact, " +
                "MAX(g.grn_date) AS last_bill_date, " +
                "SUM(g.total_cost) AS total_amount, " +
                "SUM(g.cash_amount + g.card_amount) AS paid_amount, " +
                "SUM(g.total_cost) - SUM(g.cash_amount + g.card_amount) AS credit_balance, " +
                "g.payment_method " +
                "FROM supplier s " +
                "LEFT JOIN grnsupply g ON s.Companyname = g.supplier_name " +
                "WHERE s.Companyname = ? " +
                "GROUP BY s.id, s.Companyname, s.Contact, g.payment_method";

        PreparedStatement pstm = connection.prepareStatement(sql);
        pstm.setString(1, companyName);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            SupplierCredit credit = new SupplierCredit();
            credit.setSupplierId(resultSet.getInt("supplier_id"));
            credit.setCompanyName(resultSet.getString("Companyname"));
            credit.setContact(resultSet.getString("Contact"));

            Date lastBillDate = resultSet.getDate("last_bill_date");
            if (lastBillDate != null) {
                credit.setLastBillDate(lastBillDate.toLocalDate());
            }

            credit.setAmount(resultSet.getDouble("total_amount"));
            credit.setPayAmount(resultSet.getDouble("paid_amount"));
            credit.setCreditBalance(resultSet.getDouble("credit_balance"));

            if (resultSet.getDouble("credit_balance") > 0) {
                credit.setStatus("Pending");
            } else {
                credit.setStatus("Complete");
            }

            credit.setPaymentMethod(resultSet.getString("payment_method"));
            return credit;
        }

        return null;
    }

    // Update payment for a supplier
    public boolean updateSupplierPayment(String companyName, double paymentAmount, String paymentMethod)
            throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        // First, get the latest GRN for this supplier
        String getLatestGrnSql = "SELECT grnsupply_id, cash_amount, card_amount, total_cost " +
                "FROM grnsupply " +
                "WHERE supplier_name = ? " +
                "ORDER BY grn_date DESC " +
                "LIMIT 1";

        PreparedStatement getPstm = connection.prepareStatement(getLatestGrnSql);
        getPstm.setString(1, companyName);
        ResultSet rs = getPstm.executeQuery();

        if (rs.next()) {
            int grnId = rs.getInt("grnsupply_id");
            double cashAmount = rs.getDouble("cash_amount");
            double cardAmount = rs.getDouble("card_amount");
            double totalCost = rs.getDouble("total_cost");

            // Update cash or card amount based on payment method
            String updateSql;
            if ("Cash".equalsIgnoreCase(paymentMethod)) {
                cashAmount += paymentAmount;
                updateSql = "UPDATE grnsupply SET cash_amount = ? WHERE grnsupply_id = ?";
            } else {
                cardAmount += paymentAmount;
                updateSql = "UPDATE grnsupply SET card_amount = ? WHERE grnsupply_id = ?";
            }

            PreparedStatement updatePstm = connection.prepareStatement(updateSql);
            updatePstm.setDouble(1, (paymentMethod.equalsIgnoreCase("Cash") ? cashAmount : cardAmount));
            updatePstm.setInt(2, grnId);

            return updatePstm.executeUpdate() > 0;
        }

        return false;
    }

    // Search suppliers by name
    public List<SupplierCredit> searchSuppliersByName(String keyword) throws SQLException, ClassNotFoundException {
        List<SupplierCredit> credits = new ArrayList<>();
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT s.id AS supplier_id, s.Companyname, s.Contact, " +
                "MAX(g.grn_date) AS last_bill_date, " +
                "SUM(g.total_cost) AS total_amount, " +
                "SUM(g.cash_amount + g.card_amount) AS paid_amount, " +
                "SUM(g.total_cost) - SUM(g.cash_amount + g.card_amount) AS credit_balance, " +
                "g.payment_method " +
                "FROM supplier s " +
                "LEFT JOIN grnsupply g ON s.Companyname = g.supplier_name " +
                "WHERE s.Companyname LIKE ? " +
                "GROUP BY s.id, s.Companyname, s.Contact, g.payment_method " +
                "HAVING credit_balance > 0 OR total_amount > 0 " +
                "ORDER BY s.Companyname";

        PreparedStatement pstm = connection.prepareStatement(sql);
        pstm.setString(1, "%" + keyword + "%");
        ResultSet resultSet = pstm.executeQuery();

        while (resultSet.next()) {
            SupplierCredit credit = new SupplierCredit();
            credit.setSupplierId(resultSet.getInt("supplier_id"));
            credit.setCompanyName(resultSet.getString("Companyname"));
            credit.setContact(resultSet.getString("Contact"));

            Date lastBillDate = resultSet.getDate("last_bill_date");
            if (lastBillDate != null) {
                credit.setLastBillDate(lastBillDate.toLocalDate());
            }

            credit.setAmount(resultSet.getDouble("total_amount"));
            credit.setPayAmount(resultSet.getDouble("paid_amount"));
            credit.setCreditBalance(resultSet.getDouble("credit_balance"));

            if (resultSet.getDouble("credit_balance") > 0) {
                credit.setStatus("Pending");
            } else {
                credit.setStatus("Complete");
            }

            credit.setPaymentMethod(resultSet.getString("payment_method"));
            credits.add(credit);
        }

        return credits;
    }

    // Get total credit balance for all suppliers
    public double getTotalCreditBalance() throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT SUM(g.total_cost) - SUM(g.cash_amount + g.card_amount) AS total_credit " +
                "FROM grnsupply g " +
                "WHERE (g.total_cost - (g.cash_amount + g.card_amount)) > 0";

        PreparedStatement pstm = connection.prepareStatement(sql);
        ResultSet resultSet = pstm.executeQuery();

        if (resultSet.next()) {
            return resultSet.getDouble("total_credit");
        }

        return 0.0;
    }
}