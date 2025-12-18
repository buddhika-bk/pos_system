package lk.webpoint.repo;

import lk.webpoint.entity.Customer;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class CustomerRepo {
    public boolean saveCustomer(Customer customer) throws SQLException, ClassNotFoundException {

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO customer (name, nic, contact, address) VALUES (?, ?, ?, ?)"
        );

        ps.setString(1, customer.getName());
        ps.setString(2, customer.getNic());
        ps.setString(3, customer.getContact());
        ps.setString(4, customer.getAddress());

        return ps.executeUpdate() > 0;
    }

    public List<Customer> findAll() throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM customer");
        List<Customer> list = new ArrayList<>();
        while (rs.next()) {
            Customer c = new Customer(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("nic"),
                    rs.getString("contact")
            );
            list.add(c);
        }
        return list;
    }

    public boolean deleteById(int id) throws SQLException, ClassNotFoundException {
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement("DELETE FROM customer WHERE id = ?");
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }

    public boolean updateCustomer(Customer customer) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE customer SET name = ?, nic = ?, contact = ?, address = ? WHERE id = ?";
        Connection con = DBConnection.getInstance().getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, customer.getName());
        ps.setString(2, customer.getNic());
        ps.setString(3, customer.getContact());
        ps.setString(4, customer.getAddress());
        ps.setInt(5, customer.getId());

        return ps.executeUpdate() > 0;
    }




}