package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.service.ItemService;

public class ItemUpdateConroller {
    @FXML public TextField itemcodeup;
    @FXML public Button updatebtn;
    @FXML public TextField itemnameup;
    @FXML public TextField barcodeup;
    @FXML public TextField labelpriceup;
    @FXML public TextField customerdiscountup;
    @FXML public TextField wholediscountup;
    @FXML public TextField wholepriceup;
    @FXML public TextField netpriceup;
    @FXML public ComboBox<String> categoryup;
    @FXML public ComboBox<String> unitup;
    @FXML public ComboBox<String> batchnoup;

    private ItemDTO currentItem;
    private final ItemService itemService = new ItemService();

    public void setItemData(ItemDTO item) {
        this.currentItem = item;
        // Populate fields with item data
        itemcodeup.setText(item.getItemCode());
        itemnameup.setText(item.getName());
        barcodeup.setText(item.getBarcode());
        labelpriceup.setText(String.valueOf(item.getLabelPrice()));
        customerdiscountup.setText(String.valueOf(item.getCustomerDiscount()));
        wholediscountup.setText(String.valueOf(item.getWholeDiscount()));
        wholepriceup.setText(String.valueOf(item.getWholePrice()));
        netpriceup.setText(String.valueOf(item.getNetPrice()));
        categoryup.setValue(item.getCategoryName());
        unitup.setValue(item.getUnit());
        batchnoup.setValue(item.getBatchno());

        // TODO: Load combo box options if needed
    }

    @FXML
    public void updateaction(ActionEvent actionEvent) {
        try {
            // Create updated item DTO
            ItemDTO updatedItem = new ItemDTO();
            updatedItem.setId(currentItem.getId());
            updatedItem.setItemCode(itemcodeup.getText());
            updatedItem.setName(itemnameup.getText());
            updatedItem.setBarcode(barcodeup.getText());
            updatedItem.setLabelPrice(Double.parseDouble(labelpriceup.getText()));
            updatedItem.setCustomerDiscount(Double.parseDouble(customerdiscountup.getText()));
            updatedItem.setWholeDiscount(Double.parseDouble(wholediscountup.getText()));
            updatedItem.setWholePrice(Double.parseDouble(wholepriceup.getText()));
            updatedItem.setNetPrice(Double.parseDouble(netpriceup.getText()));
            updatedItem.setCategoryName(categoryup.getValue());
            updatedItem.setUnit(unitup.getValue());
            updatedItem.setBatchno(batchnoup.getValue());

            // Update in database
            boolean success = itemService.updateItem(updatedItem);

            if (success) {
                showAlert("Item updated successfully!");
                // Close the update window
                ((Stage) updatebtn.getScene().getWindow()).close();
            } else {
                showAlert("Failed to update item");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error: " + e.getMessage());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.show();
    }
}