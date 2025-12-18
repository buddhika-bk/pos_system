package lk.webpoint.repo;

import lk.webpoint.entity.Role;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleRepo {

    public boolean saveRole(Role role) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO userroles (userrolename) VALUES (?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, role.getRoleName());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isRoleExists(String roleName) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM userroles WHERE userrolename = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Role> getAllRoles() throws SQLException, ClassNotFoundException {
        List<Role> roleList = new ArrayList<>();
        String sql = "SELECT * FROM userroles ORDER BY userroleid";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Role role = new Role(
                        rs.getInt("userroleid"),
                        rs.getString("userrolename")
                );
                roleList.add(role);
            }
        }
        return roleList;
    }

    public boolean deleteRole(int roleId) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM userroles WHERE userroleid = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, roleId);
            return ps.executeUpdate() > 0;
        }
    }
}