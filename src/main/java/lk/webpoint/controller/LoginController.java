package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lk.webpoint.service.UserService;
import lk.webpoint.util.UserSession;

import java.io.IOException;

public class LoginController {
    public Button loginbtn;
    public Button shopregisterbtn;
    public TextField username;
    public PasswordField password;

    private final UserService userService = new UserService();

    public void login(ActionEvent actionEvent) throws IOException {
        String enteredUsername = username.getText().trim();
        String enteredPassword = password.getText().trim();

        // Validate inputs
        if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
            showAlert("Error", "Please enter both username and password");
            return;
        }

        try {
            // Authenticate user
            boolean isAuthenticated = userService.authenticateUser(enteredUsername, enteredPassword);

            if (isAuthenticated) {
                // Get user role
                String userRole = userService.getUserRole(enteredUsername);

                // Set user session data
                UserSession.setCurrentUsername(enteredUsername);
                UserSession.setCurrentUserRole(userRole);

                System.out.println("Login successful - Username: " + enteredUsername + ", Role: " + userRole);

                // Load Dashboard FXML with user data
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashBoard.fxml"));
                Parent dashboardRoot = loader.load();

                // Get the controller and pass user data
                DashBoadController dashboardController = loader.getController();
                dashboardController.setUserData(enteredUsername, userRole);

                // Get current stage from button
                Stage stage = (Stage) loginbtn.getScene().getWindow();

                // Set new scene
                Scene scene = new Scene(dashboardRoot);
                stage.setScene(scene);
                stage.setTitle("Dashboard");
                stage.show();
            } else {
                showAlert("Login Failed", "Invalid username or password");
                password.clear(); // Clear password field on failed login
            }
        } catch (Exception e) {
            showAlert("Error", "Login failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public void shopaction(ActionEvent actionEvent) throws IOException {
        loadNewWindow("/view/ShopVerify.fxml", "Shop Register and Verify");
    }

    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}