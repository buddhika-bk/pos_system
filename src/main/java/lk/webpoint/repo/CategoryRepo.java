package lk.webpoint.repo;

import lk.webpoint.entity.Category;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepo {

    public boolean saveCategory(Category category) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO category (name) VALUES (?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Category> findAll() throws SQLException, ClassNotFoundException {
        String sql = "SELECT * FROM category";
        List<Category> list = new ArrayList<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Category c = new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                );
                list.add(c);
            }
        }
        return list;
    }

    public boolean deleteById(int id) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM category WHERE id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public String getCategoryNameById(int id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT name FROM category WHERE id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }
        throw new SQLException("No category found with ID: " + id);
    }

    public int getCategoryIdByName(String name) throws SQLException, ClassNotFoundException {
        String sql = "SELECT id FROM category WHERE name = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        throw new SQLException("No category found with name: " + name);
    }
}