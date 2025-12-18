package lk.webpoint.repo;

import lk.webpoint.entity.Creditbill;
import lk.webpoint.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreditbillRepoImpl implements CreditbillRepo {
    @Override
    public void save(Creditbill creditbill) {
        String sql = "INSERT INTO creditbill (creditcustomer_name, creditbill_date, credititem_quantity, " +
                "credittotal_price, creditnet_price, creditpayment_method) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getInstance().getConnection();

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, creditbill.getCreditcustomerName());
                stmt.setDate(2, Date.valueOf(creditbill.getCreditbillDate()));
                stmt.setInt(3, creditbill.getCredititemQuantity());
                stmt.setDouble(4, creditbill.getCredittotalPrice());
                stmt.setDouble(5, creditbill.getCreditnetPrice());
                stmt.setString(6, creditbill.getCreditpaymentMethod());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Creating credit bill failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        creditbill.setCreditbillId(generatedKeys.getInt(1));
                    } else {
                        throw new SQLException("Creating credit bill failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to save credit bill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Creditbill> findAll() {
        String sql = "SELECT * FROM creditbill";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Creditbill creditbill = new Creditbill();
                creditbill.setCreditbillId(rs.getInt("creditbill_id")); // Make sure this column exists
                creditbill.setCreditcustomerName(rs.getString("creditcustomer_name"));
                creditbill.setCreditbillDate(rs.getDate("creditbill_date").toLocalDate());
                creditbill.setCredititemQuantity(rs.getInt("credititem_quantity"));
                creditbill.setCredittotalPrice(rs.getDouble("credittotal_price"));
                creditbill.setCreditnetPrice(rs.getDouble("creditnet_price"));
                creditbill.setCreditpaymentMethod(rs.getString("creditpayment_method"));

                creditbills.add(creditbill);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch credit bills: " + e.getMessage(), e);
        }

        return creditbills;
    }

    // In CreditbillRepoImpl.java
    @Override
    public List<Creditbill> findByDate(LocalDate date) {
        String sql = "SELECT * FROM creditbill WHERE creditbill_date = ?";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Creditbill creditbill = new Creditbill();
                creditbill.setCreditbillId(rs.getInt("creditbill_id"));
                creditbill.setCreditcustomerName(rs.getString("creditcustomer_name"));
                creditbill.setCreditbillDate(rs.getDate("creditbill_date").toLocalDate());
                creditbill.setCredititemQuantity(rs.getInt("credititem_quantity"));
                creditbill.setCredittotalPrice(rs.getDouble("credittotal_price"));
                creditbill.setCreditnetPrice(rs.getDouble("creditnet_price"));
                creditbill.setCreditpaymentMethod(rs.getString("creditpayment_method"));

                creditbills.add(creditbill);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch credit bills by date: " + e.getMessage(), e);
        }

        return creditbills;
    }

    @Override
    public List<Creditbill> findByDateRange(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT * FROM creditbill WHERE creditbill_date BETWEEN ? AND ?";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Creditbill creditbill = new Creditbill();
                creditbill.setCreditbillId(rs.getInt("creditbill_id"));
                creditbill.setCreditcustomerName(rs.getString("creditcustomer_name"));
                creditbill.setCreditbillDate(rs.getDate("creditbill_date").toLocalDate());
                creditbill.setCredititemQuantity(rs.getInt("credititem_quantity"));
                creditbill.setCredittotalPrice(rs.getDouble("credittotal_price"));
                creditbill.setCreditnetPrice(rs.getDouble("creditnet_price"));
                creditbill.setCreditpaymentMethod(rs.getString("creditpayment_method"));

                creditbills.add(creditbill);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch credit bills by date range: " + e.getMessage(), e);
        }

        return creditbills;
    }

}