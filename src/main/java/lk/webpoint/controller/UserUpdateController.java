package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.dto.UserDTO;
import lk.webpoint.service.UserService;
import lk.webpoint.service.RoleService;
import lk.webpoint.dto.RoleDTO;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class UserUpdateController implements Initializable {
    @FXML
    public TextField username;
    @FXML
    public TextField nic;
    @FXML
    public TextField contact;
    @FXML
    public ComboBox<String> userrole;
    @FXML
    public PasswordField password;
    @FXML
    public Button updatebtn;

    private UserService userService = new UserService();
    private RoleService roleService = new RoleService();
    private UserDTO currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load roles into combo box
        loadRoles();
    }

    public void setUserData(UserDTO user) {
        this.currentUser = user;
        username.setText(user.getUsername());
        nic.setText(user.getNic());
        contact.setText(user.getContact());
        password.setText(user.getPassword());

        // Set the role in the combo box
        if (user.getUserRoleName() != null) {
            userrole.setValue(user.getUserRoleName());
        }
    }

    private void loadRoles() {
        try {
            List<RoleDTO> roles = roleService.getAllRoles();
            for (RoleDTO role : roles) {
                userrole.getItems().add(role.getRoleName());
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load roles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateaction(ActionEvent actionEvent) {
        try {
            // Validate inputs
            if (username.getText().isEmpty() || nic.getText().isEmpty() ||
                    contact.getText().isEmpty() || password.getText().isEmpty() ||
                    userrole.getValue() == null) {
                showAlert("Error", "Please fill all fields!");
                return;
            }

            // Update user data
            currentUser.setUsername(username.getText());
            currentUser.setNic(nic.getText());
            currentUser.setContact(contact.getText());
            currentUser.setPassword(password.getText());
            currentUser.setUserRoleName(userrole.getValue());

            // Call service to update user
            boolean success = userService.updateUser(currentUser);

            if (success) {
                showAlert("Success", "User updated successfully!");
                // Close the window
                Stage stage = (Stage) updatebtn.getScene().getWindow();
                stage.close();
            } else {
                showAlert("Error", "Failed to update user.");
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to update user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}