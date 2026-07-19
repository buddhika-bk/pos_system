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

import java.net.URL;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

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

import lk.webpoint.dto.CustomerCreditDTO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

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
    private final CardService cardService = new CardService(
            new CardRepoImpl(),
            new CardBillItemRepoImpl()
    );

    // Bill Saving Services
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
    public Button supplierbtn;
    public TextField totalbalance;
    public TextField creditbalance;
    public Button retunbtn;
    public CheckBox normalprocess;
    private int itemCounter = 1;

    // Add these fields to store user information at the class level
    private String loggedInUsername;
    private String loggedInUserRole;

    // Timer for real-time clock
    private Timer clockTimer;

    // Track keyboard state
    private int enterPressCount = 0;

    // Flag for normal process mode
    private boolean isNormalProcessMode = false;

    @FXML
    public void initialize() {
        loadCustomerNames();
        setupBillItemTable();
        setupPaymentMethod();
        setupRealTimeUpdates();
        setupDateTimeDisplay();
        setupBarcodeAndItemCodeHandling(); // New method for barcode + item code handling
        setupKeyboardShortcuts();
        setupNumericTextField(discountpricepr);

        // Set billdate to today's date
        billdate.setValue(LocalDate.now());

        setupCustomerCreditBalanceListener();

        // Generate and display bill ID
        generateAndDisplayBillId();

        // Set up wholecheck checkbox listener
        wholecheck.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                updateBillItemsForWholesale();
            } else {
                updateBillItemsForRetail();
            }
            updateCalculations();
        });

        // Set up ourprice checkbox listener
        ourprice.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                updateBillItemsForOurPrice();
            } else {
                updateBillItemsForNormalPrice();
            }
            updateCalculations();
        });

        // Set up normalprocess checkbox listener
        normalprocess.selectedProperty().addListener((observable, oldValue, newValue) -> {
            isNormalProcessMode = newValue;
            if (newValue) {
                // Normal process mode - show additional fields
                itemnamedh.setVisible(true);
                buycostdh.setVisible(true);
                labelpricedh.setVisible(true);
                wholepricedh.setVisible(true);
                discountdh.setVisible(true);
                netpricedh.setVisible(true);
                quantitydh.setVisible(true);
                addbtn.setVisible(true);
                searchdh.setVisible(false);
            } else {
                // Quick scan mode - hide additional fields
                itemnamedh.setVisible(false);
                buycostdh.setVisible(false);
                labelpricedh.setVisible(false);
                wholepricedh.setVisible(false);
                discountdh.setVisible(false);
                netpricedh.setVisible(false);
                quantitydh.setVisible(false);
                addbtn.setVisible(false);
                searchdh.setVisible(true);
            }
        });

        // Initialize default visibility
        isNormalProcessMode = false;
        itemnamedh.setVisible(false);
        buycostdh.setVisible(false);
        labelpricedh.setVisible(false);
        wholepricedh.setVisible(false);
        discountdh.setVisible(false);
        netpricedh.setVisible(false);
        quantitydh.setVisible(false);
        addbtn.setVisible(false);
        searchdh.setVisible(true);

        Platform.runLater(() -> {
            // Focus on item code field at startup
            itemcodedh.requestFocus();

            // Update username and role labels if they were set
            if (loggedInUsername != null && username != null) {
                username.setText(loggedInUsername);
            }
            if (loggedInUserRole != null && userrole != null) {
                userrole.setText(loggedInUserRole);
                generateAndDisplayBillId();
                setupRoleBasedAccess();
            }
        });
    }

    // ===== NEW METHOD: Unified barcode and item code handling =====
    private void setupBarcodeAndItemCodeHandling() {
        // Handle ENTER key on itemcodedh - directly add item to table
        itemcodedh.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                String itemCode = itemcodedh.getText().trim();
                if (!itemCode.isEmpty()) {
                    if (isNormalProcessMode) {
                        // In normal process mode, search and populate fields first
                        searchAndPopulateItemDetails(itemCode);
                    } else {
                        // Quick scan mode - add directly to table
                        addItemByCodeOrBarcode(itemCode);
                    }
                }
            }
        });

        // Handle barcode scanner input (rapid key presses) - only in quick scan mode
        barcode.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                String barcodeValue = barcode.getText().trim();
                if (!barcodeValue.isEmpty() && !isNormalProcessMode) {
                    addItemByCodeOrBarcode(barcodeValue);
                }
            }
        });

        // Handle ENTER key on quantitydh in normal process mode
        quantitydh.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && isNormalProcessMode) {
                event.consume();
                addItemFromFields();
            }
        });

        // Focus on item code field when scene is ready
        Platform.runLater(() -> itemcodedh.requestFocus());
    }

    // ===== Search and populate item details in normal process mode =====
    private void searchAndPopulateItemDetails(String searchValue) {
        try {
            if (searchValue == null || searchValue.isEmpty()) {
                return;
            }

            GrnDTO grnItem = null;

            // First try to find by item code
            grnItem = grnService.getGrnByItemCode(searchValue);

            // If not found by item code, try by barcode
            if (grnItem == null) {
                grnItem = grnService.getGrnByBarcode(searchValue);
            }

            if (grnItem == null) {
                showAlert("Not Found", "No item found with code or barcode: " + searchValue);
                clearSearchFields();
                return;
            }

            // Populate fields with item details
            itemnamedh.setText(grnItem.getItemName());
            buycostdh.setText(String.format("%.2f", grnItem.getBuyingCost()));
            labelpricedh.setText(String.format("%.2f", grnItem.getLabelPrice()));
            wholepricedh.setText(String.format("%.2f", grnItem.getWholePrice()));
            discountdh.setText(String.format("%.2f", grnItem.getDiscountPrice()));
            netpricedh.setText(String.format("%.2f", grnItem.getNetPrice()));

            // Store the item code in a hidden way for later use
            itemcodedh.setText(grnItem.getItemCode());

            // Set focus to quantity field
            Platform.runLater(() -> quantitydh.requestFocus());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to search item: " + e.getMessage());
        }
    }

    // ===== Add item from fields in normal process mode =====
    private void addItemFromFields() {
        try {
            String itemCode = itemcodedh.getText().trim();
            String itemName = itemnamedh.getText().trim();
            String quantityText = quantitydh.getText().trim();

            if (itemCode.isEmpty() || itemName.isEmpty() || quantityText.isEmpty()) {
                showAlert("Validation Error", "Please fill all fields (Item Code, Item Name, Quantity)");
                return;
            }

            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                showAlert("Validation Error", "Quantity must be greater than 0");
                return;
            }

            GrnDTO grnItem = grnService.getGrnByItemCode(itemCode);
            if (grnItem == null) {
                showAlert("Not Found", "Item not found in inventory: " + itemName);
                return;
            }

            // Check if item already exists in bill
            for (BillItemDTO existingItem : billItems) {
                if (existingItem.getItemCode().equals(itemCode)) {
                    // Item exists - increment quantity
                    existingItem.setQuantity(existingItem.getQuantity() + quantity);
                    double priceToUse = getPriceBasedOnCheckbox(grnItem);
                    existingItem.setOurPrice(priceToUse);
                    existingItem.setTotalPrice(priceToUse * existingItem.getQuantity());
                    billitemtable.refresh();
                    updateCalculations();
                    clearNormalProcessFields();
                    return;
                }
            }

            // Add new item to bill
            double priceToUse = getPriceBasedOnCheckbox(grnItem);

            BillItemDTO newItem = new BillItemDTO(
                    itemCounter++,
                    grnItem.getItemName(),
                    grnItem.getItemCode(),
                    quantity,
                    grnItem.getLabelPrice(),
                    grnItem.getDiscountPrice(),
                    priceToUse,
                    priceToUse * quantity
            );

            billItems.add(newItem);
            billitemtable.scrollTo(newItem);
            updateCalculations();

            // Clear fields for next entry
            clearNormalProcessFields();

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid quantity number");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add item: " + e.getMessage());
        }
    }

    // ===== Clear normal process fields =====
    private void clearNormalProcessFields() {
        Platform.runLater(() -> {
            itemcodedh.clear();
            itemnamedh.clear();
            buycostdh.clear();
            labelpricedh.clear();
            wholepricedh.clear();
            discountdh.clear();
            netpricedh.clear();
            quantitydh.clear();
            itemcodedh.requestFocus();
        });
    }

    // ===== NEW METHOD: Unified item lookup and add =====
    private void addItemByCodeOrBarcode(String searchValue) {
        try {
            if (searchValue == null || searchValue.isEmpty()) {
                return;
            }

            GrnDTO grnItem = null;

            // First try to find by item code
            grnItem = grnService.getGrnByItemCode(searchValue);

            // If not found by item code, try by barcode
            if (grnItem == null) {
                grnItem = grnService.getGrnByBarcode(searchValue);
            }

            if (grnItem == null) {
                // Item not found - show alert and clear field
                showAlert("Not Found", "No item found with code or barcode: " + searchValue);
                clearSearchFields();
                return;
            }

            // Check if item already exists in bill
            for (BillItemDTO existingItem : billItems) {
                if (existingItem.getItemCode().equals(grnItem.getItemCode())) {
                    // Item exists - increment quantity
                    existingItem.setQuantity(existingItem.getQuantity() + 1);
                    double priceToUse = getPriceBasedOnCheckbox(grnItem);
                    existingItem.setOurPrice(priceToUse);
                    existingItem.setTotalPrice(priceToUse * existingItem.getQuantity());
                    billitemtable.refresh();
                    updateCalculations();
                    clearSearchFields();
                    return;
                }
            }

            // Add new item to bill with quantity 1
            double priceToUse = getPriceBasedOnCheckbox(grnItem);

            BillItemDTO newItem = new BillItemDTO(
                    itemCounter++,
                    grnItem.getItemName(),
                    grnItem.getItemCode(),
                    1, // Default quantity = 1
                    grnItem.getLabelPrice(),
                    grnItem.getDiscountPrice(),
                    priceToUse,
                    priceToUse // Total price = selected price * 1
            );

            billItems.add(newItem);
            billitemtable.scrollTo(newItem);
            updateCalculations();

            // Clear search fields for next item
            clearSearchFields();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add item: " + e.getMessage());
        }
    }

    // Helper method to get price based on checkbox state
    private double getPriceBasedOnCheckbox(GrnDTO grnItem) {
        if (wholecheck.isSelected()) {
            return grnItem.getWholePrice();
        } else if (ourprice.isSelected()) {
            return grnItem.getNetPrice();
        } else {
            return grnItem.getLabelPrice();
        }
    }

    // Helper method to clear search fields after adding
    private void clearSearchFields() {
        Platform.runLater(() -> {
            itemcodedh.clear();
            barcode.clear();
            // Keep focus on item code field for next scan
            itemcodedh.requestFocus();
        });
    }

    // ===== UPDATED: Update bill items with price changes =====
    private void updateBillItemsForWholesale() {
        for (BillItemDTO item : billItems) {
            try {
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double wholesalePrice = grnItem.getWholePrice();
                    item.setOurPrice(wholesalePrice);
                    item.setTotalPrice(wholesalePrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        billitemtable.refresh();
        updateCalculations();
    }

    private void updateBillItemsForOurPrice() {
        for (BillItemDTO item : billItems) {
            try {
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double netPrice = grnItem.getNetPrice();
                    item.setOurPrice(netPrice);
                    item.setTotalPrice(netPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        billitemtable.refresh();
        updateCalculations();
    }

    private void updateBillItemsForNormalPrice() {
        for (BillItemDTO item : billItems) {
            try {
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double labelPrice = grnItem.getLabelPrice();
                    item.setOurPrice(labelPrice);
                    item.setTotalPrice(labelPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        billitemtable.refresh();
        updateCalculations();
    }

    private void updateBillItemsForRetail() {
        for (BillItemDTO item : billItems) {
            try {
                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                if (grnItem != null) {
                    double retailPrice = grnItem.getNetPrice();
                    item.setOurPrice(retailPrice);
                    item.setTotalPrice(retailPrice * item.getQuantity());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        billitemtable.refresh();
        updateCalculations();
    }

    // ===== Setup Customer Credit Balance Listener =====
    private void setupCustomerCreditBalanceListener() {
        customerdh.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
                    if (newValue != null && !newValue.isEmpty()) {
                        loadCustomerCreditBalance(newValue);
                    } else {
                        creditbalance.setText("0.00");
                        totalbalance.setText("0.00");
                    }
                }
        );

        customerdh.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isEmpty()) {
                loadCustomerCreditBalance(newVal);
            }
        });
    }

    private void loadCustomerCreditBalance(String customerName) {
        try {
            String selectedCustomer = customerdh.getSelectionModel().getSelectedItem();
            if (selectedCustomer == null || selectedCustomer.isEmpty()) {
                creditbalance.setText("0.00");
                totalbalance.setText("0.00");
                return;
            }

            int customerId = getCustomerIdByName(selectedCustomer);
            if (customerId == -1) {
                creditbalance.setText("0.00");
                totalbalance.setText("0.00");
                return;
            }

            CustomerCreditService creditService = new CustomerCreditService();
            double creditBalance = creditService.getTotalBalanceByCustomerId(customerId);
            double totalCreditValue = creditService.getTotalCreditValueByCustomerId(customerId);

            creditbalance.setText(String.format("%.2f", creditBalance));
            totalbalance.setText(String.format("%.2f", totalCreditValue));

            if (creditBalance > 0) {
                creditbalance.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                creditbalance.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            }

        } catch (Exception e) {
            System.err.println("Failed to load customer credit balance: " + e.getMessage());
            e.printStackTrace();
            creditbalance.setText("0.00");
            totalbalance.setText("0.00");
            creditbalance.setStyle("");
        }
    }

    private int getCustomerIdByName(String customerName) {
        try {
            List<CustomerDTO> customers = customerService.getAllCustomers();
            for (CustomerDTO customer : customers) {
                if (customer.getName().equalsIgnoreCase(customerName)) {
                    return customer.getId();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ===== Bill ID Generation =====
    private String generateBillId() {
        try {
            LocalDateTime now = LocalDateTime.now();
            String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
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
            String datePart = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
            String timePart = now.format(DateTimeFormatter.ofPattern("HHmm"));
            String rolePart = loggedInUserRole != null ?
                    loggedInUserRole.substring(0, Math.min(3, loggedInUserRole.length())).toUpperCase() :
                    "SYS";
            int randomPart = (int) (Math.random() * 90) + 10;
            return datePart + "-" + timePart + "-" + rolePart + "-" + randomPart;
        } catch (Exception e) {
            e.printStackTrace();
            return "BL" + System.currentTimeMillis();
        }
    }

    private void generateAndDisplayBillId() {
        String newBillId = generateBillId();
        billid.setText(newBillId);
        billid.setEditable(false);
        billid.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #666;");
    }

    // ===== Setup Numeric TextField =====
    private void setupNumericTextField(TextField textField) {
        TextFormatter<String> textFormatter = new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) {
                return change;
            }
            if (newText.matches("^\\d*\\.?\\d*$")) {
                if (newText.chars().filter(ch -> ch == '.').count() > 1) {
                    return null;
                }
                return change;
            }
            return null;
        });
        textField.setTextFormatter(textFormatter);
    }

    // ===== Keyboard Shortcuts =====
    private void setupKeyboardShortcuts() {
        Scene scene = itemcodedh.getScene();
        if (scene != null) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPress);
        }
    }

    private void handleKeyPress(KeyEvent event) {
        // Ctrl+Enter for print
        if (event.isControlDown() && event.getCode() == KeyCode.ENTER) {
            event.consume();
            if (printbtn != null) {
                printbtn.fire();
            }
            return;
        }

        // Ctrl+P for print
        if (event.isControlDown() && event.getCode() == KeyCode.P) {
            event.consume();
            if (printbtn != null) {
                printbtn.fire();
            }
            return;
        }

        // Ctrl+E for e-print
        if (event.isControlDown() && event.getCode() == KeyCode.E) {
            event.consume();
            if (eprintbtn != null) {
                eprintbtn.fire();
            }
            return;
        }

        // Ctrl+C for clearing
        if (event.isControlDown() && event.getCode() == KeyCode.C) {
            event.consume();
            resetBillForm();
            return;
        }

        // F1 for focus on item code
        if (event.getCode() == KeyCode.F1) {
            event.consume();
            itemcodedh.requestFocus();
        }

        // Tab key - move focus to item code if in barcode field
        if (event.getCode() == KeyCode.TAB && barcode.isFocused()) {
            // Let default tab behavior happen
        }
    }

    // ===== Setup Role Based Access =====
    private void setupRoleBasedAccess() {
        if ("Cashier".equalsIgnoreCase(loggedInUserRole)) {
            registerbtn.setDisable(true);
            grnbtn.setDisable(true);
            itembtn.setDisable(true);
            creditbtn.setDisable(true);
            cashbtn.setDisable(true);
            cardbtn.setDisable(true);
            stockbtn.setDisable(true);
            reportbtn.setDisable(true);
            customerbtn.setDisable(true);
            setTooltipForDisabledButtons("Cashier role cannot access this functionality");
        } else if ("Manager".equalsIgnoreCase(loggedInUserRole) ||
                "Supervisor".equalsIgnoreCase(loggedInUserRole)) {
            registerbtn.setDisable(true);
            stockbtn.setDisable(true);
            reportbtn.setDisable(true);
            setTooltipForDisabledButtons("Manager/Supervisor role cannot access this functionality");
        } else if ("Admin".equalsIgnoreCase(loggedInUserRole) ||
                "ShopOwner".equalsIgnoreCase(loggedInUserRole)) {
            registerbtn.setDisable(false);
            grnbtn.setDisable(false);
            itembtn.setDisable(false);
            creditbtn.setDisable(false);
            cashbtn.setDisable(false);
            cardbtn.setDisable(false);
            stockbtn.setDisable(false);
            reportbtn.setDisable(false);
            customerbtn.setDisable(false);
            removeTooltipsFromButtons();
        }
        System.out.println("User role: " + loggedInUserRole + ", Access setup completed");
    }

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
            return;
        }

        for (Button button : buttonsToDisable) {
            if (button != null) {
                button.setTooltip(permissionTooltip);
            }
        }
    }

    private void removeTooltipsFromButtons() {
        Button[] allButtons = {registerbtn, grnbtn, itembtn, creditbtn, cashbtn,
                cardbtn, stockbtn, reportbtn, customerbtn};
        for (Button button : allButtons) {
            if (button != null) {
                button.setTooltip(null);
            }
        }
    }

    public void setUserData(String username, String userRole) {
        this.loggedInUsername = username;
        this.loggedInUserRole = userRole;
        if (username != null && userrole != null) {
            Platform.runLater(() -> {
                this.username.setText(username);
                this.userrole.setText(userRole);
                setupRoleBasedAccess();
            });
        }
    }

    // ===== Setup DateTime Display =====
    private void setupDateTimeDisplay() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        date.setText(LocalDate.now().format(dateFormatter));
        time.setText(LocalDateTime.now().format(timeFormatter));

        clockTimer = new Timer(true);
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    time.setText(LocalDateTime.now().format(timeFormatter));
                });
            }
        }, 1000, 1000);
    }

    @FXML
    public void shutdown() {
        if (clockTimer != null) {
            clockTimer.cancel();
        }
    }

    // ===== Load Customer Names =====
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

    // ===== Setup Payment Method =====
    private void setupPaymentMethod() {
        paymethod.getItems().addAll("CASH", "CREDIT", "CARD", "CARD AND CASH");
        paymethod.getSelectionModel().selectFirst();
        cardamount.setVisible(false);

        paymethod.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if ("CARD AND CASH".equals(newValue)) {
                cardamount.setVisible(true);
            } else if ("CARD".equals(newValue)) {
                cardamount.setVisible(false);
            } else {
                cardamount.setVisible(false);
            }
        });
    }

    // ===== Setup Bill Item Table =====
    private void setupBillItemTable() {
        nooflist.setCellValueFactory(cellData -> cellData.getValue().itemNoProperty().asObject());
        itemlist.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        quntitylist.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        unitpricelist.setCellValueFactory(cellData -> cellData.getValue().unitPriceProperty().asObject());
        discountlist.setCellValueFactory(cellData -> cellData.getValue().discountProperty().asObject());
        ourpricelist.setCellValueFactory(cellData -> cellData.getValue().ourPriceProperty().asObject());
        totalpricelist.setCellValueFactory(cellData -> cellData.getValue().totalPriceProperty().asObject());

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
                            try {
                                GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());
                                if (grnItem != null) {
                                    double priceToUse = getPriceBasedOnCheckbox(grnItem);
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

    // ===== Real Time Updates =====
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
                double discountAmount = totalPriceValue * (discountPercentage / 100);
                discountprice.setText(String.format("%.2f", discountAmount));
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

    // ===== Remove Bill Item =====
    private void removeBillItem(BillItemDTO item) {
        billItems.remove(item);
        recalculateItemNumbers();
        updateCalculations();
        itemcodedh.requestFocus();
    }

    private void recalculateItemNumbers() {
        int counter = 1;
        for (BillItemDTO item : billItems) {
            item.setItemNo(counter++);
        }
    }

    // ===== Search and Add Actions (Keep for backward compatibility) =====
    public void searchaction(ActionEvent actionEvent) {
        if (isNormalProcessMode) {
            String searchValue = itemcodedh.getText().trim();
            if (!searchValue.isEmpty()) {
                searchAndPopulateItemDetails(searchValue);
            }
        } else {
            String searchValue = itemcodedh.getText().trim();
            if (searchValue.isEmpty()) {
                showAlert("Validation Error", "Please enter an item code or barcode");
                return;
            }
            addItemByCodeOrBarcode(searchValue);
        }
    }

    public void addaction(ActionEvent actionEvent) {
        if (isNormalProcessMode) {
            addItemFromFields();
        } else {
            String searchValue = itemcodedh.getText().trim();
            if (!searchValue.isEmpty()) {
                addItemByCodeOrBarcode(searchValue);
            }
        }
    }

    // ===== Print Actions =====
    public void printbtnaction(ActionEvent actionEvent) {
        if (!checkForExpiredItems()) {
            return;
        }

        boolean paymentSuccess = processPayment();
        if (paymentSuccess) {
            boolean billSaved = saveBillToMaster();
            if (billSaved) {
                printBill();
                resetBillForm();
                itemcodedh.requestFocus();
            } else {
                showAlert("Error", "Payment processed but failed to save bill to master table");
            }
        }
    }

    public void eprintbtnaction(ActionEvent actionEvent) {
        if (!checkForExpiredItems()) {
            return;
        }

        boolean paymentSuccess = processPayment();
        if (paymentSuccess) {
            boolean billSaved = saveBillToMaster();
            if (billSaved) {
                showAlert("Success", "Bill processed successfully and saved to database (No print)");
                resetBillForm();
                itemcodedh.requestFocus();
            } else {
                showAlert("Error", "Payment processed but failed to save bill to master table");
            }
        }
    }

    // ===== Print Bill =====
    private void printBill() {
        try {
            PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();
            if (defaultPrinter == null) {
                showAlert("Print Error", "No printer found. Please connect a printer.");
                return;
            }

            ShopService shopService = new ShopService();
            shopDTO shopInfo = shopService.getShop();

            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPrintService(defaultPrinter);

            Printable printable = (graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D g2d = (Graphics2D) graphics;
                g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                Font defaultFont = new Font("Monospaced", Font.PLAIN, 9);
                g2d.setFont(defaultFont);
                FontMetrics metrics = g2d.getFontMetrics();

                int y = 20;
                int lineHeight = metrics.getHeight() + 1;

                if (shopInfo != null) {
                    String shopName = shopInfo.getShopname();
                    Font boldFont = new Font("Monospaced", Font.BOLD, 25);
                    g2d.setFont(boldFont);
                    FontMetrics boldMetrics = g2d.getFontMetrics();

                    int shopNameWidth = boldMetrics.stringWidth(shopName);
                    int centerX = (int) (pageFormat.getImageableWidth() / 2) - (shopNameWidth / 2);
                    g2d.drawString(shopName, centerX, y);
                    y += boldMetrics.getHeight();

                    g2d.setFont(defaultFont);
                    metrics = g2d.getFontMetrics();
                    lineHeight = metrics.getHeight() + 1;

                    if (shopInfo.getAddress() != null && !shopInfo.getAddress().isEmpty()) {
                        String addressLine = "ADDRESS: " + shopInfo.getAddress();
                        int addressWidth = metrics.stringWidth(addressLine);
                        centerX = (int) (pageFormat.getImageableWidth() / 2) - (addressWidth / 2);
                        g2d.drawString(addressLine, centerX, y);
                        y += lineHeight;
                    }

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

                    g2d.drawString("--------------------------------", 0, y);
                    y += lineHeight;
                } else {
                    g2d.drawString("================================", 0, y);
                    y += lineHeight;
                    g2d.drawString("        STORE RECEIPT", 0, y);
                    y += lineHeight;
                    g2d.drawString("================================", 0, y);
                    y += lineHeight;
                }

                String dateTime = "Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) +
                        "  Time: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                g2d.drawString(dateTime, 0, y);
                y += lineHeight;

                String user = "User: " + username.getText();
                g2d.drawString(user, 0, y);
                y += lineHeight;

                String customerName = customerdh.getSelectionModel().getSelectedItem();
                String customer = "Customer: " + (customerName != null ? customerName : "N/A");
                g2d.drawString(customer, 0, y);
                y += lineHeight;

                g2d.drawString("Items: " + itemquntity.getText(), 0, y);
                y += lineHeight;

                String headerRow1 = String.format("%-2s %-16s", "No", "Item");
                g2d.drawString(headerRow1, 0, y);
                y += lineHeight;

                String headerRow2 = String.format("%-4s %7s %7s %7s", "Qty", "Unit Price", "Our Price", "Total");
                g2d.drawString(headerRow2, 2, y);
                y += lineHeight;

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                int itemNumber = 1;
                for (BillItemDTO item : billItems) {
                    String itemRow1 = String.format("%-2s %-16s",
                            itemNumber++,
                            truncateString(item.getItemName(), 16));
                    g2d.drawString(itemRow1, 0, y);
                    y += lineHeight;

                    String itemRow2 = String.format("%-4d %7.2f %7.2f %7.2f",
                            item.getQuantity(),
                            item.getUnitPrice(),
                            item.getOurPrice(),
                            item.getTotalPrice());
                    g2d.drawString(itemRow2, 2, y);
                    y += lineHeight;
                }

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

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

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                Font boldLargeFont = new Font("Monospaced", Font.BOLD, 12);
                g2d.setFont(boldLargeFont);
                FontMetrics boldMetrics = g2d.getFontMetrics();

                String netTotalText = "NET TOTAL:";
                String netTotalValue = String.format("%.2f", Double.parseDouble(netprice.getText()));

                int netTotalTextWidth = boldMetrics.stringWidth(netTotalText);
                int netTotalValueWidth = boldMetrics.stringWidth(netTotalValue);
                int totalWidth = netTotalTextWidth + netTotalValueWidth + 3;

                int centerX = (int) (pageFormat.getImageableWidth() / 2) - (totalWidth / 2);

                g2d.drawString(netTotalText, centerX, y);
                g2d.drawString(netTotalValue, centerX + netTotalTextWidth + 3, y);
                y += boldMetrics.getHeight();

                g2d.setFont(defaultFont);
                metrics = g2d.getFontMetrics();
                lineHeight = metrics.getHeight() + 1;

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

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

                g2d.drawString("--------------------------------", 0, y);
                y += lineHeight;

                String thankYou = "THANK YOU FOR SHOPPING!";
                int thankYouWidth = metrics.stringWidth(thankYou);
                int centerXThankYou = (int) (pageFormat.getImageableWidth() / 2) - (thankYouWidth / 2);
                g2d.drawString(thankYou, centerXThankYou, y);
                y += lineHeight;

                g2d.drawString("--------------------------------", 0, y);

                return Printable.PAGE_EXISTS;
            };

            PageFormat pageFormat = job.defaultPage();
            Paper paper = new Paper();
            double margin = 5;
            paper.setImageableArea(margin, margin, paper.getWidth() - margin * 2, paper.getHeight() - margin * 2);
            pageFormat.setPaper(paper);
            pageFormat.setOrientation(PageFormat.PORTRAIT);

            job.setPrintable(printable, pageFormat);

            try {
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

    // ===== Payment Processing =====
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
                }
            }

            if (hasLowStock) {
                showAlert("Low Stock Warning",
                        "The following items have low stock (less than 10):\n\n" +
                                lowStockItems.toString());
            }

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

        try {
            double totalPrice = Double.parseDouble(totalprice.getText());
            double netPrice = Double.parseDouble(netprice.getText());
            double cashAmount = cashamount.getText().isEmpty() ? 0 : Double.parseDouble(cashamount.getText());
            double creditAmount = netPrice - cashAmount;

            if (creditAmount < 0) {
                showAlert("Error", "Cash amount cannot exceed net price for credit payment");
                return false;
            }

            int customerId = getCustomerIdByName(customerName);
            if (customerId == -1) {
                showAlert("Error", "Customer not found: " + customerName);
                return false;
            }

            Creditbill creditbill = new Creditbill(
                    customerName,
                    billdate.getValue(),
                    Integer.parseInt(itemquntity.getText()),
                    totalPrice,
                    netPrice,
                    "CREDIT"
            );

            CreditbillDTO creditbillDTO = new CreditbillDTO();
            creditbillDTO.setCreditcustomerName(customerName);
            creditbillDTO.setCreditbillDate(billdate.getValue());
            creditbillDTO.setCredititemQuantity(Integer.parseInt(itemquntity.getText()));
            creditbillDTO.setCredittotalPrice(totalPrice);
            creditbillDTO.setCreditnetPrice(netPrice);
            creditbillDTO.setCreditpaymentMethod("CREDIT");
            creditbillDTO.setCreditbalance(creditAmount);

            boolean billSaved = creditbillService.saveCreditBill(creditbillDTO, billItems);

            if (billSaved && cashAmount > 0) {
                CustomerCreditService creditService = new CustomerCreditService();
                creditService.processDashboardPayment(customerId, cashAmount, billid.getText());
                if (cashAmount > 0 && creditAmount > 0) {
                    creditbillService.updateCreditBalance(customerId, cashAmount);
                }
            }

            return billSaved;

        } catch (NumberFormatException e) {
            showAlert("Number Error", "Please enter valid numbers");
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            showAlert("Error", "Failed to process credit payment: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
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

            if (Math.abs((cashAmount + cardAmount) - totalNetPrice) > 0.01) {
                showAlert("Validation Error", "Cash amount + Card amount must equal the Net Price");
                return false;
            }

            CashbillDTO cashbillDTO = new CashbillDTO(
                    billdate.getValue(),
                    Integer.parseInt(itemquntity.getText()),
                    Double.parseDouble(totalprice.getText()),
                    cashAmount,
                    "CARD AND CASH"
            );

            boolean cashSaved = cashbillService.saveCashBill(cashbillDTO, billItems);

            CardDTO cardDTO = new CardDTO(
                    billdate.getValue(),
                    Integer.parseInt(itemquntity.getText()),
                    Double.parseDouble(totalprice.getText()),
                    cardAmount,
                    "CARD AND CASH"
            );

            boolean cardSaved = cardService.saveCardBill(cardDTO, billItems);

            return cashSaved && cardSaved;

        } catch (NumberFormatException e) {
            showAlert("Number Error", "Please enter valid numbers for cash and card amounts");
            return false;
        }
    }

    // ===== Update Item Quantities in GRN =====
    private void updateItemQuantitiesInGRN() {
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

        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            boolean allUpdatesSuccessful = true;
            StringBuilder errorMessages = new StringBuilder();

            for (BillItemDTO item : billItems) {
                try {
                    String itemCode = item.getItemCode();
                    GrnDTO grnItem = grnService.getGrnByItemCodeForUpdate(itemCode, connection);

                    if (grnItem != null) {
                        int originalQty = grnItem.getQuantity();
                        int newQuantity = originalQty - item.getQuantity();

                        if (newQuantity < 0) {
                            errorMessages.append("Insufficient stock for: ")
                                    .append(grnItem.getItemName())
                                    .append(" (Available: ").append(originalQty)
                                    .append(", Required: ").append(item.getQuantity())
                                    .append(")\n");
                            allUpdatesSuccessful = false;
                            continue;
                        }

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

            try {
                connection.commit();
                System.out.println("All inventory updates committed successfully");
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
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ===== Check for Expired Items =====
    private boolean checkForExpiredItems() {
        try {
            LocalDate today = LocalDate.now();
            List<String> expiredItems = new ArrayList<>();
            List<String> nearExpiryItems = new ArrayList<>();

            for (BillItemDTO item : billItems) {
                try {
                    GrnDTO grnItem = grnService.getGrnByItemCode(item.getItemCode());

                    if (grnItem != null && grnItem.getExpireDate() != null) {
                        LocalDate expireDate = grnItem.getExpireDate();

                        if (expireDate.isBefore(today)) {
                            expiredItems.add(String.format("%s (Expired on: %s)",
                                    grnItem.getItemName(),
                                    expireDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
                        } else if (expireDate.isBefore(today.plusDays(7))) {
                            long daysUntilExpiry = ChronoUnit.DAYS.between(today, expireDate);
                            nearExpiryItems.add(String.format("%s (Expires in %d days on: %s)",
                                    grnItem.getItemName(),
                                    daysUntilExpiry,
                                    expireDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (!expiredItems.isEmpty()) {
                String message = "The following items in your bill are EXPIRED:\n\n";
                for (String item : expiredItems) {
                    message += "• " + item + "\n";
                }
                message += "\nThese items cannot be sold. Please remove them from the bill.";

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Expired Items Detected");
                alert.setHeaderText("Cannot Process Bill");
                alert.setContentText(message);
                alert.showAndWait();
                return false;
            }

            if (!nearExpiryItems.isEmpty()) {
                String message = "The following items will expire soon:\n\n";
                for (String item : nearExpiryItems) {
                    message += "• " + item + "\n";
                }
                message += "\nDo you want to proceed with the sale?";

                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Near-Expiry Items Warning");
                alert.setHeaderText("Items Expiring Soon");
                alert.setContentText(message);

                ButtonType proceedButton = new ButtonType("Proceed Anyway", ButtonBar.ButtonData.OK_DONE);
                ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                alert.getButtonTypes().setAll(proceedButton, cancelButton);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == cancelButton) {
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to check item expiry dates: " + e.getMessage());
            return false;
        }
    }

    // ===== Save Bill to Master =====
    private boolean saveBillToMaster() {
        try {
            BillMasterDTO billMasterDTO = new BillMasterDTO(
                    billid.getText(),
                    billdate.getValue(),
                    LocalTime.now(),
                    customerdh.getSelectionModel().getSelectedItem() != null ?
                            customerdh.getSelectionModel().getSelectedItem() : "N/A",
                    username.getText(),
                    !itemquntity.getText().isEmpty() ? Integer.parseInt(itemquntity.getText()) : 0,
                    !totalprice.getText().isEmpty() ? Double.parseDouble(totalprice.getText()) : 0.0,
                    !discountprice.getText().isEmpty() ? Double.parseDouble(discountprice.getText()) : 0.0,
                    !exchange.getText().isEmpty() ? Double.parseDouble(exchange.getText()) : 0.0,
                    !netprice.getText().isEmpty() ? Double.parseDouble(netprice.getText()) : 0.0,
                    paymethod.getSelectionModel().getSelectedItem(),
                    !cardamount.getText().isEmpty() ? Double.parseDouble(cardamount.getText()) : 0.0,
                    !cashbalance.getText().isEmpty() ? Double.parseDouble(cashbalance.getText()) : 0.0
            );

            boolean masterSaved = billMasterService.saveBillMaster(billMasterDTO);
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

    // ===== Reset Bill Form =====
    private void resetBillForm() {
        billdate.setValue(LocalDate.now());
        itemquntity.clear();
        totalprice.clear();
        netprice.clear();
        discountprice.clear();
        discountpricepr.clear();
        exchange.clear();
        cashamount.clear();
        cardamount.clear();
        cashbalance.clear();
        paymethod.getSelectionModel().selectFirst();
        customerdh.getSelectionModel().clearSelection();
        billItems.clear();
        itemCounter = 1;
        enterPressCount = 0;

        generateAndDisplayBillId();
        cardamount.setVisible(false);

        // Focus back to item code field
        itemcodedh.requestFocus();
    }

    // ===== Clear Action =====
    public void clearaction(ActionEvent actionEvent) {
        customerdh.getSelectionModel().clearSelection();
        barcode.clear();
        itemcodedh.clear();
        quantitydh.clear();
        itemnamedh.clear();
        buycostdh.clear();
        labelpricedh.clear();
        wholepricedh.clear();
        discountdh.clear();
        netpricedh.clear();
        itemcodedh.requestFocus();
    }

    // ===== Cancel Action =====
    public void cancelbtnaction(ActionEvent actionEvent) {
        resetBillForm();
        itemcodedh.requestFocus();
    }

    // ===== Navigation Methods =====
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
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Item List");
        stage.show();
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
        loadNewWindow("/view/IncomeOutcome.fxml", "Income Outcome Report");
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

    public void supplier(ActionEvent actionEvent) throws IOException {
        if (supplierbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/SupplierList.fxml", "Supplier List");
    }

    public void reprint(ActionEvent actionEvent) {
        if (retunbtn.isDisabled()) {
            showPermissionAlert();
            return;
        }
        loadNewWindow("/view/BillReprint.fxml", "Bill Reprint and Return Process");
    }

    private void loadNewWindow(String fxmlPath, String title) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Loading Window");
            alert.setHeaderText("Failed to open " + title);
            alert.setContentText("File not found: " + fxmlPath + "\n\nError: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void showPermissionAlert() {
        showAlert("Permission Denied",
                "Your role (" + loggedInUserRole + ") does not have permission to access this functionality.");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}