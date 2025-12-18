package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import lk.webpoint.dto.RoleDTO;
import lk.webpoint.service.RoleService;

public class RoleAddController {

    public TextField rolename;
    public Button addbtnn;

    private final RoleService roleService = new RoleService();

    public void roleaddaction(ActionEvent actionEvent) {
        try {
            String roleName = rolename.getText().trim();

            // Validate input
            if (roleName.isEmpty()) {
                showAlert("Error", "Please enter a role name");
                return;
            }

            if (roleName.length() < 2) {
                showAlert("Error", "Role name must be at least 2 characters long");
                return;
            }

            // Create DTO and save
            RoleDTO roleDTO = new RoleDTO();
            roleDTO.setRoleName(roleName);

            if (roleService.addRole(roleDTO)) {
                showAlert("Success", "Role added successfully!");
                rolename.clear(); // Clear the field after successful addition
            } else {
                showAlert("Error", "Failed to add role");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred: " + e.getMessage());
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