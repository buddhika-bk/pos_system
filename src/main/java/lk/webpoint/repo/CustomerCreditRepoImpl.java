package lk.webpoint.repo;

import lk.webpoint.dto.CustomerCreditDTO;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerCreditRepoImpl implements CustomerCreditRepo {

    @Override
    public List<CustomerCreditDTO> getAllCustomerCredits() {
        List<CustomerCreditDTO> customerCredits = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.nic, c.contact, " +
                "MAX(cb.creditbill_date) as last_bill_date, " +
                "COALESCE(SUM(cb.creditnet_price), 0) as total_credit, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'DASHBOARD') as dashboard_payments, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'CREDIT_PAGE') as creditpage_payments, " +
                "COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id) as credit_balance, " +
                "CASE WHEN (COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id)) = 0 " +
                "THEN 'Completed' ELSE 'Pending' END as status " +
                "FROM customer c " +
                "LEFT JOIN creditbill cb ON c.name = cb.creditcustomer_name " +
                "GROUP BY c.id, c.name, c.nic, c.contact " +
                "HAVING COALESCE(SUM(cb.creditnet_price), 0) > 0 " +
                "ORDER BY c.id";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                CustomerCreditDTO dto = new CustomerCreditDTO();
                dto.setCusid(rs.getInt("id"));
                dto.setCusname(rs.getString("name"));
                dto.setCusnic(rs.getString("nic"));
                dto.setCuscontact(rs.getString("contact"));

                // Last bill date
                Date lastBillDate = rs.getDate("last_bill_date");
                dto.setLastbilldate(lastBillDate != null ? lastBillDate.toLocalDate() : null);

                // Credit value (total credit)
                dto.setCreditvalue(rs.getDouble("total_credit"));

                // Credit balance (calculated)
                double creditBalance = rs.getDouble("credit_balance");
                dto.setCreditbalance(Math.max(0, creditBalance)); // Ensure non-negative

                // Pay bill amount (sum of both payment sources)
                double dashboardPayments = rs.getDouble("dashboard_payments");
                double creditpagePayments = rs.getDouble("creditpage_payments");
                dto.setPaybillamount(dashboardPayments + creditpagePayments);

                // Status
                dto.setStatus(rs.getString("status"));

                customerCredits.add(dto);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load customer credits: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return customerCredits;
    }

    @Override
    public List<CustomerCreditDTO> getCustomerCreditByNic(String nic) {
        List<CustomerCreditDTO> customerCredits = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.nic, c.contact, " +
                "MAX(cb.creditbill_date) as last_bill_date, " +
                "COALESCE(SUM(cb.creditnet_price), 0) as total_credit, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'DASHBOARD') as dashboard_payments, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'CREDIT_PAGE') as creditpage_payments, " +
                "COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id) as credit_balance, " +
                "CASE WHEN (COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id)) = 0 " +
                "THEN 'Completed' ELSE 'Pending' END as status " +
                "FROM customer c " +
                "LEFT JOIN creditbill cb ON c.name = cb.creditcustomer_name " +
                "WHERE c.nic LIKE ? " +
                "GROUP BY c.id, c.name, c.nic, c.contact " +
                "HAVING COALESCE(SUM(cb.creditnet_price), 0) > 0 " +
                "ORDER BY c.id";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + nic + "%");
            rs = stmt.executeQuery();

            while (rs.next()) {
                CustomerCreditDTO dto = new CustomerCreditDTO();
                dto.setCusid(rs.getInt("id"));
                dto.setCusname(rs.getString("name"));
                dto.setCusnic(rs.getString("nic"));
                dto.setCuscontact(rs.getString("contact"));

                Date lastBillDate = rs.getDate("last_bill_date");
                dto.setLastbilldate(lastBillDate != null ? lastBillDate.toLocalDate() : null);

                dto.setCreditvalue(rs.getDouble("total_credit"));

                double creditBalance = rs.getDouble("credit_balance");
                dto.setCreditbalance(Math.max(0, creditBalance));

                double dashboardPayments = rs.getDouble("dashboard_payments");
                double creditpagePayments = rs.getDouble("creditpage_payments");
                dto.setPaybillamount(dashboardPayments + creditpagePayments);

                dto.setStatus(rs.getString("status"));

                customerCredits.add(dto);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to search customer credits: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return customerCredits;
    }

    @Override
    public boolean recordDashboardPayment(int customerId, double amount, String billId) {
        String sql = "INSERT INTO customer_payments (customer_id, payment_date, payment_amount, payment_source, bill_id) " +
                "VALUES (?, ?, ?, 'DASHBOARD', ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            stmt.setDouble(3, amount);
            stmt.setString(4, billId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to record dashboard payment: " + e.getMessage(), e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    @Override
    public boolean recordCreditPagePayment(int customerId, double amount) {
        String sql = "INSERT INTO customer_payments (customer_id, payment_date, payment_amount, payment_source) " +
                "VALUES (?, ?, ?, 'CREDIT_PAGE')";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            stmt.setDouble(3, amount);

            return stmt.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to record credit page payment: " + e.getMessage(), e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    @Override
    public double getTotalPaidFromDashboard(int customerId) {
        String sql = "SELECT COALESCE(SUM(payment_amount), 0) as total_dashboard_payments " +
                "FROM customer_payments " +
                "WHERE customer_id = ? AND payment_source = 'DASHBOARD'";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_dashboard_payments");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get dashboard payments: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return 0.0;
    }

    @Override
    public double getTotalPaidFromCreditPage(int customerId) {
        String sql = "SELECT COALESCE(SUM(payment_amount), 0) as total_creditpage_payments " +
                "FROM customer_payments " +
                "WHERE customer_id = ? AND payment_source = 'CREDIT_PAGE'";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_creditpage_payments");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get credit page payments: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return 0.0;
    }

    @Override
    public double getTotalPaidAmountByCustomerId(int customerId) {
        String sql = "SELECT COALESCE(SUM(payment_amount), 0) as total_payments " +
                "FROM customer_payments " +
                "WHERE customer_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_payments");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total paid amount: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return 0.0;
    }

    @Override
    public double getTotalCreditValueByCustomerId(int customerId) {
        String sql = "SELECT COALESCE(SUM(cb.creditnet_price), 0) as total_credit " +
                "FROM creditbill cb " +
                "JOIN customer c ON c.name = cb.creditcustomer_name " +
                "WHERE c.id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_credit");
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get total credit value: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return 0.0;
    }

    @Override
    public boolean updateCreditBalance(int customerId, double paymentAmount) {
        // Get customer name first
        String customerName = getCustomerNameById(customerId);
        if (customerName == null) {
            return false;
        }

        // Update the creditbalance in creditbill table
        // Pay oldest bills first (FIFO method)
        String sql = "UPDATE creditbill SET creditbalance = GREATEST(0, creditbalance - ?) " +
                "WHERE creditcustomer_name = ? AND creditbalance > 0 " +
                "ORDER BY creditbill_date ASC " +
                "LIMIT 1";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, paymentAmount);
            stmt.setString(2, customerName);

            int rowsAffected = stmt.executeUpdate();
            conn.commit();

            return rowsAffected > 0;
        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Failed to update credit balance: " + e.getMessage(), e);
        } finally {
            closeResources(null, stmt, conn);
        }
    }

    private String getCustomerNameById(int customerId) {
        String sql = "SELECT name FROM customer WHERE id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeResources(rs, stmt, conn);
        }

        return null;
    }

    @Override
    public List<CustomerCreditDTO> getCustomerCreditByContact(String contact) {
        List<CustomerCreditDTO> customerCredits = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.nic, c.contact, " +
                "MAX(cb.creditbill_date) as last_bill_date, " +
                "COALESCE(SUM(cb.creditnet_price), 0) as total_credit, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'DASHBOARD') as dashboard_payments, " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id AND payment_source = 'CREDIT_PAGE') as creditpage_payments, " +
                "COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id) as credit_balance, " +
                "CASE WHEN (COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = c.id)) = 0 " +
                "THEN 'Completed' ELSE 'Pending' END as status " +
                "FROM customer c " +
                "LEFT JOIN creditbill cb ON c.name = cb.creditcustomer_name " +
                "WHERE c.contact LIKE ? " +
                "GROUP BY c.id, c.name, c.nic, c.contact " +
                "HAVING COALESCE(SUM(cb.creditnet_price), 0) > 0 " +
                "ORDER BY c.id";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + contact + "%");
            rs = stmt.executeQuery();

            while (rs.next()) {
                CustomerCreditDTO dto = new CustomerCreditDTO();
                dto.setCusid(rs.getInt("id"));
                dto.setCusname(rs.getString("name"));
                dto.setCusnic(rs.getString("nic"));
                dto.setCuscontact(rs.getString("contact"));

                Date lastBillDate = rs.getDate("last_bill_date");
                dto.setLastbilldate(lastBillDate != null ? lastBillDate.toLocalDate() : null);

                dto.setCreditvalue(rs.getDouble("total_credit"));

                double creditBalance = rs.getDouble("credit_balance");
                dto.setCreditbalance(Math.max(0, creditBalance));

                double dashboardPayments = rs.getDouble("dashboard_payments");
                double creditpagePayments = rs.getDouble("creditpage_payments");
                dto.setPaybillamount(dashboardPayments + creditpagePayments);

                dto.setStatus(rs.getString("status"));

                customerCredits.add(dto);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to search customer credits by contact: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return customerCredits;
    }

    @Override
    public double getCustomerTotalCreditBalance(int customerId) {
        String sql = "SELECT COALESCE(SUM(cb.creditnet_price), 0) - " +
                "(SELECT COALESCE(SUM(payment_amount), 0) FROM customer_payments WHERE customer_id = ?) as total_balance " +
                "FROM creditbill cb " +
                "JOIN customer c ON c.name = cb.creditcustomer_name " +
                "WHERE c.id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getInstance().getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            stmt.setInt(2, customerId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("total_balance");
                return Math.max(0, balance);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to get customer credit balance: " + e.getMessage(), e);
        } finally {
            closeResources(rs, stmt, conn);
        }

        return 0.0;
    }

    // Helper method to close database resources
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing database resources: " + e.getMessage());
        }
    }
}