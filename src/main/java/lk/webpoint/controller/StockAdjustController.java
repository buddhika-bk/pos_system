package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.dto.StockDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.service.StockService;

import java.time.LocalDate;

public class StockAdjustController {
    @FXML public TextField itemcodeup;
    @FXML public TextField itemnameup;
    @FXML public TextField labelpriceup;
    @FXML public TextField stockamountup;
    @FXML public Button updatestockbtn;
    @FXML public Button checkbtn;
    @FXML public RadioButton addstockbtn;
    @FXML public ToggleGroup stock;
    @FXML public RadioButton outstockbtn;

    private final GrnService grnService = new GrnService();
    private final StockService stockService = new StockService();
    public DatePicker stockdate;
    public TextArea stockpurpose;
    public Button viewbtn;
    private GrnDTO currentGrn;

    @FXML
    public void updatestockaction(ActionEvent actionEvent) {
        try {
            if (currentGrn == null) {
                showAlert("Error", "Please check an item first");
                return;
            }

            String amountText = stockamountup.getText();
            if (amountText.isEmpty()) {
                showAlert("Error", "Please enter stock amount");
                return;
            }

            int adjustmentAmount;
            try {
                adjustmentAmount = Integer.parseInt(amountText);
                if (adjustmentAmount <= 0) {
                    showAlert("Error", "Stock amount must be greater than 0");
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Invalid stock amount");
                return;
            }

            RadioButton selectedRadio = (RadioButton) stock.getSelectedToggle();
            if (selectedRadio == null) {
                showAlert("Error", "Please select stock operation (Add/Out)");
                return;
            }

            // Determine the operation
            boolean isAddOperation = selectedRadio == addstockbtn;

            // Validate stock adjustment for out operation
            if (!isAddOperation && currentGrn.getQuantity() < adjustmentAmount) {
                showAlert("Error", "Insufficient stock! Available: " + currentGrn.getQuantity());
                return;
            }

            // Calculate new quantity
            int newQuantity = isAddOperation ?
                    currentGrn.getQuantity() + adjustmentAmount :
                    currentGrn.getQuantity() - adjustmentAmount;

            // Update only the quantity in the database
            if (grnService.updateGrnQuantity(currentGrn.getId(), newQuantity)) {
                // Save stock adjustment record
                saveStockAdjustmentRecord(adjustmentAmount, isAddOperation);

                showAlert("Success", "Stock updated successfully");

                // Update currentGrn with new quantity for UI consistency
                currentGrn.setQuantity(newQuantity);

                // Check if new quantity is below threshold
                if (newQuantity < 10) {
                    showLowStockAlert(currentGrn);
                }

                // Clear only the amount field, keep item info for further adjustments
                stockamountup.clear();
            } else {
                showAlert("Error", "Failed to update stock");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    private void saveStockAdjustmentRecord(int adjustmentAmount, boolean isAddOperation) {
        try {
            StockDTO stockDTO = new StockDTO();
            stockDTO.setStockDate(stockdate.getValue() != null ? stockdate.getValue() : LocalDate.now());
            stockDTO.setItemCode(itemcodeup.getText());
            stockDTO.setItemName(itemnameup.getText());
            stockDTO.setLabelPrice(Double.parseDouble(labelpriceup.getText()));
            stockDTO.setStockAmount(adjustmentAmount);
            stockDTO.setAddStock(isAddOperation);
            stockDTO.setOutStock(!isAddOperation);
            stockDTO.setPurpose(stockpurpose.getText());

            if (stockService.saveStockAdjustment(stockDTO)) {
                System.out.println("Stock adjustment record saved successfully");
            } else {
                System.out.println("Failed to save stock adjustment record");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to save adjustment record: " + e.getMessage());
        }
    }

    private void showLowStockAlert(GrnDTO grn) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Low Stock Warning");
        alert.setHeaderText("Low Stock Alert");
        alert.setContentText(String.format(
                "Item %s (%s) is now low on stock! Current quantity: %d",
                grn.getItemCode(),
                grn.getItemName(),
                grn.getQuantity()
        ));
        alert.show();
    }

    @FXML
    public void checkaction(ActionEvent actionEvent) {
        try {
            String itemCode = itemcodeup.getText().trim();
            if (itemCode.isEmpty()) {
                showAlert("Error", "Please enter an item code");
                return;
            }

            GrnDTO grn = grnService.getGrnByItemCode(itemCode);
            if (grn == null) {
                showAlert("Error", "Item not found");
                return;
            }

            currentGrn = grn;
            itemnameup.setText(grn.getItemName());
            labelpriceup.setText(String.valueOf(grn.getLabelPrice()));
            stockamountup.clear();

            // Clear radio button selection
            stock.selectToggle(null);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred: " + e.getMessage());
        }
    }

    private void clearFields() {
        itemcodeup.clear();
        itemnameup.clear();
        labelpriceup.clear();
        stockamountup.clear();
        stockdate.setValue(null);
        stockpurpose.clear();
        stock.selectToggle(null);
        currentGrn = null;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void initialize() {
        // Set default date to today
        stockdate.setValue(LocalDate.now());
    }

    public void viewlistaction(ActionEvent actionEvent) {
        try {
            // Load the ViewStockList FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ViewStockList.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Stock Adjustment List");

            // Get the controller and load data
            ViewStockListController controller = loader.getController();
            controller.loadStockData();

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open stock list: " + e.getMessage());
        }
    }
}