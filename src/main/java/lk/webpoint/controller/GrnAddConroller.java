package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.service.ItemService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class GrnAddConroller implements Initializable {
    @FXML public TextField itemcode;
    @FXML public Button adgrnbtn;
    @FXML public TextField itemname;
    @FXML public TextField supplier;
    @FXML public TextField billrefno;
    @FXML public TextField quntity;
    @FXML public TextField netprice;
    @FXML public TextField buyingcost;
    @FXML public TextField buydiscount;
    @FXML public TextField totalcost;
    @FXML public TextField labelprice;
    @FXML public TextField discountprice;
    @FXML public TextField wholeprice;
    @FXML public ComboBox<String> batchno;
    @FXML public DatePicker grndate;
    @FXML public TextField barcode;
    @FXML public DatePicker grnexpire; // This is the expire date field

    private final GrnService grnService = new GrnService();
    private final ItemService itemService = new ItemService();

    // Variables for barcode reader detection
    private final StringBuilder barcodeBuffer = new StringBuilder();
    private long lastKeyTime = 0;
    private static final long BARCODE_READ_DELAY = 100; // milliseconds between key presses
    private static final int MIN_BARCODE_LENGTH = 8; // Minimum barcode length

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Set today's date as default
        grndate.setValue(LocalDate.now());

        // Initialize batch numbers in the ComboBox
        ObservableList<String> batchNumbers = FXCollections.observableArrayList(
                "Batch 1",
                "Batch 2"
        );
        batchno.setItems(batchNumbers);

        // Add key pressed listener to itemcode field
        itemcode.setOnKeyPressed(this::handleItemCodeEnterKey);

        // Add listeners for buying cost and discount auto-calculation
        buyingcost.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalCost());
        buydiscount.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalCost());

        // Add listeners for net price auto-calculation (label price - discount price)
        labelprice.textProperty().addListener((obs, oldVal, newVal) -> calculateNetPrice());
        discountprice.textProperty().addListener((obs, oldVal, newVal) -> calculateNetPrice());

        // Set up barcode reader detection
        setupBarcodeReaderDetection();

        // Set focus to barcode field initially
        Platform.runLater(() -> barcode.requestFocus());
    }

    private void setupBarcodeReaderDetection() {
        // Add key event filter to the barcode field to detect barcode scanner input
        barcode.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            long currentTime = System.currentTimeMillis();

            // Check if this is likely from a barcode scanner (quick successive key presses)
            if (currentTime - lastKeyTime > BARCODE_READ_DELAY) {
                barcodeBuffer.setLength(0); // Reset buffer if time between keys is too long
            }

            lastKeyTime = currentTime;

            // Handle Enter key (typically sent by barcode scanners at the end)
            if (event.getCode() == KeyCode.ENTER) {
                event.consume(); // Prevent default handling

                String scannedBarcode = barcodeBuffer.toString();
                if (scannedBarcode.length() >= MIN_BARCODE_LENGTH) {
                    // Update the barcode field on the JavaFX Application Thread
                    Platform.runLater(() -> {
                        barcode.setText(scannedBarcode);
                        // Look up item by barcode and populate fields
                        lookupItemByBarcode(scannedBarcode);
                    });
                }
                barcodeBuffer.setLength(0); // Clear buffer after processing
            } else if (event.getCode().isDigitKey() || event.getCode().isLetterKey()) {
                // Append character to buffer
                barcodeBuffer.append(event.getText());
            }
        });
    }

    private void lookupItemByBarcode(String barcodeValue) {
        try {
            ItemDTO existingItem = itemService.getItemByBarcode(barcodeValue);
            if (existingItem != null) {
                // Populate fields with existing item data
                itemcode.setText(existingItem.getItemCode() != null ? existingItem.getItemCode() : "");
                itemname.setText(existingItem.getName() != null ? existingItem.getName() : "");
                labelprice.setText(String.valueOf(existingItem.getLabelPrice()));
                discountprice.setText(String.valueOf(existingItem.getCustomerDiscount()));
                wholeprice.setText(String.valueOf(existingItem.getWholePrice()));
                netprice.setText(String.valueOf(existingItem.getNetPrice()));

                // Trigger net price calculation after setting values
                calculateNetPrice();

                // Set focus to quantity field for user input
                Platform.runLater(() -> quntity.requestFocus());

                new Alert(Alert.AlertType.INFORMATION, "Item found with barcode: " + barcodeValue).show();
            } else {
                // Clear item fields if no item found
                clearItemFields();

                // Keep focus on barcode field for new entry
                Platform.runLater(() -> barcode.requestFocus());

                new Alert(Alert.AlertType.WARNING, "Item not found with barcode: " + barcodeValue + ". Please enter item details manually.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error looking up item by barcode: " + e.getMessage()).show();
        }
    }

    private void handleItemCodeEnterKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            String itemCode = itemcode.getText().trim();
            if (!itemCode.isEmpty()) {
                fetchItemDetails(itemCode);
            }
        }
    }

    private void calculateTotalCost() {
        try {
            double cost = buyingcost.getText().isEmpty() ? 0 : Double.parseDouble(buyingcost.getText());
            double discount = buydiscount.getText().isEmpty() ? 0 : Double.parseDouble(buydiscount.getText());

            double total = cost - discount;
            totalcost.setText(String.format("%.2f", total));
        } catch (NumberFormatException e) {
            // Ignore invalid number formats
            totalcost.clear();
        }
    }

    private void calculateNetPrice() {
        try {
            double labelPriceValue = labelprice.getText().isEmpty() ? 0 : Double.parseDouble(labelprice.getText());
            double discountValue = discountprice.getText().isEmpty() ? 0 : Double.parseDouble(discountprice.getText());

            double netPriceValue = labelPriceValue - discountValue;
            netprice.setText(String.format("%.2f", netPriceValue));
        } catch (NumberFormatException e) {
            // Ignore invalid number formats
            netprice.clear();
        }
    }

    private void fetchItemDetails(String itemCode) {
        try {
            ItemDTO item = itemService.getItemByCode(itemCode);
            if (item != null) {
                // Auto-fill the item details
                Platform.runLater(() -> {
                    itemname.setText(item.getName());
                    labelprice.setText(String.format("%.2f", item.getLabelPrice()));
                    discountprice.setText(String.format("%.2f", item.getCustomerDiscount()));
                    // Net price will be auto-calculated by the listener
                    wholeprice.setText(String.format("%.2f", item.getWholePrice()));
                    netprice.setText(String.format("%.2f", item.getNetPrice()));

                    // Also populate barcode field if available
                    if (item.getBarcode() != null && !item.getBarcode().isEmpty()) {
                        barcode.setText(item.getBarcode());
                    }

                    // Trigger net price calculation after setting values
                    calculateNetPrice();

                    // Set focus to quantity field
                    quntity.requestFocus();
                });
            } else {
                Platform.runLater(() -> {
                    clearItemFields();
                    new Alert(Alert.AlertType.WARNING, "Item not found with code: " + itemCode).show();
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> {
                new Alert(Alert.AlertType.ERROR, "Error fetching item details: " + e.getMessage()).show();
            });
        }
    }

    private void clearItemFields() {
        itemcode.clear();
        itemname.clear();
        labelprice.clear();
        discountprice.clear();
        netprice.clear();
        wholeprice.clear();
        barcode.clear();
    }

    public GrnDTO collectData() {
        return new GrnDTO(
                0, // ID for new GRN
                itemcode.getText(),
                itemname.getText(),
                supplier.getText(),
                billrefno.getText(),
                getIntValue(quntity.getText()),
                getDoubleValue(netprice.getText()),
                getDoubleValue(buyingcost.getText()),
                getDoubleValue(buydiscount.getText()),
                getDoubleValue(totalcost.getText()),
                getDoubleValue(labelprice.getText()),
                getDoubleValue(discountprice.getText()),
                getDoubleValue(wholeprice.getText()),
                batchno.getValue(),
                grndate.getValue(),
                barcode.getText(),
                grnexpire.getValue() // Added expire date
        );
    }

    private int getIntValue(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double getDoubleValue(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public void addgrnaction(ActionEvent actionEvent) {
        try {
            GrnDTO grnDTO = collectData();

            // Validate required fields
            if (grnDTO.getItemCode().isEmpty() || grnDTO.getItemName().isEmpty() ||
                    grnDTO.getSupplier().isEmpty() || grnDTO.getBillRefNo().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please fill in all required fields").show();
                return;
            }

            // Validate date field
            if (grnDTO.getGrnDate() == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a GRN date").show();
                return;
            }

            // Validate numeric fields
            if (grnDTO.getQuantity() <= 0 || grnDTO.getNetPrice() <= 0 ||
                    grnDTO.getLabelPrice() <= 0) {
                new Alert(Alert.AlertType.WARNING, "Quantity and prices must be greater than zero").show();
                return;
            }

            boolean isGrnSaved = grnService.addGrn(grnDTO);
            if (isGrnSaved) {
                new Alert(Alert.AlertType.INFORMATION, "GRN Added Successfully").show();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to save GRN").show();
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Invalid number format in quantity or price fields").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error saving GRN: " + e.getMessage()).show();
        }
    }

    private void clearFields() {
        itemcode.clear();
        itemname.clear();
        supplier.clear();
        billrefno.clear();
        quntity.clear();
        netprice.clear();
        buyingcost.clear();
        buydiscount.clear();
        totalcost.clear();
        labelprice.clear();
        discountprice.clear();
        wholeprice.clear();
        barcode.clear();
        batchno.getSelectionModel().clearSelection();
        grndate.setValue(LocalDate.now()); // Reset to today's date
        grnexpire.setValue(null); // Clear expire date

        // Set focus back to barcode field for next scan
        Platform.runLater(() -> barcode.requestFocus());
    }
}