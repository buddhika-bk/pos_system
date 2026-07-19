package lk.webpoint.repo;

import lk.webpoint.dto.ExpireItemDTO;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpireItemRepo {

    public List<ExpireItemDTO> getExpireItems() throws SQLException, ClassNotFoundException {
        List<ExpireItemDTO> expireItems = new ArrayList<>();

        System.out.println("Executing getExpireItems query...");

        // Query to find items that are expiring within 5 days OR already expired
        String sql = "SELECT " +
                "    itemcode, " +
                "    itemname, " +
                "    quantity, " +
                "    buying_cost, " +
                "    supplier, " +
                "    total_cost, " +
                "    expiredate, " +
                "    CASE " +
                "        WHEN expiredate < CURRENT_DATE THEN 'EXPIRED' " +
                "        WHEN expiredate BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY) THEN 'NEAR EXPIRE' " +
                "    END as status " +
                "FROM grn " +
                "WHERE expiredate IS NOT NULL " +
                "    AND (expiredate < CURRENT_DATE " +
                "         OR expiredate BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY)) " +
                "ORDER BY expiredate ASC, itemname ASC";

        System.out.println("SQL Query: " + sql);

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Query executed successfully");

            while (rs.next()) {
                String itemCode = rs.getString("itemcode");
                String itemName = rs.getString("itemname");
                int quantity = rs.getInt("quantity");
                double buyingCost = rs.getDouble("buying_cost");
                String supplier = rs.getString("supplier");
                double totalCost = rs.getDouble("total_cost");
                Date expireDate = rs.getDate("expiredate");
                String status = rs.getString("status");

                System.out.println("Found item: " + itemName + ", Status: " + status + ", Expire Date: " + expireDate);

                ExpireItemDTO dto = new ExpireItemDTO(
                        itemCode,
                        itemName,
                        quantity,
                        buyingCost,
                        supplier,
                        totalCost,
                        expireDate != null ? expireDate.toLocalDate() : null,
                        status
                );
                expireItems.add(dto);
            }

            System.out.println("Total items found: " + expireItems.size());

        } catch (SQLException e) {
            System.err.println("SQL Error in getExpireItems: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            throw e;
        }

        return expireItems;
    }

    // Alternative query for different database (if not using MySQL)
    public List<ExpireItemDTO> getExpireItemsAlternative() throws SQLException, ClassNotFoundException {
        List<ExpireItemDTO> expireItems = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate fiveDaysLater = today.plusDays(5);

        System.out.println("Today: " + today + ", 5 days later: " + fiveDaysLater);

        String sql = "SELECT " +
                "    itemcode, " +
                "    itemname, " +
                "    quantity, " +
                "    buying_cost, " +
                "    supplier, " +
                "    total_cost, " +
                "    expiredate " +
                "FROM grn " +
                "WHERE expiredate IS NOT NULL " +
                "ORDER BY expiredate ASC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date expireDate = rs.getDate("expiredate");
                if (expireDate != null) {
                    LocalDate expiryDate = expireDate.toLocalDate();

                    System.out.println("Checking item: " + rs.getString("itemname") +
                            ", Expiry: " + expiryDate);

                    // Check if item is already expired or expiring within 5 days
                    boolean isExpired = expiryDate.isBefore(today);
                    boolean isNearExpire = !expiryDate.isBefore(today) &&
                            !expiryDate.isAfter(fiveDaysLater);

                    if (isExpired || isNearExpire) {
                        String status = isExpired ? "EXPIRED" : "NEAR EXPIRE";

                        System.out.println("Adding " + status + " item: " + rs.getString("itemname"));

                        ExpireItemDTO dto = new ExpireItemDTO(
                                rs.getString("itemcode"),
                                rs.getString("itemname"),
                                rs.getInt("quantity"),
                                rs.getDouble("buying_cost"),
                                rs.getString("supplier"),
                                rs.getDouble("total_cost"),
                                expiryDate,
                                status
                        );
                        expireItems.add(dto);
                    }
                }
            }

            System.out.println("Alternative query found: " + expireItems.size() + " items");

        } catch (SQLException e) {
            System.err.println("SQL Error in getExpireItemsAlternative: " + e.getMessage());
            throw e;
        }

        return expireItems;
    }

    // Method to get count of expiring items for dashboard
    public int getExpiringItemsCount() throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) as count " +
                "FROM grn " +
                "WHERE expiredate IS NOT NULL " +
                "    AND (expiredate < CURRENT_DATE " +
                "         OR expiredate BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY))";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }

    // Method to get expiring items by date range
    public List<ExpireItemDTO> getExpireItemsByDateRange(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        List<ExpireItemDTO> expireItems = new ArrayList<>();

        String sql = "SELECT " +
                "    itemcode, " +
                "    itemname, " +
                "    quantity, " +
                "    buying_cost, " +
                "    supplier, " +
                "    total_cost, " +
                "    expiredate, " +
                "    CASE " +
                "        WHEN expiredate < CURRENT_DATE THEN 'EXPIRED' " +
                "        WHEN expiredate BETWEEN CURRENT_DATE AND DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY) THEN 'NEAR EXPIRE' " +
                "    END as status " +
                "FROM grn " +
                "WHERE expiredate IS NOT NULL " +
                "    AND expiredate BETWEEN ? AND ? " +
                "ORDER BY expiredate ASC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ExpireItemDTO dto = new ExpireItemDTO(
                            rs.getString("itemcode"),
                            rs.getString("itemname"),
                            rs.getInt("quantity"),
                            rs.getDouble("buying_cost"),
                            rs.getString("supplier"),
                            rs.getDouble("total_cost"),
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null,
                            rs.getString("status")
                    );
                    expireItems.add(dto);
                }
            }
        }

        return expireItems;
    }
}