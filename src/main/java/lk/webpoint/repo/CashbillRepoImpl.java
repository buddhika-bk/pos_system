package lk.webpoint.repo;

import lk.webpoint.entity.Cashbill;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CashbillRepoImpl implements CashbillRepo {
    @Override
    public void save(Cashbill cashbill) {
        String sql = "INSERT INTO cashbill (bill_date, item_quantity, total_price, net_price, payment_method) " +
                "VALUES (?, ?, ?, ?, ?)";

        try {
            // Use your existing DBConnection
            Connection conn = DBConnection.getInstance().getConnection();

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setDate(1, Date.valueOf(cashbill.getBillDate()));
                stmt.setInt(2, cashbill.getItemQuantity());
                stmt.setDouble(3, cashbill.getTotalPrice());
                stmt.setDouble(4, cashbill.getNetPrice());
                stmt.setString(5, cashbill.getPaymentMethod());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Creating cash bill failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        cashbill.setBillId(generatedKeys.getInt(1));
                    } else {
                        throw new SQLException("Creating cash bill failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to save cash bill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cashbill> findAll() {
        String sql = "SELECT * FROM cashbill";
        List<Cashbill> cashbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Cashbill cashbill = new Cashbill();
                cashbill.setBillId(rs.getInt("bill_id"));
                cashbill.setBillDate(rs.getDate("bill_date").toLocalDate());
                cashbill.setItemQuantity(rs.getInt("item_quantity"));
                cashbill.setTotalPrice(rs.getDouble("total_price"));
                cashbill.setNetPrice(rs.getDouble("net_price"));
                cashbill.setPaymentMethod(rs.getString("payment_method"));

                cashbills.add(cashbill);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch cash bills: " + e.getMessage(), e);
        }

        return cashbills;
    }

    // Add this method to your CashbillRepoImpl class
    @Override
    public List<Cashbill> findByDateRange(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT * FROM cashbill WHERE bill_date BETWEEN ? AND ? ORDER BY bill_date";
        List<Cashbill> cashbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Cashbill cashbill = new Cashbill();
                cashbill.setBillId(rs.getInt("bill_id"));
                cashbill.setBillDate(rs.getDate("bill_date").toLocalDate());
                cashbill.setItemQuantity(rs.getInt("item_quantity"));
                cashbill.setTotalPrice(rs.getDouble("total_price"));
                cashbill.setNetPrice(rs.getDouble("net_price"));
                cashbill.setPaymentMethod(rs.getString("payment_method"));

                cashbills.add(cashbill);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch cash bills by date range: " + e.getMessage(), e);
        }

        return cashbills;
    }

}