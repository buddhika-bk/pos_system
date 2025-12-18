package lk.webpoint.entity;

public class User {
    private int userId;
    private String username;
    private String nic;
    private String contact;
    private String password;
    private int userRoleId;

    public User() {
    }

    public User(int userId, String username, String nic, String contact, String password, int userRoleId) {
        this.userId = userId;
        this.username = username;
        this.nic = nic;
        this.contact = contact;
        this.password = password;
        this.userRoleId = userRoleId;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getUserRoleId() {
        return userRoleId;
    }

    public void setUserRoleId(int userRoleId) {
        this.userRoleId = userRoleId;
    }
}