package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.dto.RoleDTO;
import lk.webpoint.dto.UserDTO;
import lk.webpoint.service.RoleService;
import lk.webpoint.service.UserService;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {
    public Button userrolebtn;
    public TextField username;
    public TextField nic;
    public TextField contact;
    public PasswordField password; // Changed to PasswordField for security
    public ComboBox<String> userrole;
    public Button registerbtn;

    private final RoleService roleService = new RoleService();
    private final UserService userService = new UserService();
    private final ObservableList<String> roleNames = FXCollections.observableArrayList();
    private final Map<String, Integer> roleMap = new HashMap<>(); // Stores role name -> role ID mapping
    public Button userlistbtn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadUserRoles();
    }

    private void loadUserRoles() {
        try {
            roleNames.clear();
            roleMap.clear();

            // Get all roles from service
            for (RoleDTO role : roleService.getAllRoles()) {
                roleNames.add(role.getRoleName());
                roleMap.put(role.getRoleName(), role.getRoleId());
            }
            userrole.setItems(roleNames);

            // Select the first item if available
            if (!roleNames.isEmpty()) {
                userrole.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load user roles: " + e.getMessage());
        }
    }

    public void userrolleaction(ActionEvent actionEvent) throws IOException {
        loadNewWindow("/view/RoleList.fxml", "Role List");
    }

    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();

        // Refresh the comboBox when the role list window is closed
        stage.setOnHidden(event -> loadUserRoles());
    }

    public void registeraction(ActionEvent actionEvent) {
        try {
            // Validate inputs
            if (username.getText().isEmpty() || nic.getText().isEmpty() ||
                    contact.getText().isEmpty() || password.getText().isEmpty() ||
                    userrole.getValue() == null) {
                showAlert("Error", "Please fill all fields");
                return;
            }

            // Validate NIC format (optional)
            if (!isValidNIC(nic.getText())) {
                showAlert("Error", "Please enter a valid NIC format");
                return;
            }

            // Validate contact number (optional)
            if (!isValidContact(contact.getText())) {
                showAlert("Error", "Please enter a valid contact number (10 digits)");
                return;
            }

            // Validate password strength (optional)
            if (password.getText().length() < 6) {
                showAlert("Error", "Password must be at least 6 characters long");
                return;
            }

            // Get selected role
            String selectedRole = userrole.getValue();
            Integer roleId = roleMap.get(selectedRole);

            if (roleId == null) {
                showAlert("Error", "Invalid role selected");
                return;
            }

            // Create UserDTO and register user
            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(username.getText().trim());
            userDTO.setNic(nic.getText().trim());
            userDTO.setContact(contact.getText().trim());
            userDTO.setPassword(password.getText()); // In real application, you should hash this
            userDTO.setUserRoleName(selectedRole);

            if (userService.registerUser(userDTO)) {
                showAlert("Success", "User registered successfully!");
                clearFields();
            } else {
                showAlert("Error", "Failed to register user");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred during registration: " + e.getMessage());
        }
    }

    // Optional validation methods
    private boolean isValidNIC(String nic) {
        // Basic NIC validation - adjust according to your country's NIC format
        return nic != null && !nic.trim().isEmpty();
    }

    private boolean isValidContact(String contact) {
        // Basic contact validation - 10 digits
        return contact != null && contact.matches("\\d{10}");
    }

    private void clearFields() {
        username.clear();
        nic.clear();
        contact.clear();
        password.clear();
        userrole.getSelectionModel().clearSelection();
        if (!roleNames.isEmpty()) {
            userrole.getSelectionModel().selectFirst();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void userlistaction(ActionEvent actionEvent) throws IOException {
        loadNewWindow("/view/UserList.fxml", "User List");
    }
}