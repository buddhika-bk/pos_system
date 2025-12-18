package lk.webpoint.repo;

import lk.webpoint.entity.Shop;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ShopRepo {

    public boolean saveShop(Shop shop) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "INSERT INTO shop (shopid, shopname, owner, address, phone1, phone2, opentime, closetime, verifycode) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, shop.getId());
        statement.setString(2, shop.getShopname());
        statement.setString(3, shop.getOwner());
        statement.setString(4, shop.getAddress());
        statement.setString(5, shop.getPhone1());
        statement.setString(6, shop.getPhone2());
        statement.setString(7, shop.getOpentime());
        statement.setString(8, shop.getClosetime());
        statement.setString(9, shop.getVerifycode());

        return statement.executeUpdate() > 0;
    }

    public boolean isShopExists() throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT COUNT(*) FROM shop";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return resultSet.getInt(1) > 0;
        }

        return false;
    }

    public Shop getShop() throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT * FROM shop LIMIT 1";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return new Shop(
                    resultSet.getString("shopid"), // Add ID field
                    resultSet.getString("shopname"),
                    resultSet.getString("owner"),
                    resultSet.getString("address"),
                    resultSet.getString("phone1"),
                    resultSet.getString("phone2"),
                    resultSet.getString("opentime"),
                    resultSet.getString("closetime"),
                    resultSet.getString("verifycode")
            );
        }

        return null;
    }

    // Add method to get shop by ID
    public Shop getShopById(String id) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();

        String sql = "SELECT * FROM shop WHERE id = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, id);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            return new Shop(
                    resultSet.getString("shopid"),
                    resultSet.getString("shopname"),
                    resultSet.getString("owner"),
                    resultSet.getString("address"),
                    resultSet.getString("phone1"),
                    resultSet.getString("phone2"),
                    resultSet.getString("opentime"),
                    resultSet.getString("closetime"),
                    resultSet.getString("verifycode")
            );
        }

        return null;
    }
}