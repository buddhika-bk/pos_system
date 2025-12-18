package lk.webpoint.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import lk.webpoint.dto.UserDTO;
import lk.webpoint.entity.User;
import lk.webpoint.repo.UserRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserService {
    private final UserRepo userRepo = new UserRepo();

    public boolean registerUser(UserDTO dto) {
        try {
            // Check if username already exists
            if (userRepo.isUsernameExists(dto.getUsername())) {
                showAlert("Error", "Username already exists!");
                return false;
            }

            // Check if NIC already exists
            if (userRepo.isNicExists(dto.getNic())) {
                showAlert("Error", "NIC already exists!");
                return false;
            }

            // Get role ID from role name
            int roleId = userRepo.getRoleIdByName(dto.getUserRoleName());
            if (roleId == -1) {
                showAlert("Error", "Invalid role selected!");
                return false;
            }

            User user = mapToEntity(dto);
            user.setUserRoleId(roleId);

            return userRepo.saveUser(user);
        } catch (Exception e) {
            showAlert("Error", "Failed to register user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Add these new methods for user management

    public List<UserDTO> getAllUsers() {
        try {
            List<User> userList = userRepo.getAllUsers();
            List<UserDTO> dtos = new ArrayList<>();
            for (User user : userList) {
                UserDTO dto = mapToDTO(user);
                // Get role name for display
                String roleName = getRoleNameById(user.getUserRoleId());
                dto.setUserRoleName(roleName);
                dtos.add(dto);
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Error", "Failed to load users: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean updateUser(UserDTO dto) {
        try {
            // Get role ID from role name
            int roleId = userRepo.getRoleIdByName(dto.getUserRoleName());
            if (roleId == -1) {
                showAlert("Error", "Invalid role selected!");
                return false;
            }

            User user = mapToEntity(dto);
            user.setUserRoleId(roleId);

            return userRepo.updateUser(user);
        } catch (Exception e) {
            showAlert("Error", "Failed to update user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(int userId) {
        try {
            return userRepo.deleteUser(userId);
        } catch (Exception e) {
            showAlert("Error", "Failed to delete user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String getRoleNameById(int roleId) {
        try {
            // This method should be implemented in RoleRepo
            // For now, we'll use a simple approach
            if (roleId == 1) return "Admin";
            if (roleId == 2) return "User";
            return "Unknown";
        } catch (Exception e) {
            return "Error";
        }
    }

    private User mapToEntity(UserDTO dto) {
        return new User(
                dto.getUserId(),
                dto.getUsername(),
                dto.getNic(),
                dto.getContact(),
                dto.getPassword(),
                dto.getUserRoleId()
        );
    }

    private UserDTO mapToDTO(User user) {
        return new UserDTO(
                user.getUserId(),
                user.getUsername(),
                user.getNic(),
                user.getContact(),
                user.getPassword(),
                user.getUserRoleId()
        );
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // Add this method to UserService class - KEEP ONLY ONE COPY
    public boolean authenticateUser(String username, String password) {
        try {
            return userRepo.authenticateUser(username, password);
        } catch (Exception e) {
            showAlert("Error", "Authentication failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Add this method to UserService class
    public String getUserRole(String username) {
        try {
            return userRepo.getUserRole(username);
        } catch (Exception e) {
            showAlert("Error", "Failed to get user role: " + e.getMessage());
            e.printStackTrace();
            return "Unknown";
        }
    }

    // REMOVE THIS DUPLICATE METHOD - IT'S THE SAME AS THE ONE ABOVE
    /*
    public boolean authenticateUser(String username, String password) {
        try {
            return userRepo.authenticateUser(username, password);
        } catch (Exception e) {
            showAlert("Error", "Authentication failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    */

    // REMOVE THIS DUPLICATE METHOD TOO - IT'S THE SAME AS THE ONE ABOVE
    /*
    public String getUserRole(String username) {
        try {
            return userRepo.getUserRole(username);
        } catch (Exception e) {
            showAlert("Error", "Failed to get user role: " + e.getMessage());
            e.printStackTrace();
            return "Unknown";
        }
    }
    */

}