package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.beans.value.ObservableValue;
import lk.webpoint.dto.CategoryDTO;
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.service.CategoryService;
import lk.webpoint.service.ItemService;
import lk.webpoint.util.SinhalaTransliterator;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

public class ItemAddConroller implements Initializable {
    public TextField itemcode;
    public TextField itemname;
    public TextField itemnamesinhala; // New field for Sinhala input
    public TextField barcode;
    public TextField labelprice;
    public TextField customerdiscount;
    public TextField wholediscount;
    public TextField wholeprice;
    public TextField netprice;
    public ComboBox<String> category;
    public ComboBox<String> unit;
    public Button additembtn;
    public ComboBox<String> batchno;
    public TextField customerdiscountpr;
    public TextField wholediscountpr;

    private final ItemService itemService = new ItemService();
    private final CategoryService categoryService = new CategoryService();

    // Variables for barcode reader detection
    private final StringBuilder barcodeBuffer = new StringBuilder();
    private long lastKeyTime = 0;
    private static final long BARCODE_READ_DELAY = 100; // milliseconds between key presses
    private static final int MIN_BARCODE_LENGTH = 8; // Minimum barcode length

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            // Load categories
            List<CategoryDTO> categories = categoryService.getAlCategory();
            ObservableList<String> categoryNames = FXCollections.observableArrayList();
            for (CategoryDTO cat : categories) {
                categoryNames.add(cat.getName());
            }
            category.setItems(categoryNames);

            // Set up listeners for auto-calculation
            setupCalculationListeners();

            // Set up Sinhala transliteration listener
            setupSinhalaTransliteration();

            // Set up barcode reader detection
            setupBarcodeReaderDetection();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load categories").show();
        }

        // Set units and batches
        unit.setItems(FXCollections.observableArrayList("Packet", "Bottle", "KG"));
        batchno.setItems(FXCollections.observableArrayList("Batch 1", "Batch 2"));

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
                        // Look up item by barcode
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
        // Implement logic to look up item details by barcode
        try {
            ItemDTO existingItem = itemService.getItemByBarcode(barcodeValue);
            if (existingItem != null) {
                // Populate fields with existing item data
                itemcode.setText(existingItem.getItemCode() != null ? existingItem.getItemCode() : "");
                itemname.setText(existingItem.getName() != null ? existingItem.getName() : "");
                labelprice.setText(String.valueOf(existingItem.getLabelPrice()));
                customerdiscount.setText(String.valueOf(existingItem.getCustomerDiscount()));
                wholediscount.setText(String.valueOf(existingItem.getWholeDiscount()));
                wholeprice.setText(String.valueOf(existingItem.getWholePrice()));
                netprice.setText(String.valueOf(existingItem.getNetPrice()));

                // Select the appropriate category, unit, and batch if they exist
                if (existingItem.getCategoryName() != null) {
                    category.getSelectionModel().select(existingItem.getCategoryName());
                }
                if (existingItem.getUnit() != null) {
                    unit.getSelectionModel().select(existingItem.getUnit());
                }
                if (existingItem.getBatchno() != null) {
                    batchno.getSelectionModel().select(existingItem.getBatchno());
                }

                new Alert(Alert.AlertType.INFORMATION, "Item found with barcode: " + barcodeValue).show();
            } else {
                // Clear other fields if no item found (except barcode)
                itemcode.clear();
                itemname.clear();
                itemnamesinhala.clear();
                labelprice.clear();
                customerdiscount.clear();
                customerdiscountpr.clear();
                wholediscount.clear();
                wholediscountpr.clear();
                wholeprice.clear();
                netprice.clear();
                category.getSelectionModel().clearSelection();
                unit.getSelectionModel().clearSelection();
                batchno.getSelectionModel().clearSelection();

                // Keep focus on barcode field for new entry
                Platform.runLater(() -> barcode.requestFocus());

                new Alert(Alert.AlertType.INFORMATION, "New barcode detected. Please enter item details.").show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error looking up item by barcode: " + e.getMessage()).show();
        }
    }

    private void setupSinhalaTransliteration() {
        itemnamesinhala.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                String sinhalaText = SinhalaTransliterator.transliterate(newValue);
                itemname.setText(sinhalaText);
            } else {
                itemname.clear();
            }
        });
    }

    private void setupCalculationListeners() {
        // Listener for customer discount (calculates net price)
        customerdiscount.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            calculateNetPrice();
        });

        // Listener for wholesale discount (calculates wholesale price)
        wholediscount.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            calculateWholesalePrice();
        });

        // Listener for label price (recalculates both when changed)
        labelprice.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            calculateDiscountFromPercentage();
            calculateNetPrice();
            calculateWholesalePrice();
        });

        // New listener for customer discount percentage
        customerdiscountpr.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            calculateDiscountFromPercentage();
        });

        // New listener for wholesale discount percentage
        wholediscountpr.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            calculateDiscountFromPercentage();
        });
    }

    private void calculateDiscountFromPercentage() {
        try {
            if (!labelprice.getText().isEmpty()) {
                double labelPrice = Double.parseDouble(labelprice.getText());

                // Calculate customer discount from percentage
                if (!customerdiscountpr.getText().isEmpty()) {
                    double customerDiscountPr = Double.parseDouble(customerdiscountpr.getText());
                    double customerDiscount = labelPrice * (customerDiscountPr / 100);
                    customerdiscount.setText(String.format("%.2f", customerDiscount));
                }

                // Calculate wholesale discount from percentage
                if (!wholediscountpr.getText().isEmpty()) {
                    double wholeDiscountPr = Double.parseDouble(wholediscountpr.getText());
                    double wholeDiscount = labelPrice * (wholeDiscountPr / 100);
                    wholediscount.setText(String.format("%.2f", wholeDiscount));
                }

                // Recalculate net and wholesale prices
                calculateNetPrice();
                calculateWholesalePrice();
            }
        } catch (NumberFormatException e) {
            // Ignore invalid inputs
        }
    }

    private void calculateNetPrice() {
        try {
            if (!labelprice.getText().isEmpty() && !customerdiscount.getText().isEmpty()) {
                double labelPrice = Double.parseDouble(labelprice.getText());
                double customerDiscount = Double.parseDouble(customerdiscount.getText());
                double netPrice = labelPrice - customerDiscount;
                netprice.setText(String.format("%.2f", netPrice));
            }
        } catch (NumberFormatException e) {
            // Ignore invalid inputs
        }
    }

    private void calculateWholesalePrice() {
        try {
            if (!labelprice.getText().isEmpty() && !wholediscount.getText().isEmpty()) {
                double labelPrice = Double.parseDouble(labelprice.getText());
                double wholeDiscount = Double.parseDouble(wholediscount.getText());
                double wholesalePrice = labelPrice - wholeDiscount;
                wholeprice.setText(String.format("%.2f", wholesalePrice));
            }
        } catch (NumberFormatException e) {
            // Ignore invalid inputs
        }
    }

    public void additemaction(ActionEvent actionEvent) {
        try {
            // Validate required fields
            if (itemcode.getText().isEmpty() || itemname.getText().isEmpty() || barcode.getText().isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Item Code, Name, and Barcode are required fields").show();
                return;
            }

            // Validate that calculated fields match what was entered
            validateCalculatedFields();

            ItemDTO dto = new ItemDTO(
                    0,
                    itemcode.getText(),
                    itemname.getText(), // This will contain the Sinhala text
                    barcode.getText(),
                    Double.parseDouble(labelprice.getText()),
                    Double.parseDouble(customerdiscount.getText()),
                    Double.parseDouble(wholediscount.getText()),
                    Double.parseDouble(wholeprice.getText()),
                    Double.parseDouble(netprice.getText()),
                    category.getValue(),
                    unit.getValue(),
                    batchno.getValue()
            );

            boolean result = itemService.addItem(dto);

            if (result) {
                new Alert(Alert.AlertType.INFORMATION, "Item added successfully").show();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to add item").show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Invalid input: " + e.getMessage()).show();
        }
    }

    private void validateCalculatedFields() throws Exception {
        // Verify net price calculation
        if (!labelprice.getText().isEmpty() && !customerdiscount.getText().isEmpty()) {
            double expectedNet = Double.parseDouble(labelprice.getText()) - Double.parseDouble(customerdiscount.getText());
            double actualNet = Double.parseDouble(netprice.getText());
            if (Math.abs(expectedNet - actualNet) > 0.01) {
                throw new Exception("Net price doesn't match calculation");
            }
        }

        // Verify wholesale price calculation
        if (!labelprice.getText().isEmpty() && !wholediscount.getText().isEmpty()) {
            double expectedWhole = Double.parseDouble(labelprice.getText()) - Double.parseDouble(wholediscount.getText());
            double actualWhole = Double.parseDouble(wholeprice.getText());
            if (Math.abs(expectedWhole - actualWhole) > 0.01) {
                throw new Exception("Wholesale price doesn't match calculation");
            }
        }
    }

    private void clearFields() {
        itemcode.clear();
        itemname.clear();
        itemnamesinhala.clear(); // Clear Sinhala input field too
        barcode.clear();
        labelprice.clear();
        customerdiscount.clear();
        customerdiscountpr.clear();
        wholediscount.clear();
        wholediscountpr.clear();
        wholeprice.clear();
        netprice.clear();
        category.getSelectionModel().clearSelection();
        unit.getSelectionModel().clearSelection();
        batchno.getSelectionModel().clearSelection();

        // Set focus back to barcode field for next scan
        Platform.runLater(() -> barcode.requestFocus());
    }
}