package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import lk.webpoint.service.CashFlowService;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;

public class CashFlowController implements Initializable {

    @FXML
    private TextField cashbalance;

    @FXML
    private Button cashbutton;

    @FXML
    private Text currentBalanceText;  // Make sure this matches FXML

    private final CashFlowService cashFlowService = new CashFlowService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("CashFlowController initialized");
        System.out.println("currentBalanceText is null? " + (currentBalanceText == null));

        // First check if the Text field is properly injected
        if (currentBalanceText != null) {
            updateCurrentBalanceDisplay();
        } else {
            System.err.println("WARNING: currentBalanceText is null! Check FXML fx:id");
            // You could create a fallback or show an error
        }
    }

    private void updateCurrentBalanceDisplay() {
        try {
            BigDecimal currentBalance = cashFlowService.getCurrentCashBalance();
            System.out.println("Current balance: " + currentBalance);
            currentBalanceText.setText(String.format("%.2f", currentBalance));
        } catch (Exception e) {
            e.printStackTrace();
            currentBalanceText.setText("Error loading balance");
        }
    }

    @FXML
    void roleaddaction(ActionEvent event) {
        try {
            // Validate input
            String cashAmountStr = cashbalance.getText().trim();

            if (cashAmountStr.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please enter cash amount!");
                return;
            }

            // Parse cash amount
            BigDecimal cashAmount = new BigDecimal(cashAmountStr);

            if (cashAmount.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(Alert.AlertType.ERROR, "Error", "Cash amount must be greater than 0!");
                return;
            }

            // Save cash flow
            String result = cashFlowService.saveCashInFlow(cashAmount);

            // Show success message
            showAlert(Alert.AlertType.INFORMATION, "Success", result);

            // Clear the text field after successful save
            cashbalance.clear();

            // Update current balance display
            updateCurrentBalanceDisplay();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Invalid cash amount format! Please enter a valid number.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}