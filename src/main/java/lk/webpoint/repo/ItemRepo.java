package lk.webpoint.repo;

import lk.webpoint.entity.Item;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemRepo {
    public boolean saveItem(Item item) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO item (item_code,name,barcode,label_price,customer_discount_price,wholesale_discount,wholesale_price,net_price,category_id,unit,batch_number) VALUES (?, ?,?,?,?,? ,? ,?, ?, ?,?)"
        );

        ps.setString(1, item.getItemCode());
        ps.setString(2, item.getName());
        ps.setString(3, item.getBarcode());
        ps.setDouble(4, item.getLabelPrice());
        ps.setDouble(5, item.getCustomerDiscount());
        ps.setDouble(6, item.getWholeDiscount());
        ps.setDouble(7, item.getWholePrice());
        ps.setDouble(8, item.getNetPrice());
        ps.setInt(9, item.getCategoryId());
        ps.setString(10, item.getUnit());
        ps.setString(11, item.getBatchno());

        return ps.executeUpdate() > 0;
    }

    public List<Item> findAll() throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM item");
        List<Item> list = new ArrayList<>();
        while (rs.next()) {
            try {
                Item c = new Item(
                        rs.getInt("id"),
                        rs.getString("item_code") != null ? rs.getString("item_code") : "",
                        rs.getString("name") != null ? rs.getString("name") : "",
                        rs.getString("barcode") != null ? rs.getString("barcode") : "",
                        rs.getObject("label_price") != null ? rs.getDouble("label_price") : 0.0,
                        rs.getObject("customer_discount_price") != null ? rs.getDouble("customer_discount_price") : 0.0,
                        rs.getObject("wholesale_discount") != null ? rs.getDouble("wholesale_discount") : 0.0,
                        rs.getObject("wholesale_price") != null ? rs.getDouble("wholesale_price") : 0.0,
                        rs.getObject("net_price") != null ? rs.getDouble("net_price") : 0.0,
                        rs.getInt("category_id"),
                        rs.getString("unit") != null ? rs.getString("unit") : "",
                        rs.getString("batch_number") != null ? rs.getString("batch_number") : ""
                );
                list.add(c);
            } catch (SQLException e) {
                System.err.println("Error creating item from ResultSet: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return list;
    }

    public boolean updateItem(Item item) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(
                "UPDATE item SET item_code=?, name=?, barcode=?, label_price=?, " +
                        "customer_discount_price=?, wholesale_discount=?, wholesale_price=?, " +
                        "net_price=?, category_id=?, unit=?, batch_number=? WHERE id=?"
        );

        ps.setString(1, item.getItemCode());
        ps.setString(2, item.getName());
        ps.setString(3, item.getBarcode());
        ps.setDouble(4, item.getLabelPrice());
        ps.setDouble(5, item.getCustomerDiscount());
        ps.setDouble(6, item.getWholeDiscount());
        ps.setDouble(7, item.getWholePrice());
        ps.setDouble(8, item.getNetPrice());
        ps.setInt(9, item.getCategoryId());
        ps.setString(10, item.getUnit());
        ps.setString(11, item.getBatchno());
        ps.setInt(12, item.getId());

        return ps.executeUpdate() > 0;
    }

    public boolean deleteItem(int id) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement("DELETE FROM item WHERE id=?");
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    public Item getItemByCode(String itemCode) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM item WHERE item_code = ?");
        ps.setString(1, itemCode);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Item(
                    rs.getInt("id"),
                    rs.getString("item_code"),
                    rs.getString("name"),
                    rs.getString("barcode"),
                    rs.getDouble("label_price"),
                    rs.getDouble("customer_discount_price"),
                    rs.getDouble("wholesale_discount"),
                    rs.getDouble("wholesale_price"),
                    rs.getDouble("net_price"),
                    rs.getInt("category_id"),
                    rs.getString("unit"),
                    rs.getString("batch_number")
            );
        }
        return null;
    }

    public List<Item> findItemsByName(String name) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM item WHERE name LIKE ?");
        ps.setString(1, "%" + name + "%");

        ResultSet rs = ps.executeQuery();
        List<Item> list = new ArrayList<>();

        while (rs.next()) {
            Item item = new Item(
                    rs.getInt("id"),
                    rs.getString("item_code") != null ? rs.getString("item_code") : "",
                    rs.getString("name") != null ? rs.getString("name") : "",
                    rs.getString("barcode") != null ? rs.getString("barcode") : "",
                    rs.getObject("label_price") != null ? rs.getDouble("label_price") : 0.0,
                    rs.getObject("customer_discount_price") != null ? rs.getDouble("customer_discount_price") : 0.0,
                    rs.getObject("wholesale_discount") != null ? rs.getDouble("wholesale_discount") : 0.0,
                    rs.getObject("wholesale_price") != null ? rs.getDouble("wholesale_price") : 0.0,
                    rs.getObject("net_price") != null ? rs.getDouble("net_price") : 0.0,
                    rs.getInt("category_id"),
                    rs.getString("unit") != null ? rs.getString("unit") : "",
                    rs.getString("batch_number") != null ? rs.getString("batch_number") : ""
            );
            list.add(item);
        }
        return list;
    }

    public List<Item> findItemsFromGRNByName(String name) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT DISTINCT i.* FROM item i " +
                        "INNER JOIN grn g ON i.item_code = g.item_code " +
                        "WHERE i.name LIKE ? OR g.item_name LIKE ?"
        );
        ps.setString(1, "%" + name + "%");
        ps.setString(2, "%" + name + "%");

        ResultSet rs = ps.executeQuery();
        List<Item> list = new ArrayList<>();

        while (rs.next()) {
            Item item = new Item(
                    rs.getInt("id"),
                    rs.getString("item_code") != null ? rs.getString("item_code") : "",
                    rs.getString("name") != null ? rs.getString("name") : "",
                    rs.getString("barcode") != null ? rs.getString("barcode") : "",
                    rs.getObject("label_price") != null ? rs.getDouble("label_price") : 0.0,
                    rs.getObject("customer_discount_price") != null ? rs.getDouble("customer_discount_price") : 0.0,
                    rs.getObject("wholesale_discount") != null ? rs.getDouble("wholesale_discount") : 0.0,
                    rs.getObject("wholesale_price") != null ? rs.getDouble("wholesale_price") : 0.0,
                    rs.getObject("net_price") != null ? rs.getDouble("net_price") : 0.0,
                    rs.getInt("category_id"),
                    rs.getString("unit") != null ? rs.getString("unit") : "",
                    rs.getString("batch_number") != null ? rs.getString("batch_number") : ""
            );
            list.add(item);
        }
        return list;
    }

    public Item getItemByBarcode(String barcode) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM item WHERE barcode = ?");
        ps.setString(1, barcode);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Item(
                    rs.getInt("id"),
                    rs.getString("item_code"),
                    rs.getString("name"),
                    rs.getString("barcode"),
                    rs.getDouble("label_price"),
                    rs.getDouble("customer_discount_price"),
                    rs.getDouble("wholesale_discount"),
                    rs.getDouble("wholesale_price"),
                    rs.getDouble("net_price"),
                    rs.getInt("category_id"),
                    rs.getString("unit"),
                    rs.getString("batch_number")
            );
        }
        return null;
    }
}