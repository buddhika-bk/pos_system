package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.dto.BillMasterDTO;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.entity.BillItems;
import lk.webpoint.service.BillItemsService;
import lk.webpoint.service.BillMasterService;
import lk.webpoint.service.GrnService;

import java.sql.SQLException;
import java.util.List;

public class BillRePrintController {
    public Button checkbtn;
    public TextField billid;
    public TextField itemquntity;
    public TextField totalprice;
    public TextField discountprice;
    public TextField exchange;
    public TextField netprice;
    public Button printbtn;
    public TableView<BillItemDTO> billitemtable;
    public TableColumn<BillItemDTO, Integer> nooflist;
    public TableColumn<BillItemDTO, String> itemlist;
    public TableColumn<BillItemDTO, Integer> quntitylist;
    public TableColumn<BillItemDTO, Double> unitpricelist;
    public TableColumn<BillItemDTO, Double> discountlist;
    public TableColumn<BillItemDTO, Double> ourpricelist;
    public TableColumn<BillItemDTO, Double> wholepricelist;
    public TableColumn<BillItemDTO, Double> totalpricelist;
    public TableColumn<BillItemDTO, String> actionbtnlist;
    public ComboBox<String> customerdh;
    public DatePicker billdate;
    public ComboBox<String> paymethod;
    public Button eprintbtn;
    public TextField returnitem;
    public TextField returnquntity;
    public Button returnbtn;

    private ObservableList<BillItemDTO> billItemList = FXCollections.observableArrayList();
    private BillMasterService billMasterService = new BillMasterService();
    private BillItemsService billItemsService = new BillItemsService();
    private GrnService grnService = new GrnService();
    private String currentBillId = "";

    public void initialize() {
        // Initialize table columns
        nooflist.setCellValueFactory(new PropertyValueFactory<>("itemNo"));
        itemlist.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        quntitylist.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitpricelist.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        discountlist.setCellValueFactory(new PropertyValueFactory<>("discount"));
        ourpricelist.setCellValueFactory(new PropertyValueFactory<>("ourPrice"));
        totalpricelist.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        // Initialize payment method combobox
        paymethod.getItems().addAll("CASH", "CARD", "MIXED");

        // Set up table selection listener for return process
        billitemtable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                returnitem.setText(newSelection.getItemName());
                returnquntity.setText(String.valueOf(newSelection.getQuantity()));
            }
        });
    }

    public void billidcheck(ActionEvent actionEvent) {
        String billId = billid.getText().trim();

        if (billId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a Bill ID");
            return;
        }

        try {
            // Get bill master details
            BillMasterDTO billMaster = billMasterService.getBillMasterById(billId);

            if (billMaster == null) {
                showAlert(Alert.AlertType.ERROR, "Not Found", "Bill ID not found in the system");
                clearFields();
                return;
            }

            currentBillId = billId;

            // Load bill master data
            loadBillMasterData(billMaster);

            // Load bill items
            loadBillItems(billId);

            showAlert(Alert.AlertType.INFORMATION, "Success", "Bill details loaded successfully");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load bill details: " + e.getMessage());
            clearFields();
        }
    }

    private void loadBillMasterData(BillMasterDTO billMaster) {
        // Customer name
        customerdh.getItems().clear();
        customerdh.getItems().add(billMaster.getCustomerName());
        customerdh.setValue(billMaster.getCustomerName());

        // Bill date
        billdate.setValue(billMaster.getBillDate());

        // Item quantity
        itemquntity.setText(String.valueOf(billMaster.getItemQuantity()));

        // Prices
        totalprice.setText(String.format("%.2f", billMaster.getTotalPrice()));
        discountprice.setText(String.format("%.2f", billMaster.getDiscountPrice()));
        exchange.setText(String.format("%.2f", billMaster.getExchange()));
        netprice.setText(String.format("%.2f", billMaster.getNetPrice()));

        // Payment method
        paymethod.setValue(billMaster.getPaymentMethod());
    }

    private void loadBillItems(String billId) {
        try {
            List<BillItems> billItems = billItemsService.getBillItemsByBillId(billId);
            billItemList.clear();

            int itemNo = 1;
            for (BillItems item : billItems) {
                BillItemDTO dto = new BillItemDTO(
                        itemNo++,
                        item.getItemName(),
                        item.getItemCode(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getDiscount(),
                        item.getOurPrice(),
                        item.getTotalPrice()
                );
                billItemList.add(dto);
            }

            billitemtable.setItems(billItemList);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load bill items: " + e.getMessage());
        }
    }

    private void clearFields() {
        customerdh.getItems().clear();
        customerdh.setValue(null);
        billdate.setValue(null);
        itemquntity.clear();
        totalprice.clear();
        discountprice.clear();
        exchange.clear();
        netprice.clear();
        paymethod.setValue(null);
        billItemList.clear();
        billitemtable.setItems(null);
        returnitem.clear();
        returnquntity.clear();
        currentBillId = "";
    }

    public void printbtnaction(ActionEvent actionEvent) {
        if (currentBillId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please load a bill first");
            return;
        }

        // Here you would implement your print logic
        // For now, just show a confirmation message
        showAlert(Alert.AlertType.INFORMATION, "Print", "Printing bill: " + currentBillId);

        // TODO: Implement actual print logic using printer APIs
        // This could involve generating a printable document or report
    }

    public void eprintbtnaction(ActionEvent actionEvent) {
        if (currentBillId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please load a bill first");
            return;
        }

        // Here you would implement your e-print logic (PDF generation, email, etc.)
        showAlert(Alert.AlertType.INFORMATION, "E-Print", "Generating electronic copy for bill: " + currentBillId);

        // TODO: Implement e-print logic (PDF generation, save to file, email, etc.)
    }

    public void billreturn(ActionEvent actionEvent) {
        if (currentBillId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please load a bill first");
            return;
        }

        String itemName = returnitem.getText().trim();
        String quantityStr = returnquntity.getText().trim();

        if (itemName.isEmpty() || quantityStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error",
                    "Please select an item from the table or enter item details");
            return;
        }

        try {
            int returnQuantity = Integer.parseInt(quantityStr);

            if (returnQuantity <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation Error",
                        "Return quantity must be greater than 0");
                return;
            }

            // Get selected item from table
            BillItemDTO selectedItem = billitemtable.getSelectionModel().getSelectedItem();

            if (selectedItem == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Error",
                        "Please select an item from the table");
                return;
            }

            if (returnQuantity > selectedItem.getQuantity()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error",
                        "Return quantity cannot exceed original purchase quantity");
                return;
            }

            // Process the return - update GRN quantity
            boolean success = processReturn(itemName, returnQuantity, selectedItem.getItemCode());

            if (success) {
                // Update the bill item quantity in the table
                updateBillItemQuantity(itemName, returnQuantity, selectedItem.getItemCode());

                // Show success message
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        String.format("Successfully returned %d units of %s. Stock updated.",
                                returnQuantity, itemName));

                // Clear return fields
                returnitem.clear();
                returnquntity.clear();
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Please enter a valid number for quantity");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to process return: " + e.getMessage());
        }
    }
    private boolean processReturn(String itemName, int returnQuantity, String itemCode) {
        try {
            System.out.println("=== Starting Return Process ===");
            System.out.println("Item Name: " + itemName);
            System.out.println("Return Quantity: " + returnQuantity);
            System.out.println("Item Code: " + itemCode);
            System.out.println("Bill ID: " + currentBillId);

            // Get GRN item by name - use the new method that returns List
            System.out.println("Searching for GRN item: " + itemName);

            // Try to get GRN items by exact name first
            List<GrnDTO> grnItems = grnService.getGrnsByExactItemName(itemName);
            System.out.println("Exact match found: " + (grnItems != null ? grnItems.size() : 0) + " items");

            // If no exact match, try partial match
            if (grnItems == null || grnItems.isEmpty()) {
                System.out.println("No exact match, trying partial match...");
                grnItems = grnService.getGrnsByItemName(itemName);
                System.out.println("Partial match found: " + (grnItems != null ? grnItems.size() : 0) + " items");
            }

            if (grnItems == null || grnItems.isEmpty()) {
                System.out.println("ERROR: No items found in inventory with name: " + itemName);
                showAlert(Alert.AlertType.ERROR, "Item Not Found",
                        "Item '" + itemName + "' not found in inventory database.");
                return false;
            }

            // Use the first matching item
            GrnDTO grnItem = grnItems.get(0);
            System.out.println("Found item: " + grnItem.getItemName());
            System.out.println("Item ID: " + grnItem.getId());
            System.out.println("Current quantity: " + grnItem.getQuantity());
            System.out.println("Item Code in GRN: " + grnItem.getItemCode());

            // Check if item codes match
            if (!itemCode.equals(grnItem.getItemCode())) {
                System.out.println("WARNING: Item codes don't match!");
                System.out.println("Bill item code: " + itemCode);
                System.out.println("GRN item code: " + grnItem.getItemCode());
                // For now, we'll continue but you might want to handle this differently
            }

            // Calculate new quantity
            int newQuantity = grnItem.getQuantity() + returnQuantity;
            System.out.println("New quantity after return: " + newQuantity);

            // Update GRN quantity
            System.out.println("Updating GRN quantity...");
            boolean grnUpdated = grnService.updateGrnQuantity(grnItem.getId(), newQuantity);

            if (!grnUpdated) {
                System.out.println("ERROR: Failed to update GRN quantity");
                showAlert(Alert.AlertType.ERROR, "Update Failed",
                        "Failed to update inventory quantity for " + itemName);
                return false;
            }

            System.out.println("GRN updated successfully");

            // Update bill item quantity
            System.out.println("Updating bill item quantity...");
            boolean billUpdated = billItemsService.updateBillItemAfterReturn(
                    currentBillId, itemCode, returnQuantity);

            if (!billUpdated) {
                System.out.println("WARNING: Failed to update bill item, but GRN was updated");
                // We might want to rollback the GRN update here
                // For now, show a warning
                showAlert(Alert.AlertType.WARNING, "Partial Success",
                        "Inventory updated but could not update bill record. " +
                                "Please contact administrator to fix bill data.");
                // Still return true since the main inventory update succeeded
            }

            System.out.println("=== Return Process Completed Successfully ===");
            return true;

        } catch (Exception e) {
            System.out.println("EXCEPTION in return process: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "System Error",
                    "An error occurred during return process: " + e.getMessage());
            return false;
        }
    }
    private void updateBillItemQuantity(String itemName, int returnedQuantity, String itemCode) {
        for (BillItemDTO item : billItemList) {
            if (item.getItemName().equals(itemName) && item.getItemCode().equals(itemCode)) {
                int newQuantity = item.getQuantity() - returnedQuantity;
                item.setQuantity(newQuantity);
                item.setTotalPrice(item.getUnitPrice() * newQuantity);

                // Refresh table
                billitemtable.refresh();

                // Update total bill summary if needed
                updateBillSummary();
                break;
            }
        }
    }

    private void updateBillSummary() {
        try {
            // Recalculate total quantity and prices
            int totalQuantity = billItemsService.getTotalItemQuantity(currentBillId);
            double totalPrice = billItemsService.getTotalBillAmount(currentBillId);

            // Update fields
            itemquntity.setText(String.valueOf(totalQuantity));

            // Recalculate other prices based on the total
            try {
                double discount = Double.parseDouble(discountprice.getText());
                double exchangeAmount = Double.parseDouble(exchange.getText());
                double netPriceValue = totalPrice - discount + exchangeAmount;

                totalprice.setText(String.format("%.2f", totalPrice));
                netprice.setText(String.format("%.2f", netPriceValue));
            } catch (NumberFormatException e) {
                // If we can't parse the other values, just update total price
                totalprice.setText(String.format("%.2f", totalPrice));
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Don't show alert for this as it's just UI update
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}