package lk.webpoint.repo;

import lk.webpoint.entity.User;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepo {

    public boolean saveUser(User user) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO user (username, nic, contact, password, userroleid) VALUES (?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getNic());
            ps.setString(3, user.getContact());
            ps.setString(4, user.getPassword());
            ps.setInt(5, user.getUserRoleId());

            return ps.executeUpdate() > 0;
        } finally {
            // Close resources in finally block
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            // Note: Don't close the connection here if you're using a connection pool
            // Let DBConnection handle connection lifecycle
        }
    }

    public boolean isUsernameExists(String username) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean isNicExists(String nic) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM user WHERE nic = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, nic);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public int getRoleIdByName(String roleName) throws SQLException, ClassNotFoundException {
        String sql = "SELECT userroleid FROM userroles WHERE userrolename = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, roleName);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("userroleid");
            }
            return -1; // Return -1 if role not found
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Add these new methods for user management

    public List<User> getAllUsers() throws SQLException, ClassNotFoundException {
        List<User> userList = new ArrayList<>();
        String sql = "SELECT u.*, ur.userrolename FROM user u INNER JOIN userroles ur ON u.userroleid = ur.userroleid";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                User user = new User(
                        rs.getInt("userid"),
                        rs.getString("username"),
                        rs.getString("nic"),
                        rs.getString("contact"),
                        rs.getString("password"),
                        rs.getInt("userroleid")
                );
                userList.add(user);
            }
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return userList;
    }

    public boolean updateUser(User user) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE user SET username = ?, nic = ?, contact = ?, password = ?, userroleid = ? WHERE userid = ?";
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getNic());
            ps.setString(3, user.getContact());
            ps.setString(4, user.getPassword());
            ps.setInt(5, user.getUserRoleId());
            ps.setInt(6, user.getUserId());

            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean deleteUser(int userId) throws SQLException, ClassNotFoundException {
        String sql = "DELETE FROM user WHERE userid = ?";
        Connection connection = null;
        PreparedStatement ps = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);

            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Add this method to UserRepo class - KEEP ONLY ONE COPY
    public boolean authenticateUser(String username, String password) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ? AND password = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Add this method to UserRepo class - KEEP ONLY ONE COPY
    public String getUserRole(String username) throws SQLException, ClassNotFoundException {
        String sql = "SELECT ur.userrolename FROM user u " +
                "INNER JOIN userroles ur ON u.userroleid = ur.userroleid " +
                "WHERE u.username = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("userrolename");
            }
            return "Unknown";
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // REMOVE THESE DUPLICATE METHODS - THEY ARE THE SAME AS THE ONES ABOVE
    /*
    public boolean authenticateUser(String username, String password) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ? AND password = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    */

    // REMOVE THIS DUPLICATE METHOD TOO
    /*
    public String getUserRole(String username) throws SQLException, ClassNotFoundException {
        String sql = "SELECT ur.userrolename FROM user u " +
                "INNER JOIN userroles ur ON u.userroleid = ur.userroleid " +
                "WHERE u.username = ?";
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            connection = DBConnection.getInstance().getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("userrolename");
            }
            return "Unknown";
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    */

}