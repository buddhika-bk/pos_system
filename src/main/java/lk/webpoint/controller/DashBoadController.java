package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import lk.webpoint.dto.*;
import lk.webpoint.entity.Creditbill;
import lk.webpoint.repo.*;
import lk.webpoint.service.*;
import lk.webpoint.util.DBConnection;
import javafx.beans.property.SimpleDoubleProperty;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Add these imports for printing functionality
import java.awt.print.PrinterJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.print.PrinterException;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.FontMetrics;
import lk.webpoint.service.ShopService;
import lk.webpoint.entity.BillMaster;
import lk.webpoint.dto.BillMasterDTO;

import java.util.ArrayList;

public class DashBoadController {
    // UI Components
    public Button grnbtn, itembtn, creditbtn, customerbtn, registerbtn;
    public TextField itemcodedh, quantitydh, buycostdh, labelpricedh;
    public TextField wholepricedh, discountdh, netpricedh, itemnamedh;
    public Button searchdh, addbtn;
    public ComboBox<String> customerdh;
    public TableView<BillItemDTO> billitemtable;
    public TableColumn<BillItemDTO, Integer> nooflist;
    public TableColumn<BillItemDTO, String> itemlist;
    public TableColumn<BillItemDTO, Integer> quntitylist;
    public TableColumn<BillItemDTO, Double> unitpricelist;
    public TableColumn<BillItemDTO, Double> discountlist;
    public TableColumn<BillItemDTO, Double> ourpricelist;
    public TableColumn<BillItemDTO, Double> totalpricelist;
    public TableColumn<BillItemDTO, Void> actionbtnlist;
    public TextField itemquntity;
    public TextField totalprice;
    public TextField discountprice;
    public TextField exchange;
    public TextField netprice;
    public TextField cashamount;
    public TextField cashbalance;
    public DatePicker billdate;
    public ComboBox<String> paymethod;
    public Button cancelbtn;
    public Button printbtn;

    // Services
    private final CustomerService customerService = new CustomerService();
    private final GrnService grnService = new GrnService();
    private final CashbillService cashbillService = new CashbillService(
            new CashbillRepoImpl(),
            new CashBillItemRepoImpl()
    );
    private final CreditbillService creditbillService = new CreditbillService(
            new CreditbillRepoImpl(),
            new CreditBillItemRepoImpl()
    );
    private final BillMasterService billMasterService = new BillMasterService();
    // Add these to your services in DashBoadController
    private final CardService cardService = new CardService(
            new CardRepoImpl(),
            new CardBillItemRepoImpl() // You'll need to create this similar to CashBillItemRepoImpl
    );



    // Bill Saving Services
//    private final BillMasterService billMasterService = new BillMasterService();
    private final BillItemsService billItemsService = new BillItemsService();

    // Data
    private final ObservableList<BillItemDTO> billItems = FXCollections.observableArrayList();
    public Button cashbtn;
    public Button stockbtn;
    public Button reportbtn;
    public Button cardbtn;
    public TextField cardamount;
    public TextField discountpricepr;
    public Label date;
    public Label time;
    public TextField barcode;
    public Label userrole;
    public Label username;
    public Button clearbtn;
    public Button eprintbtn;
    public CheckBox wholecheck;
    public TableColumn<BillItemDTO, Double> wholepricelist;
    public CheckBox ourprice;
    public TextField billid;
    private int itemCounter = 1;
    private long lastEnterTime = 0;
    private boolean ctrlPressed = false;
    private boolean shiftPressed = false;

    // Add these fields to store user information at the class level
    private String loggedInUsername;
    private String loggedInUserRole;

    // Timer for real-time clock
    private Timer clockTimer;

    // Track keyboard state
    private int enterPressCount = 0;

    // Variables for barcode reader detection
    private final StringBuilder barcodeBuffer = new StringBuilder();
    private long lastKeyTime = 0;
    private static final long BARCODE_READ_DELAY = 100; // milliseconds between key presses
    private static final int MIN_BARCODE_LENGTH = 8; // Minimum barcode length



    @FXML
    public void initialize() {
        loadCustomerNames();
        setupBillItemTable();
        setupPaymentMethod();
        setupRealTimeUpdates();
        setupDateTimeDisplay();
        setupBarcodeReaderDetection();
        setupKeyboardModifiers();
        setupNumericTextField(discountpricepr);

        // Set billdate to today's date
        billdate.setValue(LocalDate.now());

        // Generate and display bill ID
        generateAndDisplayBillId();

        // Set up wholecheck checkbox listener
        wholecheck.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                // When checked, use wholesale price
                updateBillItemsForWholesale();
            } else {
                // When unchecked, use normal price
                updateBillItemsForRetail();
            }
            updateCalculations();
        });

        // Set up ourprice checkbox listener
        ourprice.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                // When checked, use net price
                updateBillItemsForOurPrice();
            } else {
                // When unchecked, use normal price (label price)
                updateBillItemsForNormalPrice();
            }
            updateCalculations();
        });

        Platform.runLater(() -> {
            itemcodedh.requestFocus();
            setupKeyboardShortcuts();

            // Update username and role labels if they were set
            if (loggedInUsername != null && username != null) {
                username.setText(loggedInUsername);
            }
            if (loggedInUserRole != null && userrole != null) {
                userrole.setText(loggedInUserRole);

                // Regenerate bill ID with role information
                generateAndDisplayBillId();

                // Setup role-based access after setting user data
                setupRoleBasedAccess();
            }
        });
    }


    private void updateBillItemsForWholesale() {
        for (BillItemDTO item : billItems) {
            try {
                // Get the wholesale price from GRN
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double wholesalePrice = grnItem.getWholePrice();
                    item.setOurPrice(wholesalePrice);
                    item.setTotalPrice(wholesalePrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to get wholesale price for: " + item.getItemName());
            }
        }
        billitemtable.refresh();
    }

    private String generateBillId() {
        try {
            LocalDateTime now = LocalDateTime.now();

            // Format: YYMMDD + 4-digit sequential number
            String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));

            // Get sequential number (you can store this in a file or database)
            // For simplicity, using timestamp-based sequential
            String sequentialPart = String.format("%04d", (System.currentTimeMillis() % 10000));

            return datePart + "-" + sequentialPart;

        } catch (Exception e) {
            e.printStackTrace();
            return "BL" + System.currentTimeMillis() % 10000;
        }
    }

    private String generateSimpleBillId() {
        try {
            LocalDateTime now = LocalDateTime.now();

            // Format: YYMMDD-HHMM-ROL-RAND
            String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
            String timePart = now.format(DateTimeFormatter.ofPattern("HHmm"));
            String rolePart = loggedInUserRole != null ?
                    loggedInUserRole.substring(0, Math.min(3, loggedInUserRole.length())).toUpperCase() :
                    "SYS";
            int randomPart = (int) (Math.random() * 90) + 10; // 10-99

            return datePart + "-" + timePart + "-" + rolePart + "-" + randomPart;

        } catch (Exception e) {
            e.printStackTrace();
            return "BL" + System.currentTimeMillis();
        }
    }

    private void generateAndDisplayBillId() {
        String newBillId = generateBillId(); // or generateSimpleBillId() for simpler format
        billid.setText(newBillId);
        billid.setEditable(false); // Make it read-only since it's auto-generated
        billid.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #666;"); // Visual indication it's auto-generated
    }

    private void setupNumericTextField(TextField textField) {
        TextFormatter<String> textFormatter = new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) {
                return change;
            }

            // Allow empty string, numbers, and decimal point (with proper format)
            if (newText.matches("^\\d*\\.?\\d*$")) {
                // Allow only one decimal point
                if (newText.chars().filter(ch -> ch == '.').count() > 1) {
                    return null;
                }
                return change;
            }

            return null; // Reject the change
        });

        textField.setTextFormatter(textFormatter);
    }

    private void setupKeyboardModifiers() {
        // Get the scene from any initialized component
        Scene scene = barcode.getScene();
        if (scene != null) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPress);
            scene.addEventFilter(KeyEvent.KEY_RELEASED, this::handleKeyRelease);
        }
    }

    private void handleKeyPress(KeyEvent event) {
        // Track modifier keys
        if (event.getCode() == KeyCode.CONTROL) {
            ctrlPressed = true;
            event.consume();
            return;
        } else if (event.getCode() == KeyCode.SHIFT) {
            shiftPressed = true;
            event.consume();
            return;
        }

        // Handle Ctrl key combinations
        if (event.isControlDown()) {
            switch (event.getCode()) {
                case C: // Ctrl + C for cash amount field
                    selectCashAmountField();
                    event.consume();
                    break;
                case X: // Ctrl + X for payment method combobox
                    openPaymentMethodComboBox();
                    event.consume();
                    break;
                case P: // Ctrl + P for payment method (keep existing)
                    openPaymentMethodComboBox();
                    event.consume();
                    break;
                case ENTER: // Ctrl + Enter for print
                    printbtn.fire();
                    event.consume();
                    break;
            }
            return; // Return after handling Ctrl combinations
        }

        // Handle Shift key combinations
        if (event.isShiftDown()) {
            switch (event.getCode()) {
                case C: // Shift + C for cash amount (keep existing)
                    selectCashAmountField();
                    event.consume();
                    break;
            }
            return; // Return after handling Shift combinations
        }

        // Reset enter press count if focus changes to a different field
        if (event.getCode() == KeyCode.TAB ||
                (event.getCode().isArrowKey() && !paymethod.isFocused())) {
            enterPressCount = 0;
            return;
        }

        // Handle specific key presses (non-modifier)
        if (event.getCode() == KeyCode.ENTER) {
            handleEnterKey(event);
        } else if (event.getCode() == KeyCode.D && !event.isControlDown()) {
            handleDKey(event);
        } else if (event.getCode() == KeyCode.E && !event.isControlDown()) {
            handleEKey(event);
        } else if (event.getCode() == KeyCode.N && !event.isControlDown()) {
            handleNKey(event);
        } else if (event.getCode() == KeyCode.P && !event.isControlDown()) {
            handlePKey(event);
        }
    }

    private void updateBillItemsForOurPrice() {
        for (BillItemDTO item : billItems) {
            try {
                // Get the net price from GRN
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double netPrice = grnItem.getNetPrice();
                    item.setOurPrice(netPrice);
                    item.setTotalPrice(netPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to get net price for: " + item.getItemName());
            }
        }
        billitemtable.refresh();
    }

    private void updateBillItemsForNormalPrice() {
        for (BillItemDTO item : billItems) {
            try {
                // Get the label price from GRN
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double labelPrice = grnItem.getLabelPrice();
                    item.setOurPrice(labelPrice);
                    item.setTotalPrice(labelPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to get label price for: " + item.getItemName());
            }
        }
        billitemtable.refresh();
    }

    private void handleKeyRelease(KeyEvent event) {
        // Handle modifier key releases
        if (event.getCode() == KeyCode.CONTROL) {
            ctrlPressed = false;
        } else if (event.getCode() == KeyCode.SHIFT) {
            shiftPressed = false;
        }
    }

    private void openPaymentMethodComboBox() {
        Platform.runLater(() -> {
            if (!paymethod.isShowing()) {
                paymethod.show();
            }
            paymethod.requestFocus();
        });
    }

    private void selectCashAmountField() {
        Platform.runLater(() -> {
            cashamount.requestFocus();
            cashamount.selectAll();
        });
    }

    private void handleEnterKey(KeyEvent event) {
        // Check if Ctrl+Enter is pressed
        if (event.isControlDown()) {
            event.consume(); // Prevent default behavior
            printbtn.fire();
            enterPressCount = 0; // Reset counter
            return;
        }

        event.consume(); // Prevent default behavior

        // Check for double press (within 300ms)
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastEnterTime < 300) {
            // Double press detected - trigger print
            printbtn.fire();
            enterPressCount = 0;
            lastEnterTime = 0;
            return;
        }

        lastEnterTime = currentTime;

        // Your existing single press logic
        enterPressCount++;

        switch (enterPressCount) {
            case 1:
                // First Enter press - trigger search if in item code field
                if (itemcodedh.isFocused() && !itemcodedh.getText().isEmpty()) {
                    searchdh.fire();
                    quantitydh.requestFocus();
                }
                break;
            case 2:
                // Second Enter press - trigger add item
                if (quantitydh.isFocused() && !quantitydh.getText().isEmpty()) {
                    addbtn.fire();
                    itemcodedh.requestFocus();
                    enterPressCount = 0; // Reset for next cycle
                }
                break;
            default:
                enterPressCount = 0; // Reset if out of sequence
                break;
        }
    }


    private void updateBillItemsForRetail() {
        for (BillItemDTO item : billItems) {
            try {
                // Get the retail price from GRN
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double retailPrice = grnItem.getNetPrice();
                    item.setOurPrice(retailPrice);
                    item.setTotalPrice(retailPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed to get retail price for: " + item.getItemName());
            }
        }
        billitemtable.refresh();
    }
    private void setupRoleBasedAccess() {
        // Disable buttons based on user role
        if ("Cashier".equalsIgnoreCase(loggedInUserRole)) {
            // Cashier can't access these functions but buttons are visible
            registerbtn.setDisable(true);
            grnbtn.setDisable(true);
            itembtn.setDisable(true);
            creditbtn.setDisable(true);
            cashbtn.setDisable(true);
            cardbtn.setDisable(true);
            stockbtn.setDisable(true);
            reportbtn.setDisable(true);
            customerbtn.setDisable(true);

            // Add tooltips to explain why buttons are disabled
            setTooltipForDisabledButtons("Cashier role cannot access this functionality");

        } else if ("Manager".equalsIgnoreCase(loggedInUserRole) ||
                "Supervisor".equalsIgnoreCase(loggedInUserRole)) {
            // Manager/Supervisor can't access these functions but buttons are visible
            registerbtn.setDisable(true);
            stockbtn.setDisable(true);
            reportbtn.setDisable(true);

            // Add tooltips to explain why buttons are disabled
            setTooltipForDisabledButtons("Manager/Supervisor role cannot access this functionality");

        } else if ("Admin".equalsIgnoreCase(loggedInUserRole) ||
                "ShopOwner".equalsIgnoreCase(loggedInUserRole)) {
            // Admin/ShopOwner has full access - all buttons enabled
            registerbtn.setDisable(false);
            grnbtn.setDisable(false);
            itembtn.setDisable(false);
            creditbtn.setDisable(false);
            cashbtn.setDisable(false);
            cardbtn.setDisable(false);
            stockbtn.setDisable(false);
            reportbtn.setDisable(false);
            customerbtn.setDisable(false);

            // Remove any tooltips
            removeTooltipsFromButtons();
        }

        System.out.println("User role: " + loggedInUserRole + ", Access setup completed");
    }

    // Helper method to add tooltips to disabled buttons
    private void setTooltipForDisabledButtons(String message) {
        Tooltip permissionTooltip = new Tooltip(message);
        permissionTooltip.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-background-color: #666;");

        Button[] buttonsToDisable;

        if ("Cashier".equalsIgnoreCase(loggedInUserRole)) {
            buttonsToDisable = new Button[]{registerbtn, grnbtn, itembtn, creditbtn, cashbtn,
                    cardbtn, stockbtn, reportbtn, customerbtn};
        } else if ("Manager".equalsIgnoreCase(loggedInUserRole) ||
                "Supervisor".equalsIgnoreCase(loggedInUserRole)) {
            buttonsToDisable = new Button[]{registerbtn, stockbtn, reportbtn};
        } else {
            return; // No buttons to disable for other roles
        }

        for (Button button : buttonsToDisable) {
            if (button != null) {
                button.setTooltip(permissionTooltip);
            }
        }
    }

    // Helper method to remove tooltips from buttons
    private void removeTooltipsFromButtons() {
        Button[] allButtons = {registerbtn, grnbtn, itembtn, creditbtn, cashbtn,
                cardbtn, stockbtn, reportbtn, customerbtn};

        for (Button button : allButtons) {
            if (button != null) {
                button.setTooltip(null);
            }
        }
    }

    // Add this method to receive user data
    public void setUserData(String username, String userRole) {
        this.loggedInUsername = username;
        this.loggedInUserRole = userRole;

        // Update the UI labels if they exist
        if (username != null && userrole != null) {
            Platform.runLater(() -> {
                this.username.setText(username);
                this.userrole.setText(userRole);

                // Setup role-based access after setting user data
                setupRoleBasedAccess();
            });
        }
    }

    private void setupBarcodeReaderDetection() {
        barcode.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                String scannedValue = barcode.getText().trim();
                if (scannedValue.length() >= MIN_BARCODE_LENGTH) {
                    lookupItemByBarcode(scannedValue);
                }
                barcode.clear();
            }
        });

        // Also add detection for itemcode field
        itemcodedh.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                String enteredValue = itemcodedh.getText().trim();
                if (!enteredValue.isEmpty()) {
                    // Trigger search when Enter is pressed in itemcode field
                    searchdh.fire();
                }
            }
        });
    }

    private GrnDTO findItemByCodeOrBarcode(String searchValue) throws SQLException, ClassNotFoundException {
        GrnDTO grnItem = grnService.getGrnByItemCode(searchValue);

        if (grnItem == null) {
            grnItem = grnService.getGrnByBarcode(searchValue);
        }

        return grnItem;
    }

    private void lookupItemByBarcode(String scannedValue) {
        try {
            GrnDTO grnItem = null;

            // First try to find by barcode
            grnItem = grnService.getGrnByBarcode(scannedValue);

            // If not found by barcode, try by item code
            if (grnItem == null) {
                grnItem = grnService.getGrnByItemCode(scannedValue);
            }

            if (grnItem == null) {
                showAlert("Not Found", "No item found with barcode or item code: " + scannedValue);
                barcode.requestFocus();
                return;
            }

            // Check if item already exists in bill
            for (BillItemDTO existingItem : billItems) {
                if (existingItem.getItemCode().equals(grnItem.getItemCode())) {
                    existingItem.setQuantity(existingItem.getQuantity() + 1);
                    existingItem.setTotalPrice(existingItem.getOurPrice() * existingItem.getQuantity());
                    billitemtable.refresh();
                    updateCalculations();
                    showAlert("Info", "Quantity increased for: " + grnItem.getItemName());
                    barcode.clear();
                    barcode.requestFocus();
                    return;
                }
            }

            // Add new item to bill
            BillItemDTO newItem = new BillItemDTO(
                    itemCounter++,
                    grnItem.getItemName(),
                    grnItem.getItemCode(),
                    1, // Default quantity
                    grnItem.getLabelPrice(),
                    grnItem.getDiscountPrice(),
                    grnItem.getNetPrice(),
                    grnItem.getNetPrice() // Total price = net price * quantity (1)
            );

            billItems.add(newItem);
            updateCalculations();
            showAlert("Success", "Item added: " + grnItem.getItemName());

            // Clear and refocus for next scan
            barcode.clear();
            barcode.requestFocus();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to lookup item: " + e.getMessage());
            barcode.requestFocus();
        }
    }



    private void addItemToBillFromBarcode(GrnDTO grnItem) {
        try {
            // Check if item already exists in bill by item code
            for (BillItemDTO existingItem : billItems) {
                if (existingItem.getItemCode().equals(grnItem.getItemCode())) {
                    // Item already exists, increment quantity
                    existingItem.setQuantity(existingItem.getQuantity() + 1);

                    // Update price based on checkbox state
                    double priceToUse = ourprice.isSelected() ? grnItem.getNetPrice() : grnItem.getLabelPrice();
                    existingItem.setOurPrice(priceToUse);
                    existingItem.setTotalPrice(priceToUse * existingItem.getQuantity());

                    // Refresh table
                    billitemtable.refresh();
                    updateCalculations();

                    showAlert("Info", "Quantity increased for: " + grnItem.getItemName());
                    return;
                }
            }

            // Item doesn't exist, add new item
            double priceToUse = ourprice.isSelected() ? grnItem.getNetPrice() : grnItem.getLabelPrice();

            BillItemDTO newItem = new BillItemDTO(
                    itemCounter++,
                    grnItem.getItemName(),
                    grnItem.getItemCode(),
                    1, // Default quantity
                    grnItem.getLabelPrice(),
                    grnItem.getDiscountPrice(),
                    priceToUse,
                    priceToUse // Total price = selected price * quantity (1)
            );

            billItems.add(newItem);
            updateCalculations();

            showAlert("Success", "Item added: " + grnItem.getItemName());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add item to bill: " + e.getMessage());
        }
    }
    private void setupKeyboardShortcuts() {
        // Get the scene from any initialized component
        Scene scene = barcode.getScene();
        if (scene != null) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPress);
        }
    }

    private void handleDKey(KeyEvent event) {
        event.consume(); // Prevent default behavior
        discountpricepr.requestFocus();
        discountpricepr.selectAll();
    }

    private void handleEKey(KeyEvent event) {
        event.consume(); // Prevent default behavior
        exchange.requestFocus();
        exchange.selectAll();
    }

    private void handleNKey(KeyEvent event) {
        event.consume(); // Prevent default behavior
        if (!paymethod.isShowing()) {
            paymethod.show();
        }
    }

    private void handlePKey(KeyEvent event) {
        event.consume(); // Prevent default behavior
        cashamount.requestFocus();
        cashamount.selectAll();
    }

    private void setupDateTimeDisplay() {
        // Set up date format (dd/MM/yyyy)
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Set up time format (HH:mm:ss)
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        // Set initial date
        date.setText(LocalDate.now().format(dateFormatter));

        // Set initial time
        time.setText(LocalDateTime.now().format(timeFormatter));

        // Start timer to update time every second
        clockTimer = new Timer(true);
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    time.setText(LocalDateTime.now().format(timeFormatter));
                });
            }
        }, 1000, 1000); // Start after 1 second, update every 1 second
    }

    @FXML
    public void shutdown() {
        // Clean up timer when controller is destroyed
        if (clockTimer != null) {
            clockTimer.cancel();
        }
    }

    private void loadCustomerNames() {
        try {
            List<CustomerDTO> customers = customerService.getAllCustomers();
            ObservableList<String> customerNames = FXCollections.observableArrayList();

            for (CustomerDTO customer : customers) {
                customerNames.add(customer.getName());
            }

            customerdh.setItems(customerNames);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load customers: " + e.getMessage());
        }
    }

    private void setupPaymentMethod() {
        paymethod.getItems().addAll("CASH", "CREDIT", "CARD", "CARD AND CASH");
        paymethod.getSelectionModel().selectFirst();

        // Initially hide card amount field
        cardamount.setVisible(false);

        // Listen for payment method changes
        paymethod.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if ("CARD AND CASH".equals(newValue)) {
                cardamount.setVisible(true);
                // Optionally add a label for clarity
            } else if ("CARD".equals(newValue)) {
                cardamount.setVisible(false); // Card amount is the full amount for pure card payments
            } else {
                cardamount.setVisible(false);
            }
        });
    }

    private void setupBillItemTable() {
        nooflist.setCellValueFactory(cellData -> cellData.getValue().itemNoProperty().asObject());
        itemlist.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        quntitylist.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        unitpricelist.setCellValueFactory(cellData -> cellData.getValue().unitPriceProperty().asObject());
        discountlist.setCellValueFactory(cellData -> cellData.getValue().discountProperty().asObject());
        ourpricelist.setCellValueFactory(cellData -> cellData.getValue().ourPriceProperty().asObject());
        totalpricelist.setCellValueFactory(cellData -> cellData.getValue().totalPriceProperty().asObject());

        // Fix the whole price column setup
        wholepricelist.setCellValueFactory(cellData -> {
            try {
                BillItemDTO billItem = cellData.getValue();
                GrnDTO grnItem = grnService.getGrnByItemCode(billItem.getItemCode());
                if (grnItem != null) {
                    return new SimpleDoubleProperty(grnItem.getWholePrice()).asObject();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return new SimpleDoubleProperty(0.0).asObject();
        });

        // Make quantity column editable with right-click
        quntitylist.setCellFactory(column -> new TableCell<BillItemDTO, Integer>() {
            private final TextField textField = new TextField();
            private final ContextMenu contextMenu = new ContextMenu();

            {
                MenuItem editItem = new MenuItem("Edit Quantity");
                editItem.setOnAction(event -> {
                    BillItemDTO item = getTableView().getItems().get(getIndex());
                    textField.setText(String.valueOf(item.getQuantity()));
                    setGraphic(textField);
                    textField.selectAll();
                    textField.requestFocus();
                });
                contextMenu.getItems().add(editItem);

                textField.setOnAction(event -> {
                    try {
                        BillItemDTO item = getTableView().getItems().get(getIndex());
                        int newQuantity = Integer.parseInt(textField.getText());
                        if (newQuantity > 0) {
                            item.setQuantity(newQuantity);

                            // Update the price based on checkbox state when quantity changes
                            try {
                                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                                if (grnItem != null) {
                                    double priceToUse = ourprice.isSelected() ? grnItem.getNetPrice() : grnItem.getLabelPrice();
                                    item.setOurPrice(priceToUse);
                                    item.setTotalPrice(priceToUse * newQuantity);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            setGraphic(null);
                            setText(String.valueOf(newQuantity));
                            updateCalculations();
                        } else {
                            showAlert("Error", "Quantity must be greater than 0");
                        }
                    } catch (NumberFormatException e) {
                        showAlert("Error", "Please enter a valid number");
                    }
                });

                textField.focusedProperty().addListener((obs, oldVal, newVal) -> {
                    if (!newVal) {
                        setGraphic(null);
                        BillItemDTO item = getTableView().getItems().get(getIndex());
                        setText(String.valueOf(item.getQuantity()));
                    }
                });
            }

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                    setContextMenu(null);
                } else {
                    setText(String.valueOf(item));
                    setGraphic(null);
                    setContextMenu(contextMenu);
                }
            }
        });

        actionbtnlist.setCellFactory(param -> new TableCell<>() {
            private final Button clearBtn = new Button("Clear");

            {
                clearBtn.getStyleClass().add("clear-btn");
                clearBtn.setOnAction(event -> {
                    BillItemDTO item = getTableView().getItems().get(getIndex());
                    removeBillItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(clearBtn);
                }
            }
        });

        billitemtable.setItems(billItems);
    }


    private void setupRealTimeUpdates() {
        billItems.addListener((javafx.collections.ListChangeListener.Change<? extends BillItemDTO> change) -> {
            updateCalculations();
        });

        discountprice.textProperty().addListener((observable, oldValue, newValue) -> {
            updateNetPrice();
            updateCashBalance();
        });

        exchange.textProperty().addListener((observable, oldValue, newValue) -> {
            updateNetPrice();
            updateCashBalance();
        });

        cashamount.textProperty().addListener((observable, oldValue, newValue) -> {
            updateCashBalance();
        });

        netprice.textProperty().addListener((observable, oldValue, newValue) -> {
            updateCashBalance();
        });

        discountpricepr.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateDiscountFromPercentage();
        });

        totalprice.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateDiscountFromPercentage();
        });
    }

    private void calculateDiscountFromPercentage() {
        try {
            if (!totalprice.getText().isEmpty() && !discountpricepr.getText().isEmpty()) {
                double totalPriceValue = Double.parseDouble(totalprice.getText());
                double discountPercentage = Double.parseDouble(discountpricepr.getText());

                // Calculate discount amount from percentage
                double discountAmount = totalPriceValue * (discountPercentage / 100);
                discountprice.setText(String.format("%.2f", discountAmount));

                // Update net price
                updateNetPrice();
            }
        } catch (NumberFormatException e) {
            // Ignore invalid inputs
        }
    }

    private void updateCalculations() {
        itemquntity.setText(String.valueOf(billItems.size()));
        double total = billItems.stream()
                .mapToDouble(BillItemDTO::getTotalPrice)
                .sum();
        totalprice.setText(String.format("%.2f", total));
        updateNetPrice();
    }

    private void updateNetPrice() {
        try {
            double total = Double.parseDouble(totalprice.getText());
            double discount = discountprice.getText().isEmpty() ? 0 : Double.parseDouble(discountprice.getText());
            double exchangeValue = exchange.getText().isEmpty() ? 0 : Double.parseDouble(exchange.getText());
            double net = total - (discount + exchangeValue);
            netprice.setText(String.format("%.2f", net));
        } catch (NumberFormatException e) {
            netprice.setText("0.00");
        }
    }

    private void updateCashBalance() {
        try {
            double net = Double.parseDouble(netprice.getText());
            double cash = cashamount.getText().isEmpty() ? 0 : Double.parseDouble(cashamount.getText());
            double balance = cash - net;
            cashbalance.setText(String.format("%.2f", balance));
        } catch (NumberFormatException e) {
            cashbalance.setText("0.00");
        }
    }

    public void searchaction(ActionEvent actionEvent) {
        String searchValue = itemcodedh.getText().trim();

        if (searchValue.isEmpty()) {
            showAlert("Validation Error", "Please enter an item code or barcode");
            return;
        }

        try {
            GrnDTO grnItem = null;

            // First try to find by item code
            grnItem = grnService.getGrnByItemCode(searchValue);

            // If not found by item code, try by barcode
            if (grnItem == null) {
                grnItem = grnService.getGrnByBarcode(searchValue);
            }

            if (grnItem != null) {
                itemnamedh.setText(grnItem.getItemName());
                buycostdh.setText(String.format("%.2f", grnItem.getBuyingCost()));
                labelpricedh.setText(String.format("%.2f", grnItem.getLabelPrice()));
                wholepricedh.setText(String.format("%.2f", grnItem.getWholePrice()));
                discountdh.setText(String.format("%.2f", grnItem.getDiscountPrice()));
                netpricedh.setText(String.format("%.2f", grnItem.getNetPrice()));

                // Auto-focus to quantity field after successful search
                quantitydh.requestFocus();
            } else {
                showAlert("Not Found", "No item found with code or barcode: " + searchValue);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to search item: " + e.getMessage());
        }
    }

    public void addaction(ActionEvent actionEvent) {
        try {
            if (itemnamedh.getText().isEmpty() || quantitydh.getText().isEmpty() ||
                    labelpricedh.getText().isEmpty() || netpricedh.getText().isEmpty()) {
                showAlert("Validation Error", "Please search and enter quantity before adding");
                return;
            }

            int quantity = Integer.parseInt(quantitydh.getText());
            double unitPrice = Double.parseDouble(labelpricedh.getText());
            double discount = Double.parseDouble(discountdh.getText());

            // Determine which price to use based on ourprice checkbox state
            double ourPrice;
            if (ourprice.isSelected()) {
                ourPrice = Double.parseDouble(netpricedh.getText()); // Use net price
            } else {
                ourPrice = Double.parseDouble(labelpricedh.getText()); // Use label price
            }

            double totalPrice = ourPrice * quantity;

            BillItemDTO newItem = new BillItemDTO(
                    itemCounter++,
                    itemnamedh.getText(),
                    itemcodedh.getText(), // Include item code from search field
                    quantity,
                    unitPrice,
                    discount,
                    ourPrice,
                    totalPrice
            );

            billItems.add(newItem);
            clearInputFields();

            // Return focus to barcode field after adding
            barcode.requestFocus();

        } catch (NumberFormatException e) {
            showAlert("Number Error", "Please enter valid numbers for quantity and prices");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add item: " + e.getMessage());
        }
    }

    private void removeBillItem(BillItemDTO item) {
        billItems.remove(item);
        recalculateItemNumbers();
    }

    private void recalculateItemNumbers() {
        int counter = 1;
        for (BillItemDTO item : billItems) {
            item.setItemNo(counter++);
        }
    }

    private void clearInputFields() {
        itemcodedh.clear();
        itemnamedh.clear();
        quantitydh.clear();
        buycostdh.clear();
        labelpricedh.clear();
        wholepricedh.clear();
        discountdh.clear();
        netpricedh.clear();
    }

    // Modify the printbtnaction method to handle card payments
    public void printbtnaction(ActionEvent actionEvent) {
        boolean paymentSuccess = processPayment();

        if (paymentSuccess) {
            // Save to bill_master table
            boolean billSaved = saveBillToMaster();

            if (billSaved) {
                // Print the bill
                printBill();
                //showAlert("Success", "Bill processed, saved to database, and printed successfully");
                resetBillForm();

                // Return focus to barcode field after successful print
                barcode.requestFocus();
            } else {
                showAlert("Error", "Payment processed but failed to save bill to master table");
            }
        }
    }

    private void printBill() {
        try {
            // Get the default printer
            PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();

            if (defaultPrinter == null) {
                showAlert("Print Error", "No printer found. Please connect a printer.");
                return;
            }

            // Get shop information from database
            ShopService shopService = new ShopService();
            shopDTO shopInfo = shopService.getShop();

            // Create a printer job
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(defaultPrinter);

            // Create a custom printable for the bill
            Printable printable = (graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D g2d = (Graphics2D) graphics;
                g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                // Set default font
                Font defaultFont = new Font("Monospaced", Font.PLAIN, 9); // Reduced font size
                g2d.setFont(defaultFont);
                FontMetrics metrics = g2d.getFontMetrics();

                int y = 20; // Reduced initial spacing
                int lineHeight = metrics.getHeight() + 1; // Reduced line spacing

                // Print shop header
                if (shopInfo != null) {
                    // Shop name (centered) with larger bold font
                    String shopName = shopInfo.getShopname();
                    Font boldFont = new Font("Monospaced", Font.BOLD, 25); // Reduced size
                    g2d.setFont(boldFont);
                    FontMetrics boldMetrics = g2d.getFontMetrics();

                    int shopNameWidth = boldMetrics.stringWidth(shopName);
                    int centerX = (int) (pageFormat.getImageableWidth() / 2) - (shopNameWidth / 2);
                    g2d.drawString(shopName, centerX, y);
                    y += boldMetrics.getHeight(); // Reduced spacing after shop name

                    // Reset to default font
                    g2d.setFont(defaultFont);

                    // Address with "ADDRESS: " prefix (centered)
                    if (shopInfo.getAddress() != null && !shopInfo.getAddress().isEmpty()) {
                        String addressLine = "ADDRESS: " + shopInfo.getAddress();
                        int addressWidth = metrics.stringWidth(addressLine);
                        centerX = (int) (pageFormat.getImageableWidth() / 2) - (addressWidth / 2);
                        g2d.drawString(addressLine, centerX, y);
                        y += lineHeight;
                    }

                    // Phone numbers with "TEL: " prefix (centered)
                    String phones = "TEL: ";
                    if (shopInfo.getPhone1() != null && !shopInfo.getPhone1().isEmpty()) {
                        phones += shopInfo.getPhone1();
                    }
                    if (shopInfo.getPhone2() != null && !shopInfo.getPhone2().isEmpty()) {
                        if (!phones.equals("TEL: ")) phones += " / ";
                        phones += shopInfo.getPhone2();
                    }
                    if (!phones.equals("TEL: ")) {
                        int phonesWidth = metrics.stringWidth(phones);
                        centerX = (int) (pageFormat.getImageableWidth() / 2) - (phonesWidth / 2);
                        g2d.drawString(phones, centerX, y);
                        y += lineHeight;
                    }

                    // Open and close time in one row (centered)
                    if ((shopInfo.getOpentime() != null && !shopInfo.getOpentime().isEmpty()) ||
                            (shopInfo.getClosetime() != null && !shopInfo.getClosetime().isEmpty())) {

                        String timeLine = "";
                        if (shopInfo.getOpentime() != null && !shopInfo.getOpentime().isEmpty()) {
                            timeLine = "OPEN: " + shopInfo.getOpentime();
                        }
                        if (shopInfo.getClosetime() != null && !shopInfo.getClosetime().isEmpty()) {
                            if (!timeLine.isEmpty()) timeLine += " - ";
                            timeLine += "CLOSE: " + shopInfo.getClosetime();
                        }

                        int timeWidth = metrics.stringWidth(timeLine);
                        centerX = (int) (pageFormat.getImageableWidth() / 2) - (timeWidth / 2);
                        g2d.drawString(timeLine, centerX, y);
                        y += lineHeight;
                    }

                    // Separator line
                    g2d.drawString("--------------------------------", 0, y);
                    y += lineHeight;
                } else {
                    // Fallback header if no shop info
                    g2d.drawString("================================", 0, y);
                    y += lineHeight;
                    g2d.drawString("        STORE RECEIPT", 0, y);
                    y += lineHeight;
                    g2d.drawString("================================", 0, y);
                    y += lineHeight;
                }

                // Print date and time in one row
                String dateTime = "Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) +
                        "  Time: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                g2d.drawString(dateTime, 0, y);
                y += lineHeight;

                // Print user row
                String user = "User: " + username.getText();
                g2d.drawString(user, 0, y);
                y += lineHeight;

                // Print customer row
                String customerName = customerdh.getSelectionModel().getSelectedItem();
                String customer = "Customer: " + (customerName != null ? customerName : "N/A");
                g2d.drawString(customer, 0, y);
                y += lineHeight;

                // Print items count
                g2d.drawString("Items: " + itemquntity.getText(), 0, y);
                y += lineHeight;

                // Print items header with two rows
                // First row: No and Item
                String headerRow1 = String.format("%-2s %-16s", "No", "Item");
                g2d.drawString(headerRow1, 0, y);
                y += lineHeight;

                // Second row: Qty, Unit Price, Our Price, Total
                String headerRow2 = String.format("%-4s %7s %7s %7s", "Qty", "Unit Price", "Our Price", "Total");
                g2d.drawString(headerRow2, 2, y); // Indent slightly for alignment
                y += lineHeight;

                // Header separator
                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                // Print items with two-row format
                int itemNumber = 1;
                for (BillItemDTO item : billItems) {
                    // First row: No and Item Name
                    String itemRow1 = String.format("%-2s %-16s",
                            itemNumber++,
                            truncateString(item.getItemName(), 16));
                    g2d.drawString(itemRow1, 0, y);
                    y += lineHeight;

                    // Second row: Qty, Unit Price, Our Price, Total
                    String itemRow2 = String.format("%-4d %7.2f %7.2f %7.2f",
                            item.getQuantity(),
                            item.getUnitPrice(),
                            item.getOurPrice(),
                            item.getTotalPrice());
                    g2d.drawString(itemRow2, 2, y); // Indent slightly for alignment
                    y += lineHeight;
                }

                // Totals section
                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                // Print totals with right alignment
                g2d.drawString(String.format("%-15s %15.2f", "Total:", Double.parseDouble(totalprice.getText())), 0, y);
                y += lineHeight;

                if (!discountprice.getText().isEmpty() && Double.parseDouble(discountprice.getText()) > 0) {
                    g2d.drawString(String.format("%-15s %15.2f", "Discount:", Double.parseDouble(discountprice.getText())), 0, y);
                    y += lineHeight;
                }

                if (!exchange.getText().isEmpty() && Double.parseDouble(exchange.getText()) > 0) {
                    g2d.drawString(String.format("%-15s %15.2f", "Exchange:", Double.parseDouble(exchange.getText())), 0, y);
                    y += lineHeight;
                }

                // Net Total section with enhanced formatting
                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                // Set larger bold font for net total
                Font boldLargeFont = new Font("Monospaced", Font.BOLD, 12); // Reduced size
                g2d.setFont(boldLargeFont);
                FontMetrics boldMetrics = g2d.getFontMetrics();

                String netTotalText = "NET TOTAL:";
                String netTotalValue = String.format("%.2f", Double.parseDouble(netprice.getText()));

                // Calculate positions for centering
                int netTotalTextWidth = boldMetrics.stringWidth(netTotalText);
                int netTotalValueWidth = boldMetrics.stringWidth(netTotalValue);
                int totalWidth = netTotalTextWidth + netTotalValueWidth + 3; // 3 spaces between

                int centerX = (int) (pageFormat.getImageableWidth() / 2) - (totalWidth / 2);

                g2d.drawString(netTotalText, centerX, y);
                g2d.drawString(netTotalValue, centerX + netTotalTextWidth + 3, y);
                y += boldMetrics.getHeight();

                // Reset to default font
                g2d.setFont(defaultFont);
                metrics = g2d.getFontMetrics();
                lineHeight = metrics.getHeight() + 1;

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                // Print payment method
                String paymentMethod = paymethod.getSelectionModel().getSelectedItem();
                g2d.drawString("Payment: " + paymentMethod, 0, y);
                y += lineHeight;

                if ("CASH".equals(paymentMethod) || "CARD AND CASH".equals(paymentMethod)) {
                    g2d.drawString(String.format("%-15s %15.2f", "Cash:", Double.parseDouble(cashamount.getText())), 0, y);
                    y += lineHeight;
                    g2d.drawString(String.format("%-15s %15.2f", "Balance:", Double.parseDouble(cashbalance.getText())), 0, y);
                    y += lineHeight;
                }

                if ("CARD".equals(paymentMethod) || "CARD AND CASH".equals(paymentMethod)) {
                    double cardAmount = "CARD".equals(paymentMethod) ?
                            Double.parseDouble(netprice.getText()) :
                            Double.parseDouble(cardamount.getText());
                    g2d.drawString(String.format("%-15s %15.2f", "Card:", cardAmount), 0, y);
                    y += lineHeight;
                }

                // Footer
                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                // Thank you message centered
                String thankYou = "THANK YOU FOR SHOPPING!";
                int thankYouWidth = metrics.stringWidth(thankYou);
                int centerXThankYou = (int) (pageFormat.getImageableWidth() / 2) - (thankYouWidth / 2);
                g2d.drawString(thankYou, centerXThankYou, y);
                y += lineHeight;

                g2d.drawString("--------------------------------", 0, y);

                return Printable.PAGE_EXISTS;
            };

            // Set up page format
            PageFormat pageFormat = job.defaultPage();
            Paper paper = new Paper();
            double margin = 5; // 5mm margin
            paper.setImageableArea(margin, margin, paper.getWidth() - margin * 2, paper.getHeight() - margin * 2);
            pageFormat.setPaper(paper);
            pageFormat.setOrientation(PageFormat.PORTRAIT);

            // Set the printable content
            job.setPrintable(printable, pageFormat);

            try {
                // Print the job
                job.print();
                System.out.println("Bill printed successfully");
            } catch (PrinterException e) {
                showAlert("Print Error", "Failed to print bill: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to initialize printing: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private String truncateString(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private boolean handleCardPayment() {
        if (billItems.isEmpty()) {
            showAlert("Validation Error", "No items added to the bill");
            return false;
        }

        CardDTO cardDTO = new CardDTO(
                billdate.getValue(),
                Integer.parseInt(itemquntity.getText()),
                Double.parseDouble(totalprice.getText()),
                Double.parseDouble(netprice.getText()),
                "CARD"
        );

        return cardService.saveCardBill(cardDTO, billItems);
    }

    private boolean handleCardAndCashPayment() {
        if (cashamount.getText().isEmpty() || cardamount.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter both cash and card amounts for CARD AND CASH payment");
            return false;
        }

        if (billItems.isEmpty()) {
            showAlert("Validation Error", "No items added to the bill");
            return false;
        }

        try {
            double cashAmount = Double.parseDouble(cashamount.getText());
            double cardAmount = Double.parseDouble(cardamount.getText());
            double totalNetPrice = Double.parseDouble(netprice.getText());

            // Validate that cash + card equals the total net price
            if (Math.abs((cashAmount + cardAmount) - totalNetPrice) > 0.01) {
                showAlert("Validation Error", "Cash amount + Card amount must equal the Net Price");
                return false;
            }

            // Save cash portion to cashbill
            CashbillDTO cashbillDTO = new CashbillDTO(
                    billdate.getValue(),
                    Integer.parseInt(itemquntity.getText()),
                    Double.parseDouble(totalprice.getText()),
                    cashAmount,  // Use cash amount as net price for cash portion
                    "CARD AND CASH"  // Indicate this is a split payment
            );

            boolean cashSaved = cashbillService.saveCashBill(cashbillDTO, billItems);

            // Save card portion to cardbill
            CardDTO cardDTO = new CardDTO(
                    billdate.getValue(),
                    Integer.parseInt(itemquntity.getText()),
                    Double.parseDouble(totalprice.getText()),
                    cardAmount,  // Use card amount as net price for card portion
                    "CARD AND CASH"  // Indicate this is a split payment
            );

            boolean cardSaved = cardService.saveCardBill(cardDTO, billItems);

            return cashSaved && cardSaved;

        } catch (NumberFormatException e) {
            showAlert("Number Error", "Please enter valid numbers for cash and card amounts");
            return false;
        }
    }

    private void updateItemQuantitiesInGRN() {
        // First validate all items have enough stock
        for (BillItemDTO item : billItems) {
            try {
                String itemCode = item.getItemCode();
                if (itemCode == null || itemCode.isEmpty()) {
                    showAlert("Error", "Item code is missing for: " + item.getItemName());
                    return;
                }

                GrnDTO grnItem = grnService.getGrnByItemCode(itemCode);
                if (grnItem == null) {
                    showAlert("Error", "Item not found in inventory: " + item.getItemName());
                    return;
                }

                // Check stock before processing
                if (grnItem.getQuantity() < item.getQuantity()) {
                    showAlert("Stock Error",
                            "Not enough stock for item: " + grnItem.getItemName() +
                                    "\nAvailable: " + grnItem.getQuantity() +
                                    "\nRequested: " + item.getQuantity());
                    return;
                }
            } catch (Exception e) {
                showAlert("Error", "Failed to check stock for item: " + item.getItemName() +
                        "\nError: " + e.getMessage());
                return;
            }
        }

        // Now actually update quantities for all items
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false); // Start transaction

            boolean allUpdatesSuccessful = true;
            StringBuilder errorMessages = new StringBuilder();

            for (BillItemDTO item : billItems) {
                try {
                    String itemCode = item.getItemCode();

                    // Get the item with FOR UPDATE lock
                    GrnDTO grnItem = grnService.getGrnByItemCodeForUpdate(itemCode, connection);

                    if (grnItem != null) {
                        int originalQty = grnItem.getQuantity();
                        int newQuantity = originalQty - item.getQuantity();

                        // Double-check we have enough stock
                        if (newQuantity < 0) {
                            errorMessages.append("Insufficient stock for: ")
                                    .append(grnItem.getItemName())
                                    .append(" (Available: ").append(originalQty)
                                    .append(", Required: ").append(item.getQuantity())
                                    .append(")\n");
                            allUpdatesSuccessful = false;
                            continue;
                        }

                        // Update the quantity
                        grnItem.setQuantity(newQuantity);
                        boolean updateSuccess = grnService.updateGrn(grnItem, connection);

                        if (!updateSuccess) {
                            errorMessages.append("Failed to update quantity for: ")
                                    .append(grnItem.getItemName()).append("\n");
                            allUpdatesSuccessful = false;
                        } else {
                            System.out.println("Successfully updated " + grnItem.getItemName() +
                                    " (Code: " + itemCode + ") from " + originalQty +
                                    " to " + newQuantity);

                            // Check for low stock after update
                            if (newQuantity < 10) {
                                Platform.runLater(() ->
                                        showAlert("Low Stock Alert",
                                                grnItem.getItemName() +
                                                        " is now low on stock: " + newQuantity));
                            }
                        }
                    } else {
                        errorMessages.append("Item not found in database: ")
                                .append(item.getItemName())
                                .append(" (Code: ").append(itemCode).append(")\n");
                        allUpdatesSuccessful = false;
                    }
                } catch (Exception e) {
                    errorMessages.append("Error updating item ")
                            .append(item.getItemName())
                            .append(": ").append(e.getMessage()).append("\n");
                    allUpdatesSuccessful = false;
                }
            }

            if (!allUpdatesSuccessful) {
                // Rollback transaction if any update failed
                try {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    errorMessages.append("Failed to rollback transaction: ")
                            .append(rollbackEx.getMessage());
                }

                showAlert("Update Failed",
                        "Some items could not be updated:\n\n" + errorMessages.toString());
                return;
            }

            // Commit transaction if all updates succeeded
            try {
                connection.commit();
                System.out.println("All inventory updates committed successfully");

                // Show success message
                Platform.runLater(() ->
                        showAlert("Success", "Stock updated successfully for all items"));

            } catch (SQLException commitEx) {
                try {
                    if (connection != null) {
                        connection.rollback();
                    }
                } catch (SQLException rollbackEx) {
                    commitEx.addSuppressed(rollbackEx);
                }
                showAlert("Commit Error", "Failed to commit transaction: " + commitEx.getMessage());
                commitEx.printStackTrace();
            }

        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            showAlert("Database Error", "Failed to update inventory: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true); // Reset auto-commit
                    // Don't close the connection here - let the connection pool handle it
                    // connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Modify handleCashPayment and handleCreditPayment to return boolean
    private boolean handleCashPayment() {
        if (cashamount.getText().isEmpty()) {
            showAlert("Validation Error", "Please enter cash amount for CASH payment");
            return false;
        }
        if (billItems.isEmpty()) {
            showAlert("Validation Error", "No items added to the bill");
            return false;
        }

        CashbillDTO cashbillDTO = new CashbillDTO(
                billdate.getValue(),
                Integer.parseInt(itemquntity.getText()),
                Double.parseDouble(totalprice.getText()),
                Double.parseDouble(netprice.getText()),
                "CASH"
        );

        return cashbillService.saveCashBill(cashbillDTO, billItems);
    }

    private boolean handleCreditPayment(String customerName) {
        if (customerName == null || customerName.isEmpty()) {
            showAlert("Validation Error", "Please select a customer for CREDIT payment");
            return false;
        }

        Creditbill creditbill = new Creditbill(
                customerName,
                billdate.getValue(),
                Integer.parseInt(itemquntity.getText()),
                Double.parseDouble(totalprice.getText()),
                Double.parseDouble(netprice.getText()),
                "CREDIT"
        );

        CreditbillDTO creditbillDTO = new CreditbillDTO(creditbill);
        return creditbillService.saveCreditBill(creditbillDTO, billItems);
    }




    private void resetBillForm() {
        billdate.setValue(LocalDate.now()); // Reset to today's date
        itemquntity.clear();
        totalprice.clear();
        netprice.clear();
        discountprice.clear();
        discountpricepr.clear();
        exchange.clear();
        cashamount.clear();
        cardamount.clear(); // Clear card amount as well
        cashbalance.clear();
        paymethod.getSelectionModel().selectFirst();
        customerdh.getSelectionModel().clearSelection();
        billItems.clear();
        itemCounter = 1;
        enterPressCount = 0; // Reset enter press count

        // Generate new bill ID for the new bill
        generateAndDisplayBillId();

        // Hide card amount field if not needed
        cardamount.setVisible(false);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void clearaction(ActionEvent actionEvent) {
        // Clear combo box selection
        customerdh.getSelectionModel().clearSelection();

        // Clear all text fields
        barcode.clear();
        itemcodedh.clear();
        quantitydh.clear();
        itemnamedh.clear();
        buycostdh.clear();
        labelpricedh.clear();
        wholepricedh.clear();
        discountdh.clear();
        netpricedh.clear();

        // Set focus back to barcode field for convenience
        barcode.requestFocus();
    }


    private boolean processPayment() {
        try {
            String paymentMethod = paymethod.getSelectionModel().getSelectedItem();
            String customerName = customerdh.getSelectionModel().getSelectedItem();

            if (billdate.getValue() == null || itemquntity.getText().isEmpty() ||
                    totalprice.getText().isEmpty() || netprice.getText().isEmpty()) {
                showAlert("Validation Error", "Please complete all required fields");
                return false;
            }

            // Check for low stock items
            boolean hasLowStock = false;
            StringBuilder lowStockItems = new StringBuilder();

            for (BillItemDTO item : billItems) {
                try {
                    GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                    if (grnItem != null && grnItem.getQuantity() < 10) {
                        hasLowStock = true;
                        lowStockItems.append("- ").append(grnItem.getItemName())
                                .append(" (Current stock: ").append(grnItem.getQuantity()).append(")\n");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Error", "Failed to check stock for item: " + e.getMessage());
                }
            }

            if (hasLowStock) {
                showAlert("Low Stock Warning",
                        "The following items have low stock (less than 10):\n\n" +
                                lowStockItems.toString());
            }

            // Process payment based on type
            boolean paymentSuccess = false;
            switch (paymentMethod.toUpperCase()) {
                case "CASH":
                    paymentSuccess = handleCashPayment();
                    break;
                case "CREDIT":
                    paymentSuccess = handleCreditPayment(customerName);
                    break;
                case "CARD":
                    paymentSuccess = handleCardPayment();
                    break;
                case "CARD AND CASH":
                    paymentSuccess = handleCardAndCashPayment();
                    break;
                default:
                    showAlert("Validation Error", "Please select a valid payment method");
                    return false;
            }

            // If payment was successful, update item quantities in GRN
            if (paymentSuccess) {
                updateItemQuantitiesInGRN();
                return true;
            }

            return false;

        } catch (NumberFormatException e) {
            showAlert("Number Error", "Please enter valid numbers for quantities and prices");
            return false;
        } catch (Exception e) {
            showAlert("Error", "Failed to save bill: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void eprintbtnaction(ActionEvent actionEvent) {
        boolean paymentSuccess = processPayment();

        if (paymentSuccess) {
            // Save to bill_master table
            boolean billSaved = saveBillToMaster();

            if (billSaved) {
                // Only save to database, don't print
                showAlert("Success", "Bill processed successfully and saved to database (No print)");
                resetBillForm();

                // Return focus to barcode field after successful save
                barcode.requestFocus();
            } else {
                showAlert("Error", "Payment processed but failed to save bill to master table");
            }
        }
    }


    private boolean saveBillToMaster() {
        try {
            // Prepare BillMasterDTO with all data from dashboard
            BillMasterDTO billMasterDTO = new BillMasterDTO(
                    billid.getText(), // bill_id
                    billdate.getValue(), // bill_date
                    LocalTime.now(), // bill_time (current time)
                    customerdh.getSelectionModel().getSelectedItem() != null ?
                            customerdh.getSelectionModel().getSelectedItem() : "N/A", // customer_name
                    username.getText(), // user_name
                    !itemquntity.getText().isEmpty() ? Integer.parseInt(itemquntity.getText()) : 0, // item_quantity
                    !totalprice.getText().isEmpty() ? Double.parseDouble(totalprice.getText()) : 0.0, // total_price
                    !discountprice.getText().isEmpty() ? Double.parseDouble(discountprice.getText()) : 0.0, // discount_price
                    !exchange.getText().isEmpty() ? Double.parseDouble(exchange.getText()) : 0.0, // exchange
                    !netprice.getText().isEmpty() ? Double.parseDouble(netprice.getText()) : 0.0, // net_price
                    paymethod.getSelectionModel().getSelectedItem(), // payment_method
                    !cardamount.getText().isEmpty() ? Double.parseDouble(cardamount.getText()) : 0.0, // card_amount
                    !cashbalance.getText().isEmpty() ? Double.parseDouble(cashbalance.getText()) : 0.0 // cash_balance
            );

            // Save bill master
            boolean masterSaved = billMasterService.saveBillMaster(billMasterDTO);

            // Save bill items
            boolean itemsSaved = billItemsService.saveBillItems(billItems, billid.getText());

            return masterSaved && itemsSaved;

        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid number format in bill data: " + e.getMessage());
            return false;
        } catch (Exception e) {
            showAlert("Error", "Failed to save bill to database: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    // Navigation methods
    public void grn(ActionEvent actionEvent) throws IOException {
        if (grnbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GrnList.fxml"));
        Parent root = loader.load();

        GrnListController controller = loader.getController();
        controller.setUserData(loggedInUsername, loggedInUserRole);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("GRN List");
        stage.show();
    }

    public void item(ActionEvent actionEvent) throws IOException {

        if (itembtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ItemList.fxml"));
        Parent root = loader.load();

        ItemListController controller = loader.getController();
        controller.setUserData(loggedInUsername, loggedInUserRole);

        // Create a new stage (window) instead of using the current stage
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Item List");
        stage.show();

        // Optional: Set the new window as a child of the main window
        // Stage mainStage = (Stage) itembtn.getScene().getWindow();
        // stage.initOwner(mainStage);
    }

    public void customer(ActionEvent actionEvent) throws IOException {
        if (customerbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/CustomerList.fxml", "Customer List");
    }

    public void credit(ActionEvent actionEvent) throws IOException {
        if (creditbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/CreditList.fxml", "Credit List");
    }



    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public void cancelbtnaction(ActionEvent actionEvent) {
        resetBillForm();
        barcode.requestFocus(); // Return focus to barcode field
    }

    public void register(ActionEvent actionEvent) throws IOException {
        if (registerbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/Register.fxml", "Register List");
    }

    public void cash(ActionEvent actionEvent) throws IOException {
        if (cashbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/Cashbilllist.fxml", "Cash List");
    }

    public void stock(ActionEvent actionEvent) throws IOException {
        if (stockbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/StockAdjust.fxml", "Stock List");
    }

    public void report(ActionEvent actionEvent) throws IOException {
        if (reportbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/AllReport.fxml", "Stock List");
    }

    public void card(ActionEvent actionEvent) throws IOException {
        if (cardbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/CardBillList.fxml", "Card Bill List");
    }

    // Helper method to show permission alert
    private void showPermissionAlert() {
        showAlert("Permission Denied",
                "Your role (" + loggedInUserRole + ") does not have permission to access this functionality.");
    }


}