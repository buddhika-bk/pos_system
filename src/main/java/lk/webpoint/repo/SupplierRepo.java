package lk.webpoint.repo;

import lk.webpoint.entity.Supplier;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierRepo {
    public boolean saveSupplier(Supplier supplier) throws SQLException, ClassNotFoundException {
        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO supplier (Companyname, Contact, Email, Note) VALUES (?, ?, ?, ?)"
        );

        ps.setString(1, supplier.getCompanyname());
        ps.setString(2, supplier.getContact());
        ps.setString(3, supplier.getEmail());
        ps.setString(4, supplier.getNote());

        return ps.executeUpdate() > 0;
    }

    public List<Supplier> findAll() throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM supplier");
        List<Supplier> list = new ArrayList<>();

        while (rs.next()) {
            Supplier supplier = new Supplier(
                    rs.getInt("id"),
                    rs.getString("Companyname"),
                    rs.getString("Contact"),
                    rs.getString("Email"),
                    rs.getString("Note")
            );
            list.add(supplier);
        }
        return list;
    }

    public boolean deleteById(int id) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("DELETE FROM supplier WHERE id = ?");
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    public boolean updateSupplier(Supplier supplier) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE supplier SET Companyname = ?, Contact = ?, Email = ?, Note = ? WHERE id = ?";
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, supplier.getCompanyname());
        ps.setString(2, supplier.getContact());
        ps.setString(3, supplier.getEmail());
        ps.setString(4, supplier.getNote());
        ps.setInt(5, supplier.getId());

        return ps.executeUpdate() > 0;
    }

    public Supplier findById(int id) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM supplier WHERE id = ?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Supplier(
                    rs.getInt("id"),
                    rs.getString("Companyname"),
                    rs.getString("Contact"),
                    rs.getString("Email"),
                    rs.getString("Note")
            );
        }
        return null;
    }

    public List<Supplier> searchByCompanyName(String keyword) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM supplier WHERE Companyname LIKE ?");
        ps.setString(1, "%" + keyword + "%");
        ResultSet rs = ps.executeQuery();

        List<Supplier> list = new ArrayList<>();
        while (rs.next()) {
            Supplier supplier = new Supplier(
                    rs.getInt("id"),
                    rs.getString("Companyname"),
                    rs.getString("Contact"),
                    rs.getString("Email"),
                    rs.getString("Note")
            );
            list.add(supplier);
        }
        return list;
    }
}