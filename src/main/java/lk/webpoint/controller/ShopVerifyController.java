package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lk.webpoint.dto.shopDTO;
import lk.webpoint.service.ShopService;

import java.io.IOException;

public class ShopVerifyController {
    public TextField shopname;
    public TextField ownername;
    public TextArea address;
    public TextField teleone;
    public TextField teletwo;
    public TextField opentime;
    public TextField closetime;
    public PasswordField verifycode;
    public Button verifybtn;
    public TextField shopid;

    private final ShopService shopService;

    public ShopVerifyController() {
        this.shopService = new ShopService();
    }

    public void verifyaction(ActionEvent actionEvent) {
        try {
            // Check if shop ID is provided
            if (shopid.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter Shop ID");
                return;
            }

            // Get shop data from MongoDB based on ID
            shopDTO dbShop = shopService.getShopById(shopid.getText().trim());

            if (dbShop == null) {
                showAlert(Alert.AlertType.ERROR, "Not Found", "Shop with the provided ID not found in the system.");
                return;
            }

            // Create DTO from form data
            shopDTO inputShop = new shopDTO(
                    shopid.getText().trim(), // Use the entered shop ID
                    shopname.getText().trim(),
                    ownername.getText().trim(),
                    address.getText().trim(),
                    teleone.getText().trim(),
                    teletwo.getText().trim(),
                    opentime.getText().trim(),
                    closetime.getText().trim(),
                    verifycode.getText().trim()
            );

            // Validate data
            if (!shopService.validateShopData(inputShop)) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill in all required fields (Shop Name, Owner, Phone 1, Verify Code)");
                return;
            }

            // Verify against database
            boolean isVerified = shopService.verifyShopAgainstDatabase(inputShop, dbShop);

            if (isVerified) {
                // Save shop data to local database
                boolean isSaved = shopService.saveShop(inputShop);

                if (isSaved) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Shop verification successful and data saved to local database!");
                    clearForm();

                    // Navigate to register page after successful verification
                    navigateToRegisterPage();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Save Error", "Failed to save shop data to local database.");
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Verification Failed", "Shop details do not match our records. Please check your information.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Connection Error", "An error occurred while connecting to the server: " + e.getMessage());
        }
    }

    private void navigateToRegisterPage() {
        try {
            Parent registerRoot = FXMLLoader.load(getClass().getResource("/view/Register.fxml"));
            Stage currentStage = (Stage) verifybtn.getScene().getWindow();
            Scene registerScene = new Scene(registerRoot);
            currentStage.setScene(registerScene);
            currentStage.setTitle("User Registration");
            currentStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to load registration page: " + e.getMessage());
        }
    }

    public void navigateToRegisterAction(ActionEvent actionEvent) {
        navigateToRegisterPage();
    }

    private void clearForm() {
        shopid.clear();
        shopname.clear();
        ownername.clear();
        address.clear();
        teleone.clear();
        teletwo.clear();
        opentime.clear();
        closetime.clear();
        verifycode.clear();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}