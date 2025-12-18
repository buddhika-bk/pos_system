package lk.webpoint.repo;

import lk.webpoint.entity.Grn;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnRepo {

    public boolean saveGrn(Grn grn) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO grn (itemcode, itemname, supplier, bill_ref_no, quantity, " +
                "net_price, buying_cost, buying_discount, total_cost, label_price, " +
                "customer_discount, wholesale_price, batch_no, grn_date, barcode, expiredate) " + // Added expiredate
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"; // Added 16th placeholder

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
            ps.setDate(16, grn.getExpireDate() != null ? Date.valueOf(grn.getExpireDate()) : null); // 16th parameter

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateGrn(Grn grn) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE grn SET itemcode=?, itemname=?, supplier=?, bill_ref_no=?, quantity=?, " +
                "net_price=?, buying_cost=?, buying_discount=?, total_cost=?, label_price=?, " +
                "customer_discount=?, wholesale_price=?, batch_no=?, grn_date=?, barcode=?, expiredate=? " + // Added expiredate
                "WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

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
            ps.setDate(16, grn.getExpireDate() != null ? Date.valueOf(grn.getExpireDate()) : null); // 16th parameter
            ps.setInt(17, grn.getId()); // Now 17th parameter

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateGrnQuantityOnly(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, grn.getQuantity());
            ps.setInt(2, grn.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateGrnFull(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET itemcode=?, itemname=?, supplier=?, bill_ref_no=?, quantity=?, " +
                "net_price=?, buying_cost=?, buying_discount=?, total_cost=?, label_price=?, " +
                "customer_discount=?, wholesale_price=?, batch_no=?, grn_date=?, barcode=?, expiredate=? " +
                "WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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
            ps.setInt(17, grn.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public Grn getGrnByItemCode(String itemCode) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE itemcode = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                }
            }
        }
        return null;
    }

    public boolean deleteGrn(int id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM grn WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Grn> getAllGrns() throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Grn grn = new Grn(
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
                        rs.getString("barcode"), // Add barcode
                        rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                );
                grnList.add(grn);
            }
        }
        return grnList;
    }

    public Grn getGrnById(int id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                }
            }
        }
        return null;
    }

    public Grn getGrnByItemName(String itemName) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE itemname = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, itemName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                }
            }
        }
        return null;
    }

    public Grn getGrnByItemCodeForUpdate(String itemCode, Connection connection)
            throws SQLException {
        String sql = "SELECT * FROM grn WHERE itemcode = ? FOR UPDATE";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, itemCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Fixed: changed from "expire_date" to "expiredate"
                    );
                }
            }
        }
        return null;
    }

    public boolean updateGrn(Grn grn, Connection connection) throws SQLException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, grn.getQuantity());
            ps.setInt(2, grn.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Add these methods to GrnRepo.java

    public List<Grn> getGrnsByDateRange(LocalDate fromDate, LocalDate toDate) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE grn_date BETWEEN ? AND ? ORDER BY grn_date";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fromDate));
            ps.setDate(2, Date.valueOf(toDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grn grn = new Grn(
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                    grnList.add(grn);
                }
            }
        }
        return grnList;
    }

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

    public boolean updateGrnQuantity(int id, int newQuantity) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE grn SET quantity=? WHERE grn_id=?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, newQuantity);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Add these methods to your GrnRepo class

    public List<Grn> findGrnsByItemName(String itemName) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE itemname LIKE ? ORDER BY itemname";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + itemName + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grn grn = new Grn(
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                    grnList.add(grn);
                }
            }
        }
        return grnList;
    }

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

    public List<Grn> findGrnsByExactItemName(String itemName) throws SQLException, ClassNotFoundException {
        List<Grn> grnList = new ArrayList<>();
        String sql = "SELECT * FROM grn WHERE itemname = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, itemName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grn grn = new Grn(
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
                            rs.getString("barcode"), // Add barcode
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                    grnList.add(grn);
                }
            }
        }
        return grnList;
    }



    public Grn getGrnByBarcode(String barcode) throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM grn WHERE barcode = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, barcode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                            rs.getDate("expiredate") != null ? rs.getDate("expiredate").toLocalDate() : null // Added expire_date
                    );
                }
            }
        }
        return null;
    }

}