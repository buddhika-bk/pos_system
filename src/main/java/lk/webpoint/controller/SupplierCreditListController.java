package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.dto.SupplierCreditDTO;
import lk.webpoint.service.SupplierCreditService;

import java.net.URL;
import java.text.DecimalFormat;
import java.util.ResourceBundle;

public class SupplierCreditListController implements Initializable {
    public TableView<SupplierCreditDTO> suppliertable;
    public TableColumn<SupplierCreditDTO, Integer> supid;
    public TableColumn<SupplierCreditDTO, String> comname;
    public TableColumn<SupplierCreditDTO, String> contact;
    public TableColumn<SupplierCreditDTO, String> billdate;
    public TableColumn<SupplierCreditDTO, Double> amount;
    public TableColumn<SupplierCreditDTO, Double> payamountv;
    public TableColumn<SupplierCreditDTO, Double> credit;
    public TableColumn<SupplierCreditDTO, String> status;
    public TableColumn<SupplierCreditDTO, String> paymethod;
    public TextField searchtext;
    public Button searchbtn;
    public TextField comnameser;
    public Button checknicbutton;
    public TextField payamount;
    public Label totalbalance;
    public Label balanceamount;
    public Button paybtn;

    private final SupplierCreditService supplierCreditService = new SupplierCreditService();
    private final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
    private SupplierCreditDTO selectedSupplierCredit;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTableColumns();
        loadSupplierCredits();
        updateTotalBalance();
    }

    private void initializeTableColumns() {
        // Initialize table columns
        supid.setCellValueFactory(new PropertyValueFactory<>("supplierId"));
        comname.setCellValueFactory(new PropertyValueFactory<>("companyName"));
        contact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("lastBillDate"));

        amount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amount.setCellFactory(column -> new TableCell<SupplierCreditDTO, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Rs. " + decimalFormat.format(item));
                }
            }
        });

        payamountv.setCellValueFactory(new PropertyValueFactory<>("payAmount"));
        payamountv.setCellFactory(column -> new TableCell<SupplierCreditDTO, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Rs. " + decimalFormat.format(item));
                }
            }
        });

        credit.setCellValueFactory(new PropertyValueFactory<>("creditBalance"));
        credit.setCellFactory(column -> new TableCell<SupplierCreditDTO, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Rs. " + decimalFormat.format(item));
                    if (item > 0) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    }
                }
            }
        });

        status.setCellValueFactory(new PropertyValueFactory<>("status"));
        status.setCellFactory(column -> new TableCell<SupplierCreditDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Pending".equals(item)) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if ("Complete".equals(item)) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    }
                }
            }
        });

        paymethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        // Add selection listener to table
        suppliertable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedSupplierCredit = newSelection;
                comnameser.setText(newSelection.getCompanyName());
                updateBalanceLabels(newSelection);
            }
        });
    }

    private void loadSupplierCredits() {
        ObservableList<SupplierCreditDTO> list = FXCollections.observableArrayList(
                supplierCreditService.getAllSupplierCredits()
        );
        suppliertable.setItems(list);
    }

    public void searchaction(ActionEvent actionEvent) {
        String keyword = searchtext.getText().trim();

        if (keyword.isEmpty()) {
            loadSupplierCredits();
            return;
        }

        ObservableList<SupplierCreditDTO> filteredList = FXCollections.observableArrayList(
                supplierCreditService.searchSuppliersByName(keyword)
        );
        suppliertable.setItems(filteredList);
    }

    public void checkaction(ActionEvent actionEvent) {
        String companyName = comnameser.getText().trim();

        if (companyName.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a company name").show();
            return;
        }

        selectedSupplierCredit = supplierCreditService.getSupplierCreditByCompanyName(companyName);

        if (selectedSupplierCredit != null) {
            // Select the row in table
            suppliertable.getSelectionModel().select(selectedSupplierCredit);
            suppliertable.scrollTo(selectedSupplierCredit);

            // Update balance labels
            updateBalanceLabels(selectedSupplierCredit);

            // Enable pay button and amount field
            payamount.setDisable(false);
            paybtn.setDisable(false);
        } else {
            new Alert(Alert.AlertType.INFORMATION, "No credit records found for: " + companyName).show();
            clearPaymentFields();
        }
    }

    public void payaction(ActionEvent actionEvent) {
        if (selectedSupplierCredit == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a supplier first").show();
            return;
        }

        String paymentAmountText = payamount.getText().trim();

        if (paymentAmountText.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter payment amount").show();
            return;
        }

        try {
            double paymentAmount = Double.parseDouble(paymentAmountText);

            if (paymentAmount <= 0) {
                new Alert(Alert.AlertType.WARNING, "Payment amount must be greater than 0").show();
                return;
            }

            if (paymentAmount > selectedSupplierCredit.getCreditBalance()) {
                new Alert(Alert.AlertType.WARNING,
                        "Payment amount cannot exceed credit balance: Rs. " +
                                decimalFormat.format(selectedSupplierCredit.getCreditBalance())).show();
                return;
            }

            // Confirm payment
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirm Payment");
            confirmation.setHeaderText("Supplier Payment");
            confirmation.setContentText("Are you sure you want to make payment of Rs. " +
                    decimalFormat.format(paymentAmount) + " to " + selectedSupplierCredit.getCompanyName() + "?");

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    boolean paymentSuccess = supplierCreditService.updateSupplierPayment(
                            selectedSupplierCredit.getCompanyName(),
                            paymentAmount,
                            selectedSupplierCredit.getPaymentMethod()
                    );

                    if (paymentSuccess) {
                        // Update the DTO
                        selectedSupplierCredit.setPayAmount(selectedSupplierCredit.getPayAmount() + paymentAmount);
                        selectedSupplierCredit.setCreditBalance(selectedSupplierCredit.getCreditBalance() - paymentAmount);

                        // Update status if credit balance becomes 0
                        if (selectedSupplierCredit.getCreditBalance() == 0) {
                            selectedSupplierCredit.setStatus("Complete");
                        } else {
                            selectedSupplierCredit.setStatus("Pending");
                        }

                        // Refresh table
                        suppliertable.refresh();

                        // Update labels
                        updateBalanceLabels(selectedSupplierCredit);
                        updateTotalBalance();

                        // Clear payment field
                        payamount.clear();

                        new Alert(Alert.AlertType.INFORMATION,
                                "Payment of Rs. " + decimalFormat.format(paymentAmount) +
                                        " successfully processed for " + selectedSupplierCredit.getCompanyName()).show();
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Payment failed. Please try again.").show();
                    }
                }
            });

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Please enter a valid payment amount").show();
        }
    }

    private void updateBalanceLabels(SupplierCreditDTO credit) {
        if (credit != null) {
            totalbalance.setText("Total Balance: Rs. " + decimalFormat.format(credit.getAmount()));
            balanceamount.setText("Balance Amount: Rs. " + decimalFormat.format(credit.getCreditBalance()));

            // Update pay amount column in table
            credit.setPayAmount(credit.getPayAmount());
            suppliertable.refresh();
        }
    }

    private void updateTotalBalance() {
        double totalCredit = supplierCreditService.getTotalCreditBalance();
        // You can display this in a label or use it for reporting
    }

    private void clearPaymentFields() {
        payamount.clear();
        payamount.setDisable(true);
        paybtn.setDisable(true);
        totalbalance.setText("TOTAL BALANCE");
        balanceamount.setText("BALANCE AMOUNT");
    }
}