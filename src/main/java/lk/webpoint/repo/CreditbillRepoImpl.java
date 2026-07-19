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
                "credittotal_price, creditnet_price, creditpayment_method, creditbalance) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getInstance().getConnection();

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, creditbill.getCreditcustomerName());
                stmt.setDate(2, Date.valueOf(creditbill.getCreditbillDate()));
                stmt.setInt(3, creditbill.getCredititemQuantity());
                stmt.setDouble(4, creditbill.getCredittotalPrice());
                stmt.setDouble(5, creditbill.getCreditnetPrice());
                stmt.setString(6, creditbill.getCreditpaymentMethod());

                // Calculate and set credit balance
                double creditBalance = creditbill.getCredittotalPrice() - creditbill.getCreditnetPrice();
                stmt.setDouble(7, creditBalance);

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
        String sql = "SELECT * FROM creditbill ORDER BY creditbill_date DESC";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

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
            throw new RuntimeException("Failed to fetch credit bills: " + e.getMessage(), e);
        }

        return creditbills;
    }

    @Override
    public List<Creditbill> findByDate(LocalDate date) {
        String sql = "SELECT * FROM creditbill WHERE creditbill_date = ? ORDER BY creditbill_id DESC";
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
        String sql = "SELECT * FROM creditbill WHERE creditbill_date BETWEEN ? AND ? ORDER BY creditbill_date DESC";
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

    @Override
    public List<Creditbill> findByCustomerName(String customerName) {
        String sql = "SELECT * FROM creditbill WHERE creditcustomer_name = ? ORDER BY creditbill_date DESC";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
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
            throw new RuntimeException("Failed to fetch credit bills by customer name: " + e.getMessage(), e);
        }

        return creditbills;
    }

    @Override
    public double getTotalCreditByCustomer(String customerName) {
        String sql = "SELECT SUM(creditnet_price) as total_credit FROM creditbill WHERE creditcustomer_name = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_credit");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total credit by customer: " + e.getMessage(), e);
        }

        return 0.0;
    }

    @Override
    public double getTotalCreditBalanceByCustomer(String customerName) {
        String sql = "SELECT SUM(creditbalance) as total_balance FROM creditbill WHERE creditcustomer_name = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_balance");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total credit balance by customer: " + e.getMessage(), e);
        }

        return 0.0;
    }

    @Override
    public LocalDate getLastBillDateByCustomer(String customerName) {
        String sql = "SELECT MAX(creditbill_date) as last_bill_date FROM creditbill WHERE creditcustomer_name = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next() && rs.getDate("last_bill_date") != null) {
                return rs.getDate("last_bill_date").toLocalDate();
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get last bill date by customer: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public boolean updateCreditBalance(int billId, double newBalance) {
        String sql = "UPDATE creditbill SET creditbalance = ? WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, newBalance);
            stmt.setInt(2, billId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to update credit balance: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Creditbill> findPendingBillsByCustomer(String customerName) {
        String sql = "SELECT * FROM creditbill WHERE creditcustomer_name = ? AND creditbalance > 0 ORDER BY creditbill_date ASC";
        List<Creditbill> creditbills = new ArrayList<>();

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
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
            throw new RuntimeException("Failed to fetch pending credit bills by customer: " + e.getMessage(), e);
        }

        return creditbills;
    }

    @Override
    public boolean markBillAsPaid(int billId) {
        String sql = "UPDATE creditbill SET creditbalance = 0 WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, billId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to mark bill as paid: " + e.getMessage(), e);
        }
    }

    @Override
    public double getTotalNetPriceByCustomerAndDate(String customerName, LocalDate date) {
        String sql = "SELECT SUM(creditnet_price) as total_net_price FROM creditbill WHERE creditcustomer_name = ? AND creditbill_date = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_net_price");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total net price by customer and date: " + e.getMessage(), e);
        }

        return 0.0;
    }

    @Override
    public double getTotalNetPriceByCustomerAndDateRange(String customerName, LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT SUM(creditnet_price) as total_net_price FROM creditbill WHERE creditcustomer_name = ? AND creditbill_date BETWEEN ? AND ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, customerName);
            stmt.setDate(2, Date.valueOf(fromDate));
            stmt.setDate(3, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_net_price");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total net price by customer and date range: " + e.getMessage(), e);
        }

        return 0.0;
    }

    @Override
    public Creditbill findByIdWithBalance(int billId) {
        String sql = "SELECT * FROM creditbill WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Creditbill creditbill = new Creditbill();
                creditbill.setCreditbillId(rs.getInt("creditbill_id"));
                creditbill.setCreditcustomerName(rs.getString("creditcustomer_name"));
                creditbill.setCreditbillDate(rs.getDate("creditbill_date").toLocalDate());
                creditbill.setCredititemQuantity(rs.getInt("credititem_quantity"));
                creditbill.setCredittotalPrice(rs.getDouble("credittotal_price"));
                creditbill.setCreditnetPrice(rs.getDouble("creditnet_price"));
                creditbill.setCreditpaymentMethod(rs.getString("creditpayment_method"));

                return creditbill;
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to fetch credit bill by ID: " + e.getMessage(), e);
        }

        return null;
    }

    @Override
    public boolean deleteById(int billId) {
        String sql = "DELETE FROM creditbill WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, billId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to delete credit bill: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Creditbill creditbill) {
        String sql = "UPDATE creditbill SET creditcustomer_name = ?, creditbill_date = ?, credititem_quantity = ?, " +
                "credittotal_price = ?, creditnet_price = ?, creditpayment_method = ?, creditbalance = ? " +
                "WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, creditbill.getCreditcustomerName());
            stmt.setDate(2, Date.valueOf(creditbill.getCreditbillDate()));
            stmt.setInt(3, creditbill.getCredititemQuantity());
            stmt.setDouble(4, creditbill.getCredittotalPrice());
            stmt.setDouble(5, creditbill.getCreditnetPrice());
            stmt.setString(6, creditbill.getCreditpaymentMethod());

            // Calculate and set credit balance
            double creditBalance = creditbill.getCredittotalPrice() - creditbill.getCreditnetPrice();
            stmt.setDouble(7, creditBalance);

            stmt.setInt(8, creditbill.getCreditbillId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to update credit bill: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateCreditBalanceForCustomer(int customerId, double paymentAmount) {
        // First, get the customer name from customer ID
        String customerName = getCustomerNameById(customerId);
        if (customerName == null) {
            return false;
        }

        // Get all pending bills for this customer
        List<Creditbill> pendingBills = findPendingBillsByCustomer(customerName);

        if (pendingBills.isEmpty()) {
            return false;
        }

        // Apply payment to the oldest pending bill first
        double remainingPayment = paymentAmount;
        boolean updated = false;

        for (Creditbill bill : pendingBills) {
            if (remainingPayment <= 0) {
                break;
            }

            double currentBalance = getCreditBalance(bill.getCreditbillId());

            if (currentBalance > 0) {
                double paymentToApply = Math.min(currentBalance, remainingPayment);
                double newBalance = currentBalance - paymentToApply;

                // Update the bill balance
                String sql = "UPDATE creditbill SET creditbalance = ? WHERE creditbill_id = ?";
                try {
                    Connection conn = DBConnection.getInstance().getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setDouble(1, newBalance);
                    stmt.setInt(2, bill.getCreditbillId());
                    stmt.executeUpdate();

                    remainingPayment -= paymentToApply;
                    updated = true;

                    System.out.println("Applied " + paymentToApply + " to bill ID: " + bill.getCreditbillId() +
                            ", New balance: " + newBalance);

                } catch (SQLException | ClassNotFoundException e) {
                    throw new RuntimeException("Failed to update credit balance for bill: " + e.getMessage(), e);
                }
            }
        }

        return updated;
    }

    // Helper method to get customer name by ID
    private String getCustomerNameById(int customerId) {
        String sql = "SELECT name FROM customer WHERE id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get customer name: " + e.getMessage(), e);
        }

        return null;
    }

    // Helper method to get current credit balance for a bill
    private double getCreditBalance(int billId) {
        String sql = "SELECT creditbalance FROM creditbill WHERE creditbill_id = ?";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, billId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("creditbalance");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get credit balance: " + e.getMessage(), e);
        }

        return 0.0;
    }
}