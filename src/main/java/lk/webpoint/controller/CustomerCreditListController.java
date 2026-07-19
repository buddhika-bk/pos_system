package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import lk.webpoint.dto.CustomerCreditDTO;
import lk.webpoint.service.CustomerCreditService;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

public class CustomerCreditListController implements Initializable {

    // Table and Columns
    @FXML public TableView<CustomerCreditDTO> customerTable;
    @FXML public TableColumn<CustomerCreditDTO, Integer> cusid;
    @FXML public TableColumn<CustomerCreditDTO, String> cusname;
    @FXML public TableColumn<CustomerCreditDTO, String> cusnic;
    @FXML public TableColumn<CustomerCreditDTO, String> cuscontact;
    @FXML public TableColumn<CustomerCreditDTO, LocalDate> lastbilldate;
    @FXML public TableColumn<CustomerCreditDTO, Double> creditvalue;
    @FXML public TableColumn<CustomerCreditDTO, Double> paybillamount;
    @FXML public TableColumn<CustomerCreditDTO, Double> creditbalance;
    @FXML public TableColumn<CustomerCreditDTO, String> status;

    // Search Fields and Buttons
    @FXML public TextField searchtext;
    @FXML public Button searchbtn;
    @FXML public TextField cusnic1;
    @FXML public Button checknicbutton;

    // Payment Fields and Buttons
    @FXML public TextField payamount;
    @FXML public Label totalbalance;
    @FXML public Label balanceamount;
    @FXML public Button paybtn;

    // Service
    private final CustomerCreditService customerCreditService = new CustomerCreditService();

    // Currently selected customer
    private CustomerCreditDTO selectedCustomer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadCustomerCredits();
        setupStatusColumn();
        setupCurrencyFormatting();
        setupRowSelection();

        // Set up payment amount validation
        setupPaymentAmountValidation();
    }

    private void setupTableColumns() {
        // Bind columns to CustomerCreditDTO properties
        cusid.setCellValueFactory(new PropertyValueFactory<>("cusid"));
        cusname.setCellValueFactory(new PropertyValueFactory<>("cusname"));
        cusnic.setCellValueFactory(new PropertyValueFactory<>("cusnic"));
        cuscontact.setCellValueFactory(new PropertyValueFactory<>("cuscontact"));
        lastbilldate.setCellValueFactory(new PropertyValueFactory<>("lastbilldate"));
        creditvalue.setCellValueFactory(new PropertyValueFactory<>("creditvalue"));
        paybillamount.setCellValueFactory(new PropertyValueFactory<>("paybillamount"));
        creditbalance.setCellValueFactory(new PropertyValueFactory<>("creditbalance"));
        status.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void setupCurrencyFormatting() {
        // Format date column with proper date format
        lastbilldate.setCellFactory(column -> new TableCell<>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatter.format(item));
                }
            }
        });

        // Format credit value column (Rs. 1,234.56)
        creditvalue.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(item));
                }
            }
        });

        // Format paybillamount column
        paybillamount.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(item));
                }
            }
        });

        // Format credit balance column
        creditbalance.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(item));
                }
            }
        });
    }

    private void setupStatusColumn() {
        status.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    setTextFill(Color.BLACK);
                } else {
                    setText(item);
                    if ("Completed".equals(item)) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");
                    } else if ("Pending".equals(item)) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");
                    } else {
                        setTextFill(Color.BLACK);
                        setStyle("-fx-alignment: CENTER;");
                    }
                }
            }
        });
    }

    private void setupRowSelection() {
        // Add selection listener to update payment fields
        customerTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    selectedCustomer = newValue;
                    if (selectedCustomer != null) {
                        updatePaymentFields();
                    } else {
                        clearPaymentFields();
                    }
                }
        );

        // Select first row if available
        if (customerTable.getItems() != null && !customerTable.getItems().isEmpty()) {
            customerTable.getSelectionModel().selectFirst();
        }
    }

    private void setupPaymentAmountValidation() {
        // Only allow numbers and decimal point
        payamount.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                payamount.setText(oldValue);
            }
        });
    }

    private void updatePaymentFields() {
        if (selectedCustomer != null) {
            cusnic1.setText(selectedCustomer.getCusnic());
            totalbalance.setText(formatCurrency(selectedCustomer.getCreditbalance()));
            balanceamount.setText(formatCurrency(selectedCustomer.getCreditbalance()));

            // Clear pay amount field
            payamount.clear();

            // Focus on pay amount field for convenience
            payamount.requestFocus();
        }
    }

    private void clearPaymentFields() {
        cusnic1.clear();
        totalbalance.setText("Rs. 0.00");
        balanceamount.setText("Rs. 0.00");
        payamount.clear();
    }

    private void loadCustomerCredits() {
        try {
            ObservableList<CustomerCreditDTO> credits = FXCollections.observableArrayList(
                    customerCreditService.getAllCustomerCredits()
            );
            customerTable.setItems(credits);

            // Refresh table to ensure proper rendering
            customerTable.refresh();

            // Select first row if available
            if (!credits.isEmpty()) {
                customerTable.getSelectionModel().selectFirst();
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to load customer credits: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void searchaction(ActionEvent actionEvent) {
        String searchTerm = searchtext.getText().trim();

        if (searchTerm.isEmpty()) {
            loadCustomerCredits();
            return;
        }

        try {
            ObservableList<CustomerCreditDTO> filteredCredits = FXCollections.observableArrayList(
                    customerCreditService.searchCustomerCreditsByNic(searchTerm)
            );

            if (filteredCredits.isEmpty()) {
                showAlert("No Results", "No customers found with NIC containing: " + searchTerm);
                loadCustomerCredits();
            } else {
                customerTable.setItems(filteredCredits);

                // Select first row if available
                if (!filteredCredits.isEmpty()) {
                    customerTable.getSelectionModel().selectFirst();
                }
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to search customers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void checkaction(ActionEvent actionEvent) {
        String nic = cusnic1.getText().trim();

        if (nic.isEmpty()) {
            showAlert("Error", "Please enter Customer NIC to check");
            cusnic1.requestFocus();
            return;
        }

        try {
            ObservableList<CustomerCreditDTO> credits = FXCollections.observableArrayList(
                    customerCreditService.searchCustomerCreditsByNic(nic)
            );

            if (!credits.isEmpty()) {
                customerTable.setItems(credits);

                // Select the first matching customer
                customerTable.getSelectionModel().selectFirst();
                selectedCustomer = credits.get(0);

                updatePaymentFields();

                // Show info about found customers
                if (credits.size() > 1) {
                    showAlert("Multiple Matches",
                            "Found " + credits.size() + " customers with NIC containing: " + nic);
                }
            } else {
                showAlert("Not Found", "No customer found with NIC: " + nic);
                loadCustomerCredits();
            }

        } catch (Exception e) {
            showAlert("Error", "Failed to check customer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void payaction(ActionEvent actionEvent) {
        // Validate selection
        if (selectedCustomer == null) {
            showAlert("Error", "Please select a customer first");
            return;
        }

        // Validate payment amount
        String paymentText = payamount.getText().trim();
        if (paymentText.isEmpty()) {
            showAlert("Error", "Please enter payment amount");
            payamount.requestFocus();
            return;
        }

        try {
            double paymentAmount = Double.parseDouble(paymentText);

            // Validate payment amount
            if (paymentAmount <= 0) {
                showAlert("Error", "Payment amount must be greater than 0");
                payamount.requestFocus();
                payamount.selectAll();
                return;
            }

            double currentBalance = selectedCustomer.getCreditbalance();

            if (paymentAmount > currentBalance) {
                showAlert("Error",
                        String.format("Payment amount (Rs. %.2f) cannot exceed credit balance (Rs. %.2f)",
                                paymentAmount, currentBalance));
                payamount.requestFocus();
                payamount.selectAll();
                return;
            }

            // Ask for confirmation
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Payment");
            confirmAlert.setHeaderText("Process Payment");
            confirmAlert.setContentText(String.format(
                    "Are you sure you want to process payment of %s for customer:\n\n" +
                            "Name: %s\n" +
                            "NIC: %s\n" +
                            "Current Balance: %s\n\n" +
                            "This action cannot be undone.",
                    formatCurrency(paymentAmount),
                    selectedCustomer.getCusname(),
                    selectedCustomer.getCusnic(),
                    formatCurrency(currentBalance)
            ));

            // Add custom buttons
            ButtonType confirmButton = new ButtonType("Confirm", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            confirmAlert.getButtonTypes().setAll(confirmButton, cancelButton);

            // Set focus on cancel button by default
            confirmAlert.getDialogPane().lookupButton(cancelButton).requestFocus();

            Optional<ButtonType> result = confirmAlert.showAndWait();

            if (result.isPresent() && result.get() == confirmButton) {
                // Process payment
                boolean success = processCustomerPayment(selectedCustomer.getCusid(), paymentAmount);

                if (success) {
                    // Update UI after successful payment
                    updateAfterPayment(paymentAmount);
                } else {
                    showAlert("Error", "Failed to process payment. Please try again.");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid payment amount (e.g., 1000 or 1000.50)");
            payamount.requestFocus();
            payamount.selectAll();
        } catch (Exception e) {
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean processCustomerPayment(int customerId, double paymentAmount) {
        try {
            // Process payment through service
            return customerCreditService.processPayment(customerId, paymentAmount);
        } catch (Exception e) {
            showAlert("Database Error", "Failed to save payment: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void updateAfterPayment(double paymentAmount) {
        if (selectedCustomer == null) return;

        // Calculate new balance
        double currentBalance = selectedCustomer.getCreditbalance();
        double newBalance = currentBalance - paymentAmount;

        // Update selected customer object
        selectedCustomer.setCreditbalance(newBalance);

        // Update paybillamount (sum of dashboard and credit page payments)
        double dashboardPayments = customerCreditService.getTotalPaidFromDashboard(selectedCustomer.getCusid());
        double creditPagePayments = customerCreditService.getTotalPaidFromCreditPage(selectedCustomer.getCusid());
        selectedCustomer.setPaybillamount(dashboardPayments + creditPagePayments);

        // Update status
        if (newBalance == 0) {
            selectedCustomer.setStatus("Completed");
        } else {
            selectedCustomer.setStatus("Pending");
        }

        // Update table display
        customerTable.refresh();

        // Update labels
        totalbalance.setText(formatCurrency(newBalance));
        balanceamount.setText(formatCurrency(newBalance));

        // Clear payment amount field
        payamount.clear();

        // Show success message
        showSuccessAlert(paymentAmount, newBalance);

        // Request focus back to search field for next operation
        searchtext.requestFocus();
    }

    private void showSuccessAlert(double paymentAmount, double newBalance) {
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Payment Successful");
        successAlert.setHeaderText("Payment Processed Successfully");
        successAlert.setContentText(String.format(
                "Payment Details:\n\n" +
                        "Customer: %s\n" +
                        "Payment Amount: %s\n" +
                        "Remaining Balance: %s\n" +
                        "Status: %s\n\n" +
                        "Payment has been recorded in the system.",
                selectedCustomer.getCusname(),
                formatCurrency(paymentAmount),
                formatCurrency(newBalance),
                selectedCustomer.getStatus()
        ));

        successAlert.showAndWait();
    }

    // Helper method to format currency
    private String formatCurrency(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    // Helper method to show alerts
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Helper method to show error alerts
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Additional helper methods
    @FXML
    private void handleRefresh(ActionEvent event) {
        loadCustomerCredits();
        clearPaymentFields();
        showAlert("Refreshed", "Customer credit list has been refreshed.");
    }

    @FXML
    private void handleClearSearch(ActionEvent event) {
        searchtext.clear();
        loadCustomerCredits();
    }

    @FXML
    private void handleViewPaymentHistory(ActionEvent event) {
        if (selectedCustomer == null) {
            showAlert("Error", "Please select a customer to view payment history");
            return;
        }

        try {
            double dashboardPayments = customerCreditService.getTotalPaidFromDashboard(selectedCustomer.getCusid());
            double creditPagePayments = customerCreditService.getTotalPaidFromCreditPage(selectedCustomer.getCusid());
            double totalPayments = dashboardPayments + creditPagePayments;

            Alert historyAlert = new Alert(Alert.AlertType.INFORMATION);
            historyAlert.setTitle("Payment History");
            historyAlert.setHeaderText("Payment History for: " + selectedCustomer.getCusname());
            historyAlert.setContentText(String.format(
                    "Payment Summary:\n\n" +
                            "Total Credit: %s\n" +
                            "Current Balance: %s\n" +
                            "Total Paid: %s\n\n" +
                            "Payment Breakdown:\n" +
                            "- From Dashboard: %s\n" +
                            "- From Credit Page: %s\n\n" +
                            "Status: %s",
                    formatCurrency(selectedCustomer.getCreditvalue()),
                    formatCurrency(selectedCustomer.getCreditbalance()),
                    formatCurrency(totalPayments),
                    formatCurrency(dashboardPayments),
                    formatCurrency(creditPagePayments),
                    selectedCustomer.getStatus()
            ));

            historyAlert.showAndWait();

        } catch (Exception e) {
            showErrorAlert("Error", "Failed to load payment history: " + e.getMessage());
            e.printStackTrace();
        }
    }
}