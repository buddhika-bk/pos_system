package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.dto.GrnSupplyDTO;
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.dto.SupplierDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.service.GrnSupplyService;
import lk.webpoint.service.ItemService;
import lk.webpoint.service.SupplierService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class GrnAddConroller implements Initializable {
    @FXML public TextField itemcode;
    @FXML public Button adgrnbtn;
    @FXML public TextField itemname;
    @FXML public ComboBox<String> supplier;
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
    @FXML public DatePicker grnexpire;
    @FXML public Button addsupplierbtn;
    @FXML public ComboBox<String> paymethod;
    @FXML public TableView<GrnTableItem> grnitemtable;
    @FXML public TableColumn<GrnTableItem, String> name;
    @FXML public TableColumn<GrnTableItem, Integer> itemquantity;
    @FXML public TableColumn<GrnTableItem, Double> itemtotalcost;
    @FXML public TableColumn<GrnTableItem, Double> itemlabelprice;
    @FXML public TableColumn<GrnTableItem, Double> itemwholeprice;
    @FXML public TableColumn<GrnTableItem, Double> price;
    @FXML public TableColumn<GrnTableItem, LocalDate> itemexpiredate;
    @FXML public TextField cash;
    @FXML public TextField card;
    @FXML public Label totalItemsLabel;
    @FXML public Label totalCostLabel;

    private final GrnService grnService = new GrnService();
    private final ItemService itemService = new ItemService();
    private final SupplierService supplierService = new SupplierService();
    private final GrnSupplyService grnSupplyService = new GrnSupplyService();

    // ObservableList to hold table data
    private final ObservableList<GrnTableItem> tableData = FXCollections.observableArrayList();

    // Variables for barcode reader detection
    private final StringBuilder barcodeBuffer = new StringBuilder();
    public Button printbtn;
    public Button eprintbtn;
    private long lastKeyTime = 0;
    private static final long BARCODE_READ_DELAY = 100;
    private static final int MIN_BARCODE_LENGTH = 8;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Set today's date as default
        grndate.setValue(LocalDate.now());

        // Initialize batch numbers in the ComboBox
        ObservableList<String> batchNumbers = FXCollections.observableArrayList(
                "Batch 1",
                "Batch 2",
                "Batch 3",
                "Batch 4",
                "Batch 5"
        );
        batchno.setItems(batchNumbers);

        // Initialize payment methods
        initializePaymentMethods();

        // Initialize table
        initializeTable();

        // Load suppliers from database
        loadSuppliers();

        // Add key pressed listener to itemcode field
        itemcode.setOnKeyPressed(this::handleItemCodeEnterKey);

        // Add listeners for buying cost, discount and quantity auto-calculation
        buyingcost.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalCost());
        buydiscount.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalCost());
        quntity.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalCost());

        // Add listeners for net price auto-calculation (label price - discount price)
        labelprice.textProperty().addListener((obs, oldVal, newVal) -> calculateNetPrice());
        discountprice.textProperty().addListener((obs, oldVal, newVal) -> calculateNetPrice());

        // Add listener for payment method change to show/hide cash/card fields
        paymethod.valueProperty().addListener((obs, oldVal, newVal) -> handlePaymentMethodChange(newVal));

        // Add listener for cash/card field changes
        cash.textProperty().addListener((obs, oldVal, newVal) -> validatePaymentAmounts());
        card.textProperty().addListener((obs, oldVal, newVal) -> validatePaymentAmounts());

        // Set up barcode reader detection
        setupBarcodeReaderDetection();

        // Set focus to barcode field initially
        Platform.runLater(() -> barcode.requestFocus());
    }

    // Handle payment method change
    private void handlePaymentMethodChange(String paymentMethod) {
        if (paymentMethod != null) {
            switch (paymentMethod) {
                case "Cash":
                    cash.setDisable(false);
                    card.setDisable(true);
                    card.clear();
                    break;
                case "Card Payment":
                    cash.setDisable(true);
                    card.setDisable(false);
                    cash.clear();
                    break;
                case "Bank Transfer":
                case "Credit Payment":
                case "Other":
                    cash.setDisable(false);
                    card.setDisable(false);
                    break;
            }
        }
    }

    // Validate payment amounts
    private void validatePaymentAmounts() {
        try {
            double cashAmount = cash.getText().isEmpty() ? 0 : Double.parseDouble(cash.getText());
            double cardAmount = card.getText().isEmpty() ? 0 : Double.parseDouble(card.getText());

            // You can add validation logic here if needed
            // For example, ensure cash + card equals total cost
        } catch (NumberFormatException e) {
            // Ignore invalid input for now
        }
    }

    // Inner class for table items
    public class GrnTableItem {
        private final StringProperty itemName;
        private final StringProperty itemCode;
        private final StringProperty barcode;
        private final IntegerProperty quantity;
        private final DoubleProperty totalCost;
        private final DoubleProperty labelPrice;
        private final DoubleProperty wholePrice;
        private final DoubleProperty netPrice;
        private final ObjectProperty<LocalDate> expireDate;

        public GrnTableItem(String itemName, String itemCode, String barcode, int quantity, double totalCost,
                            double labelPrice, double wholePrice, double netPrice, LocalDate expireDate) {
            this.itemName = new SimpleStringProperty(itemName);
            this.itemCode = new SimpleStringProperty(itemCode);
            this.barcode = new SimpleStringProperty(barcode);
            this.quantity = new SimpleIntegerProperty(quantity);
            this.totalCost = new SimpleDoubleProperty(totalCost);
            this.labelPrice = new SimpleDoubleProperty(labelPrice);
            this.wholePrice = new SimpleDoubleProperty(wholePrice);
            this.netPrice = new SimpleDoubleProperty(netPrice);
            this.expireDate = new SimpleObjectProperty<>(expireDate);
        }

        // Property getters
        public StringProperty itemNameProperty() {
            return itemName;
        }

        public StringProperty itemCodeProperty() {
            return itemCode;
        }

        public StringProperty barcodeProperty() {
            return barcode;
        }

        public IntegerProperty quantityProperty() {
            return quantity;
        }

        public DoubleProperty totalCostProperty() {
            return totalCost;
        }

        public DoubleProperty labelPriceProperty() {
            return labelPrice;
        }

        public DoubleProperty wholePriceProperty() {
            return wholePrice;
        }

        public DoubleProperty netPriceProperty() {
            return netPrice;
        }

        public ObjectProperty<LocalDate> expireDateProperty() {
            return expireDate;
        }

        // Regular getters
        public String getItemName() {
            return itemName.get();
        }

        public String getItemCode() {
            return itemCode.get();
        }

        public String getBarcode() {
            return barcode.get();
        }

        public int getQuantity() {
            return quantity.get();
        }

        public double getTotalCost() {
            return totalCost.get();
        }

        public double getLabelPrice() {
            return labelPrice.get();
        }

        public double getWholePrice() {
            return wholePrice.get();
        }

        public double getNetPrice() {
            return netPrice.get();
        }

        public LocalDate getExpireDate() {
            return expireDate.get();
        }

        // Setters
        public void setItemName(String itemName) {
            this.itemName.set(itemName);
        }

        public void setItemCode(String itemCode) {
            this.itemCode.set(itemCode);
        }

        public void setBarcode(String barcode) {
            this.barcode.set(barcode);
        }

        public void setQuantity(int quantity) {
            this.quantity.set(quantity);
        }

        public void setTotalCost(double totalCost) {
            this.totalCost.set(totalCost);
        }

        public void setLabelPrice(double labelPrice) {
            this.labelPrice.set(labelPrice);
        }

        public void setWholePrice(double wholePrice) {
            this.wholePrice.set(wholePrice);
        }

        public void setNetPrice(double netPrice) {
            this.netPrice.set(netPrice);
        }

        public void setExpireDate(LocalDate expireDate) {
            this.expireDate.set(expireDate);
        }
    }

    // Method to initialize the table
    private void initializeTable() {
        // Set up table columns
        name.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        itemquantity.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        itemtotalcost.setCellValueFactory(cellData -> cellData.getValue().totalCostProperty().asObject());
        itemlabelprice.setCellValueFactory(cellData -> cellData.getValue().labelPriceProperty().asObject());
        itemwholeprice.setCellValueFactory(cellData -> cellData.getValue().wholePriceProperty().asObject());
        price.setCellValueFactory(cellData -> cellData.getValue().netPriceProperty().asObject());
        itemexpiredate.setCellValueFactory(cellData -> cellData.getValue().expireDateProperty());

        // Set the table data
        grnitemtable.setItems(tableData);

        // Add listener to update totals when table data changes
        tableData.addListener((javafx.collections.ListChangeListener.Change<? extends GrnTableItem> change) -> {
            updateTableTotals();
        });
    }

    // Method to add data to table
    private void addDataToTable() {
        try {
            // Validate that required fields are not empty
            if (itemname.getText().isEmpty() || quntity.getText().isEmpty() ||
                    totalcost.getText().isEmpty() || labelprice.getText().isEmpty() ||
                    wholeprice.getText().isEmpty() || netprice.getText().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please fill all item details before adding to table").show();
                return;
            }

            // Get values from text fields
            String itemNameValue = itemname.getText();
            String itemCodeValue = itemcode.getText();
            String barcodeValue = barcode.getText();
            int quantityValue = getIntValue(quntity.getText());
            double totalCostValue = getDoubleValue(totalcost.getText());
            double labelPriceValue = getDoubleValue(labelprice.getText());
            double wholePriceValue = getDoubleValue(wholeprice.getText());
            double netPriceValue = getDoubleValue(netprice.getText());
            LocalDate expireDateValue = grnexpire.getValue();

            // Check if item already exists in table
            GrnTableItem existingItem = null;
            for (GrnTableItem item : tableData) {
                if (item.getItemCode().equals(itemCodeValue) ||
                        (barcodeValue != null && !barcodeValue.isEmpty() && item.getBarcode().equals(barcodeValue))) {
                    existingItem = item;
                    break;
                }
            }

            if (existingItem != null) {
                // Update existing item: add quantity and update total cost
                int newQuantity = existingItem.getQuantity() + quantityValue;
                double newTotalCost = existingItem.getTotalCost() + totalCostValue;

                // Update expire date to the latest one if it's later
                if (expireDateValue != null && (existingItem.getExpireDate() == null ||
                        expireDateValue.isAfter(existingItem.getExpireDate()))) {
                    existingItem.setExpireDate(expireDateValue);
                }

                existingItem.setQuantity(newQuantity);
                existingItem.setTotalCost(newTotalCost);

                // Update other fields if they've changed (use the new values)
                existingItem.setLabelPrice(labelPriceValue);
                existingItem.setWholePrice(wholePriceValue);
                existingItem.setNetPrice(netPriceValue);

                // Refresh the table
                grnitemtable.refresh();

                new Alert(Alert.AlertType.INFORMATION,
                        "Quantity updated for existing item: " + itemNameValue +
                                " (New quantity: " + newQuantity + ")").show();
            } else {
                // Create new table item with itemCode and barcode
                GrnTableItem tableItem = new GrnTableItem(
                        itemNameValue,
                        itemCodeValue,
                        barcodeValue,
                        quantityValue,
                        totalCostValue,
                        labelPriceValue,
                        wholePriceValue,
                        netPriceValue,
                        expireDateValue
                );

                // Add to table
                tableData.add(tableItem);

                new Alert(Alert.AlertType.INFORMATION, "Item added to table successfully").show();
            }

            // Update table totals
            updateTableTotals();

            // Clear item fields for next entry
            clearItemFieldsForNextEntry();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Invalid number format in one or more fields").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error adding item to table: " + e.getMessage()).show();
        }
    }

    // Method to update table totals
    private void updateTableTotals() {
        int totalItems = tableData.size();
        double totalCost = 0.0;

        for (GrnTableItem item : tableData) {
            totalCost += item.getTotalCost();
        }

        // Update labels if they exist
        if (totalItemsLabel != null) {
            totalItemsLabel.setText("Total Items: " + totalItems);
        }
        if (totalCostLabel != null) {
            totalCostLabel.setText("Total Cost: " + String.format("Rs. %.2f", totalCost));
        }
    }

    // Method to calculate table totals (for backward compatibility)
    private void calculateTableTotals() {
        updateTableTotals();
    }

    // Method to initialize payment methods combobox
    private void initializePaymentMethods() {
        ObservableList<String> paymentMethods = FXCollections.observableArrayList(
                "Cash",
                "Card Payment",
                "Bank Transfer",
                "Credit Payment",
                "Other"
        );

        paymethod.setItems(paymentMethods);
        paymethod.setPromptText("Select Payment Method");
    }

    // Method to load suppliers from database
    private void loadSuppliers() {
        try {
            List<SupplierDTO> suppliers = supplierService.getAllSuppliers();
            ObservableList<String> supplierNames = FXCollections.observableArrayList();

            for (SupplierDTO supplierDTO : suppliers) {
                supplierNames.add(supplierDTO.getCompanyname());
            }

            supplier.setItems(supplierNames);

            // If there are suppliers, select the first one by default
            if (!supplierNames.isEmpty()) {
                supplier.getSelectionModel().select(0);
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            // Initialize with empty list if there's an error
            supplier.setItems(FXCollections.observableArrayList());
            new Alert(Alert.AlertType.WARNING, "Unable to load suppliers from database").show();
        }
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
            int quantity = quntity.getText().isEmpty() ? 0 : Integer.parseInt(quntity.getText());

            // Calculate total cost: (buyingcost - discount) * quantity
            double total = (cost - discount) * quantity;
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

    private void clearItemFieldsForNextEntry() {
        itemcode.clear();
        itemname.clear();
        quntity.clear();
        buyingcost.clear();
        buydiscount.clear();
        totalcost.clear();
        labelprice.clear();
        discountprice.clear();
        wholeprice.clear();
        netprice.clear();
        barcode.clear();
        batchno.getSelectionModel().clearSelection();
        grnexpire.setValue(null);

        // Set focus back to barcode field for next scan
        Platform.runLater(() -> barcode.requestFocus());
    }

    public GrnDTO collectData() {
        String selectedSupplier = supplier.getValue();

        return new GrnDTO(
                0,
                itemcode.getText(),
                itemname.getText(),
                selectedSupplier != null ? selectedSupplier : "",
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
                grnexpire.getValue()
        );
    }

    // Method to collect GrnSupply data
    private GrnSupplyDTO collectGrnSupplyData() {
        String selectedSupplier = supplier.getValue();
        String billRefNoValue = billrefno.getText();
        LocalDate grnDateValue = grndate.getValue();
        String paymentMethodValue = paymethod.getValue();

        // Calculate cash and card amounts
        double cashAmount = 0.0;
        double cardAmount = 0.0;

        try {
            cashAmount = cash.getText().isEmpty() ? 0 : Double.parseDouble(cash.getText());
            cardAmount = card.getText().isEmpty() ? 0 : Double.parseDouble(card.getText());
        } catch (NumberFormatException e) {
            // Keep default values of 0
        }

        // Calculate total items and total cost from table
        int totalItems = tableData.size();
        double totalCost = 0.0;

        for (GrnTableItem item : tableData) {
            totalCost += item.getTotalCost();
        }

        return new GrnSupplyDTO(
                selectedSupplier != null ? selectedSupplier : "",
                billRefNoValue,
                grnDateValue != null ? grnDateValue : LocalDate.now(),
                paymentMethodValue != null ? paymentMethodValue : "",
                cashAmount,
                cardAmount,
                totalItems,
                totalCost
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
            // First, add the current item to the table
            addDataToTable();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error adding GRN item: " + e.getMessage()).show();
        }
    }

    // Print button action - Save to grnsupply table
    public void printbtnaction(ActionEvent actionEvent) {
        try {
            // Validate required fields
            if (supplier.getValue() == null || supplier.getValue().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please select a supplier").show();
                return;
            }

            if (billrefno.getText().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter Bill Reference Number").show();
                return;
            }

            if (paymethod.getValue() == null || paymethod.getValue().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please select a payment method").show();
                return;
            }

            if (grndate.getValue() == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a GRN date").show();
                return;
            }

            // Validate table has items
            if (tableData.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please add at least one item to the table").show();
                return;
            }

            // Validate cash/card amounts based on payment method
            String paymentMethod = paymethod.getValue();
            double cashAmount = cash.getText().isEmpty() ? 0 : Double.parseDouble(cash.getText());
            double cardAmount = card.getText().isEmpty() ? 0 : Double.parseDouble(card.getText());

            if (paymentMethod.equals("Cash") && cashAmount <= 0) {
                new Alert(Alert.AlertType.WARNING, "Please enter cash amount for cash payment").show();
                return;
            }

            if (paymentMethod.equals("Card Payment") && cardAmount <= 0) {
                new Alert(Alert.AlertType.WARNING, "Please enter card amount for card payment").show();
                return;
            }

            // Collect GrnSupply data
            GrnSupplyDTO grnSupplyDTO = collectGrnSupplyData();

            // Save to database
            boolean isSaved = grnSupplyService.saveGrnSupply(grnSupplyDTO);

            if (isSaved) {
                // Also save individual items to gm table
                saveAllItemsToGmTable();

                new Alert(Alert.AlertType.INFORMATION, "GRN Supply saved successfully!").show();

                // Clear all fields for next entry
                clearAllFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to save GRN Supply").show();
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Invalid number format in cash or card amount").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error saving GRN Supply: " + e.getMessage()).show();
        }
    }

    // E-Print button action - Same as print but with electronic receipt option
    public void eprintbtnaction(ActionEvent actionEvent) {
        // For now, do the same as print button
        printbtnaction(actionEvent);

        // You can add e-print specific logic here later
        // For example: generate PDF, send email, etc.
    }

    // Save all items from table to gm table - UPDATED to handle existing items
    private void saveAllItemsToGmTable() {
        try {
            String billRefNo = billrefno.getText();
            String selectedSupplier = supplier.getValue();
            LocalDate grnDateValue = grndate.getValue();
            String batchNoValue = batchno.getValue();

            for (GrnTableItem item : tableData) {
                // Check if item already exists in database
                GrnDTO existingGrn = grnService.getGrnByItemCode(item.getItemCode());

                if (existingGrn != null) {
                    // Item exists - update quantity and expire date
                    int newQuantity = existingGrn.getQuantity() + item.getQuantity();

                    // Update expire date if the new one is later
                    LocalDate newExpireDate = existingGrn.getExpireDate();
                    if (item.getExpireDate() != null &&
                            (newExpireDate == null || item.getExpireDate().isAfter(newExpireDate))) {
                        newExpireDate = item.getExpireDate();
                    }

                    // Create updated DTO
                    GrnDTO updateDto = new GrnDTO(
                            existingGrn.getId(),
                            existingGrn.getItemCode(),
                            existingGrn.getItemName(),
                            existingGrn.getSupplier(),
                            existingGrn.getBillRefNo(),
                            newQuantity,
                            existingGrn.getNetPrice(),
                            existingGrn.getBuyingCost(),
                            existingGrn.getBuyDiscount(),
                            existingGrn.getTotalCost() + item.getTotalCost(),
                            existingGrn.getLabelPrice(),
                            existingGrn.getDiscountPrice(),
                            existingGrn.getWholePrice(),
                            existingGrn.getBatchNo(),
                            existingGrn.getGrnDate(),
                            existingGrn.getBarcode(),
                            newExpireDate
                    );

                    // Update the existing record
                    boolean updated = grnService.updateGrn(updateDto);
                    if (!updated) {
                        System.err.println("Failed to update item: " + item.getItemName());
                    } else {
                        System.out.println("Updated existing item: " + item.getItemName() +
                                " (New quantity: " + newQuantity + ")");
                    }
                } else {
                    // Create new GrnDTO for each item
                    GrnDTO grnDTO = new GrnDTO(
                            0,                                      // id
                            item.getItemCode() != null ? item.getItemCode() : "",  // itemCode
                            item.getItemName(),                     // itemName
                            selectedSupplier != null ? selectedSupplier : "",  // supplier
                            billRefNo,                              // billRefNo
                            item.getQuantity(),                     // quantity
                            item.getNetPrice(),                     // netPrice
                            0,                                      // buyingCost
                            0,                                      // buyDiscount
                            item.getTotalCost(),                    // totalCost
                            item.getLabelPrice(),                   // labelPrice
                            0,                                      // discountPrice
                            item.getWholePrice(),                   // wholePrice
                            batchNoValue != null ? batchNoValue : "",  // batchNo
                            grnDateValue != null ? grnDateValue : LocalDate.now(),  // grnDate
                            item.getBarcode() != null ? item.getBarcode() : "",  // barcode
                            item.getExpireDate()                    // expireDate
                    );

                    // Save to gm table
                    boolean saved = grnService.addGrn(grnDTO);
                    if (!saved) {
                        System.err.println("Failed to save item: " + item.getItemName());
                    }
                }
            }
            System.out.println("All items processed successfully. Total items: " + tableData.size());
        } catch (Exception e) {
            e.printStackTrace();
            // Don't show error to user as grnsupply is already saved
            System.err.println("Error saving items to gm table: " + e.getMessage());
        }
    }

    // Clear all fields
    private void clearAllFields() {
        // Clear text fields
        itemcode.clear();
        itemname.clear();
        billrefno.clear();
        quntity.clear();
        buyingcost.clear();
        buydiscount.clear();
        totalcost.clear();
        labelprice.clear();
        discountprice.clear();
        wholeprice.clear();
        netprice.clear();
        barcode.clear();
        cash.clear();
        card.clear();

        // Clear comboboxes
        batchno.getSelectionModel().clearSelection();
        paymethod.getSelectionModel().clearSelection();

        // Clear date pickers
        grnexpire.setValue(null);
        grndate.setValue(LocalDate.now()); // Reset to today

        // Clear table
        tableData.clear();

        // Clear supplier selection (optional)
        // supplier.getSelectionModel().clearSelection();

        // Update totals
        updateTableTotals();

        // Set focus back to barcode field
        Platform.runLater(() -> barcode.requestFocus());
    }

    // Modified clear method - only clears item fields, not the whole form
    private void clearFieldsForNextItem() {
        clearItemFieldsForNextEntry();
    }

    // Original clear method (kept for backward compatibility)
    private void clearFields() {
        clearAllFields();
    }

    public void addsupplier(ActionEvent actionEvent) {
        try {
            // Load the SupplierAdd.fxml page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SupplierAdd.fxml"));
            Parent supplierAddRoot = loader.load();

            // Get the current stage
            Stage currentStage = (Stage) addsupplierbtn.getScene().getWindow();

            // Create a new scene with SupplierAdd page
            Scene scene = new Scene(supplierAddRoot);
            currentStage.setScene(scene);
            currentStage.setTitle("Add New Supplier");
            currentStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to open supplier add page: " + e.getMessage()).show();
        }
    }

    // Method to refresh supplier list
    public void refreshSuppliers() {
        loadSuppliers();
    }
}