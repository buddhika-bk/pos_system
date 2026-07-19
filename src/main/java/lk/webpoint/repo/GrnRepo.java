package lk.webpoint.repo;

import lk.webpoint.dto.IncomeOutcomeDTO;
import lk.webpoint.entity.Grn;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnRepo {

    // Save GRN
    public boolean saveGrn(Grn grn) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO grn (itemcode, itemname, supplier, bill_ref_no, quantity, " +
                "net_price, buying_cost, buying_discount, total_cost, label_price, " +
                "customer_discount, wholesale_price, batch_no, grn_date, barcode, expiredate) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            setGrnParameters(ps, grn);
            return ps.executeUpdate() > 0;
        }
    }

    // Update GRN
    public boolean updateGrn(Grn grn) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE grn SET itemcode=?, itemname=?, supplier=?, bill_ref_no=?, quantity=?, " +
                "net_price=?, buying_cost=?, buying_discount=?, total_cost=?, label_price=?, " +
                "customer_discount=?, wholesale_price=?, batch_no=?, grn_date=?, barcode=?, expiredate=? " +
                "WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            setGrnParameters(ps, grn);
            ps.setInt(17, grn.getId()); // 17th parameter for WHERE clause
            return ps.executeUpdate() > 0;
        }
    }

    // Update only quantity (with connection)
    public boolean updateGrnQuantityOnly(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, grn.getQuantity());
            ps.setInt(2, grn.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Update all fields (with connection)
    public boolean updateGrnFull(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET itemcode=?, itemname=?, supplier=?, bill_ref_no=?, quantity=?, " +
                "net_price=?, buying_cost=?, buying_discount=?, total_cost=?, label_price=?, " +
                "customer_discount=?, wholesale_price=?, batch_no=?, grn_date=?, barcode=?, expiredate=? " +
                "WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            setGrnParameters(ps, grn);
            ps.setInt(17, grn.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Get GRN by item code
    public Grn getGrnByItemCode(String itemCode) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE itemcode = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Delete GRN
    public boolean deleteGrn(int id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM grn WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Get all GRNs
    public List<Grn> getAllGrns() throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn ORDER BY grn_date DESC, itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                grnList.add(extractGrnFromResultSet(rs));
            }
        }
        return grnList;
    }

    // Get GRN by ID
    public Grn getGrnById(int id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Get GRN by item name (first match)
    public Grn getGrnByItemName(String itemName) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE itemname = ? LIMIT 1";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Get GRN by item code for update (with connection)
    public Grn getGrnByItemCodeForUpdate(String itemCode, Connection connection) throws SQLException {
        String sql = "SELECT * FROM grn WHERE itemcode = ? FOR UPDATE";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Simple update GRN quantity
    public boolean updateGrn(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, grn.getQuantity());
            ps.setInt(2, grn.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Get GRNs by date range
    public List<Grn> getGrnsByDateRange(LocalDate fromDate, LocalDate toDate) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE grn_date BETWEEN ? AND ? ORDER BY grn_date DESC, itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get total cost by date range
    public double getTotalCostByDateRange(LocalDate fromDate, LocalDate toDate) throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(total_cost) as total FROM grn WHERE grn_date BETWEEN ? AND ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }

    // Update GRN quantity (simple method)
    public boolean updateGrnQuantity(int id, int newQuantity) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        System.out.println("DEBUG: Updating GRN ID=" + id + " to quantity=" + newQuantity);

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, newQuantity);
            ps.setInt(2, id);

            int rowsAffected = ps.executeUpdate();
            System.out.println("DEBUG: Rows affected = " + rowsAffected);
            return rowsAffected > 0;
        }
    }

    // Find GRNs by item name (partial match)
    public List<Grn> findGrnsByItemName(String itemName) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE itemname LIKE ? ORDER BY itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + itemName + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get distinct item names
    public List<String> getDistinctItemNames() throws SQLException, ClassNotFoundException {
        List<String> itemNames = new ArrayList<>();
        String sql = "SELECT DISTINCT itemname FROM grn ORDER BY itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                itemNames.add(rs.getString("itemname"));
            }
        }
        return itemNames;
    }

    // Find GRNs by exact item name
    public List<Grn> findGrnsByExactItemName(String itemName) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE itemname = ? ORDER BY grn_date DESC";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, itemName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get GRN by barcode
    public Grn getGrnByBarcode(String barcode) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE barcode = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, barcode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Search GRNs by multiple criteria
    public List<Grn> searchGrns(String itemName, String supplier, LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM grn WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (itemName != null && !itemName.isEmpty()) {
            sql.append(" AND itemname LIKE ?");
            params.add("%" + itemName + "%");
        }

        if (supplier != null && !supplier.isEmpty()) {
            sql.append(" AND supplier LIKE ?");
            params.add("%" + supplier + "%");
        }

        if (fromDate != null) {
            sql.append(" AND grn_date >= ?");
            params.add(Date.valueOf(fromDate));
        }

        if (toDate != null) {
            sql.append(" AND grn_date <= ?");
            params.add(Date.valueOf(toDate));
        }

        sql.append(" ORDER BY grn_date DESC, itemname");

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get total quantity of an item
    public int getTotalItemQuantity(String itemName) throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(quantity) as total_quantity FROM grn WHERE itemname = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_quantity");
                }
            }
        }
        return 0;
    }

    // Get low stock items (quantity below threshold)
    public List<Grn> getLowStockItems(int threshold) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE quantity < ? ORDER BY quantity ASC, itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threshold);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get GRN by batch number
    public Grn getGrnByBatchNo(String batchNo) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE batch_no = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, batchNo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractGrnFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Get expired or near-expiry items
    public List<Grn> getExpiringItems(LocalDate date) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE expiredate IS NOT NULL AND expiredate <= ? ORDER BY expiredate ASC";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get items by supplier
    public List<Grn> getGrnsBySupplier(String supplier) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE supplier LIKE ? ORDER BY itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + supplier + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grnList.add(extractGrnFromResultSet(rs));
                }
            }
        }
        return grnList;
    }

    // Get total investment value
    public double getTotalInvestment() throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(total_cost) as total_investment FROM grn";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total_investment");
            }
        }
        return 0.0;
    }

    // Get total stock quantity
    public int getTotalStockQuantity() throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(quantity) as total_stock FROM grn";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total_stock");
            }
        }
        return 0;
    }

    // Check if item exists
    public boolean itemExists(String itemCode) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) as count FROM grn WHERE itemcode = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        }
        return false;
    }

    // Get next available item code (for auto-generation)
    public String getNextItemCode() throws SQLException, ClassNotFoundException {
        String sql = "SELECT MAX(itemcode) as max_code FROM grn WHERE itemcode REGEXP '^[A-Z]+[0-9]+$'";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                String maxCode = rs.getString("max_code");
                if (maxCode != null) {
                    // Extract numeric part and increment
                    String prefix = maxCode.replaceAll("\\d+", "");
                    String numberStr = maxCode.replaceAll("\\D+", "");
                    try {
                        int number = Integer.parseInt(numberStr);
                        return prefix + (number + 1);
                    } catch (NumberFormatException e) {
                        return prefix + "1001";
                    }
                }
            }
        }
        return "ITEM1001"; // Default starting code
    }

    // Helper method to set GRN parameters
    private void setGrnParameters(PreparedStatement ps, Grn grn) throws SQLException {
        ps.setString(1, grn.getItemCode());
        ps.setString(2, grn.getItemName());
        ps.setString(3, grn.getSupplier());
        ps.setString(4, grn.getBillRefNo());
        ps.setInt(5, grn.getQuantity());
        ps.setDouble(6, grn.getNetPrice());
        ps.setDouble(7, grn.getBuyingCost());
        ps.setDouble(8, grn.getBuyDiscount());
        ps.setDouble(9, grn.getTotalCost());
        ps.setDouble(10, grn.getLabelPrice());
        ps.setDouble(11, grn.getDiscountPrice());
        ps.setDouble(12, grn.getWholePrice());
        ps.setString(13, grn.getBatchNo());
        ps.setDate(14, Date.valueOf(grn.getGrnDate()));
        ps.setString(15, grn.getBarcode());
        ps.setDate(16, grn.getExpireDate() != null ? Date.valueOf(grn.getExpireDate()) : null);
    }

    // Helper method to extract GRN from ResultSet
    private Grn extractGrnFromResultSet(ResultSet rs) throws SQLException {
        return new Grn(
                rs.getInt("grn_id"),
                rs.getString("itemcode"),
                rs.getString("itemname"),
                rs.getString("supplier"),
                rs.getString("bill_ref_no"),
                rs.getInt("quantity"),
                rs.getDouble("net_price"),
                rs.getDouble("buying_cost"),
                rs.getDouble("buying_discount"),
                rs.getDouble("total_cost"),
                rs.getDouble("label_price"),
                rs.getDouble("customer_discount"),
                rs.getDouble("wholesale_price"),
                rs.getString("batch_no"),
                rs.getDate("grn_date") != null ? rs.getDate("grn_date").toLocalDate() : null,
                rs.getString("barcode"),
                rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null
        );
    }

    // Get total outcome by date range
    public double getTotalOutcomeByDateRange(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(total_cost) as total_outcome FROM grn WHERE grn_date BETWEEN ? AND ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, java.sql.Date.valueOf(fromDate));
            pstm.setDate(2, java.sql.Date.valueOf(toDate));
            ResultSet resultSet = pstm.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("total_outcome");
            }
            return 0.0;
        }
    }

    // Get outcome by item
    public List<IncomeOutcomeDTO> getOutcomeByItem(LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT itemname, SUM(total_cost) as total_cost, grn_date FROM grn " +
                "WHERE grn_date BETWEEN ? AND ? GROUP BY itemname ORDER BY total_cost DESC";

        List<IncomeOutcomeDTO> outcomeList = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, java.sql.Date.valueOf(fromDate));
            pstm.setDate(2, java.sql.Date.valueOf(toDate));
            ResultSet resultSet = pstm.executeQuery();

            while (resultSet.next()) {
                IncomeOutcomeDTO dto = new IncomeOutcomeDTO();
                dto.setItemName(resultSet.getString("itemname"));
                dto.setAmount(resultSet.getDouble("total_cost"));
                dto.setDate(resultSet.getDate("grn_date").toLocalDate());
                outcomeList.add(dto);
            }
        }
        return outcomeList;
    }
}