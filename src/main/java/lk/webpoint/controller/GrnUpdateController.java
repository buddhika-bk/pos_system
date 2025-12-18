package lk.webpoint.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.service.GrnService;
import javafx.event.ActionEvent;
import java.time.LocalDate;

public class GrnUpdateController {
    @FXML public DatePicker date;
    @FXML private TextField upitemcode;
    @FXML private TextField upitemname;
    @FXML private TextField upsupplier;
    @FXML private TextField upbillrefno;
    @FXML private TextField upquantity;
    @FXML private TextField upnetprice;
    @FXML private TextField upbuyingcost;
    @FXML private TextField upbuydiscount;
    @FXML private TextField uptotalcost;
    @FXML private TextField uplabelprice;
    @FXML private TextField updiscountprice;
    @FXML private TextField upwholeprice;
    @FXML private ComboBox<String> upbatchno;
    @FXML private Button updateaction;

    private final GrnService service = new GrnService();
    private GrnDTO currentDto;

    @FXML
    public void initialize() {
        // Initialize combo box with batch options
        upbatchno.getItems().addAll("Batch 1", "Batch 2", "Batch 3", "Batch 4", "Batch 5");

        // Set date picker to today's date
        date.setValue(LocalDate.now());
    }

    public void setGrnData(GrnDTO dto) {
        this.currentDto = dto;

        // Set form fields with current GRN data
        upitemcode.setText(dto.getItemCode());
        upitemname.setText(dto.getItemName());
        upsupplier.setText(dto.getSupplier());
        upbillrefno.setText(dto.getBillRefNo());
        upquantity.setText(String.valueOf(dto.getQuantity()));
        upnetprice.setText(String.valueOf(dto.getNetPrice()));
        upbuyingcost.setText(String.valueOf(dto.getBuyingCost()));
        upbuydiscount.setText(String.valueOf(dto.getBuyDiscount()));
        uptotalcost.setText(String.valueOf(dto.getTotalCost()));
        uplabelprice.setText(String.valueOf(dto.getLabelPrice()));
        updiscountprice.setText(String.valueOf(dto.getDiscountPrice()));
        upwholeprice.setText(String.valueOf(dto.getWholePrice()));

        // Set batch number in combo box
        if (dto.getBatchNo() != null && !dto.getBatchNo().isEmpty()) {
            upbatchno.setValue(dto.getBatchNo());
        } else {
            upbatchno.getSelectionModel().selectFirst(); // Select first item if no batch
        }

        // Set the date from the current DTO
        if (dto.getGrnDate() != null) {
            date.setValue(dto.getGrnDate());
        } else {
            date.setValue(LocalDate.now());
        }
    }

    @FXML
    public void updateGrn(ActionEvent event) {
        try {
            // Validate required fields
            if (upitemcode.getText().isEmpty() || upitemname.getText().isEmpty() ||
                    upsupplier.getText().isEmpty() || upbatchno.getValue() == null ||
                    date.getValue() == null) {
                showAlert("Validation Error", "Please fill all required fields including date");
                return;
            }

            // Create updated DTO
            GrnDTO updatedDto = new GrnDTO();
            updatedDto.setId(currentDto.getId());
            updatedDto.setItemCode(upitemcode.getText());
            updatedDto.setItemName(upitemname.getText());
            updatedDto.setSupplier(upsupplier.getText());
            updatedDto.setBillRefNo(upbillrefno.getText());
            updatedDto.setBatchNo(upbatchno.getValue());
            updatedDto.setGrnDate(date.getValue()); // Get date from date picker

            // Parse quantity and other numeric values
            try {
                updatedDto.setQuantity(Integer.parseInt(upquantity.getText()));
                updatedDto.setNetPrice(Double.parseDouble(upnetprice.getText()));
                updatedDto.setBuyingCost(Double.parseDouble(upbuyingcost.getText()));
                updatedDto.setBuyDiscount(Double.parseDouble(upbuydiscount.getText()));
                updatedDto.setTotalCost(Double.parseDouble(uptotalcost.getText()));
                updatedDto.setLabelPrice(Double.parseDouble(uplabelprice.getText()));
                updatedDto.setDiscountPrice(Double.parseDouble(updiscountprice.getText()));
                updatedDto.setWholePrice(Double.parseDouble(upwholeprice.getText()));
            } catch (NumberFormatException e) {
                showAlert("Number Error", "Please enter valid numbers for quantity and price fields");
                return;
            }

            // Call service to update
            boolean success = service.updateGrn(updatedDto);

            if (success) {
                showAlert("Success", "GRN updated successfully!");
                // Close the update window
                ((Stage) updateaction.getScene().getWindow()).close();
            } else {
                showAlert("Error", "Failed to update GRN");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to update GRN: " + e.getMessage());
        }
    }

    private double parseDouble(String value) throws NumberFormatException {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        return Double.parseDouble(value.trim());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}