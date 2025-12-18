package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import lk.webpoint.entity.Cashbill;
import lk.webpoint.repo.CashBillItemRepoImpl;
import lk.webpoint.repo.CashbillRepoImpl;
import lk.webpoint.service.CashbillService;
import lk.webpoint.util.ExcelExporter;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CashReportController implements Initializable {
    @FXML public TableView<Cashbill> cashbilllist;
    @FXML public TableColumn<Cashbill, Integer> billid;
    @FXML public TableColumn<Cashbill, LocalDate> billdate;
    @FXML public TableColumn<Cashbill, Integer> itemquantity;
    @FXML public TableColumn<Cashbill, Double> totalprice;
    @FXML public TableColumn<Cashbill, Double> netprice;
    @FXML public TableColumn<Cashbill, String> paymethod;
    @FXML public TableColumn<Cashbill, Void> viewitem;
    public Button viewexcelbtn;

    private LocalDate fromDate;
    private LocalDate toDate;

    private final CashbillService cashbillService = new CashbillService(
            new CashbillRepoImpl(),
            new CashBillItemRepoImpl()
    );

    public void setDateRange(LocalDate fromDate, LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        loadCashBillsByDateRange();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupKeyboardNavigation();
    }

    private void setupTableColumns() {
        billid.setCellValueFactory(new PropertyValueFactory<>("billId"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("billDate"));
        itemquantity.setCellValueFactory(new PropertyValueFactory<>("itemQuantity"));
        totalprice.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        netprice.setCellValueFactory(new PropertyValueFactory<>("netPrice"));
        paymethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        viewitem.setCellFactory(param -> new TableCell<>() {
            private final Button viewBtn = new Button("VIEW");

            {
                // Set green color for the view button
                viewBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                viewBtn.setOnAction(event -> {
                    Cashbill cashbill = getTableView().getItems().get(getIndex());
                    openCashBillItems(cashbill);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(viewBtn);
                }
            }
        });
    }

    private void setupKeyboardNavigation() {
        // Add keyboard event handler to the table
        cashbilllist.setOnKeyPressed(this::handleTableKeyPress);

        // Ensure the table is focusable and request focus
        cashbilllist.setFocusTraversable(true);

        // Select the first item when table is loaded
        Platform.runLater(() -> {
            cashbilllist.requestFocus();
            if (!cashbilllist.getItems().isEmpty()) {
                cashbilllist.getSelectionModel().selectFirst();
            }
        });
    }

    private void handleTableKeyPress(KeyEvent event) {
        if (cashbilllist.getItems().isEmpty()) {
            return; // No items to navigate
        }

        KeyCode code = event.getCode();
        int selectedIndex = cashbilllist.getSelectionModel().getSelectedIndex();
        int itemCount = cashbilllist.getItems().size();

        switch (code) {
            case UP:
                if (selectedIndex > 0) {
                    cashbilllist.getSelectionModel().select(selectedIndex - 1);
                    cashbilllist.scrollTo(selectedIndex - 1);
                }
                event.consume();
                break;

            case DOWN:
                if (selectedIndex < itemCount - 1) {
                    cashbilllist.getSelectionModel().select(selectedIndex + 1);
                    cashbilllist.scrollTo(selectedIndex + 1);
                }
                event.consume();
                break;

            case ENTER:
                if (selectedIndex >= 0) {
                    Cashbill selectedBill = cashbilllist.getSelectionModel().getSelectedItem();
                    openCashBillItems(selectedBill);
                }
                event.consume();
                break;

            case HOME:
                if (itemCount > 0) {
                    cashbilllist.getSelectionModel().selectFirst();
                    cashbilllist.scrollTo(0);
                }
                event.consume();
                break;

            case END:
                if (itemCount > 0) {
                    cashbilllist.getSelectionModel().selectLast();
                    cashbilllist.scrollTo(itemCount - 1);
                }
                event.consume();
                break;

            case PAGE_UP:
                if (itemCount > 0) {
                    int newIndex = Math.max(0, selectedIndex - 10);
                    cashbilllist.getSelectionModel().select(newIndex);
                    cashbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;

            case PAGE_DOWN:
                if (itemCount > 0) {
                    int newIndex = Math.min(itemCount - 1, selectedIndex + 10);
                    cashbilllist.getSelectionModel().select(newIndex);
                    cashbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;
        }
    }

    private void openCashBillItems(Cashbill cashbill) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CashReportListView.fxml"));
            Parent root = loader.load();

            CashReportlistViewController controller = loader.getController();
            controller.setCashBillId(cashbill.getBillId());

            Stage stage = new Stage();
            stage.setTitle("Cash Bill Items - Bill ID: " + cashbill.getBillId());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Failed to open bill items", e.getMessage());
        }
    }

    private void loadCashBillsByDateRange() {
        try {
            List<Cashbill> allBills = cashbillService.getAllCashBills();
            ObservableList<Cashbill> filteredBills = FXCollections.observableArrayList(
                    allBills.stream()
                            .filter(bill -> !bill.getBillDate().isBefore(fromDate) && !bill.getBillDate().isAfter(toDate))
                            .collect(Collectors.toList())
            );

            cashbilllist.setItems(filteredBills);

            // Select the first item if available after filtering
            if (!filteredBills.isEmpty()) {
                cashbilllist.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            showErrorAlert("Failed to load cash bills", e.getMessage());
        }
    }

    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void excelaction(ActionEvent actionEvent) {
        try {
            // Get the stage from any component in the scene
            Stage stage = (Stage) viewexcelbtn.getScene().getWindow();
            ExcelExporter.exportCashBillsToExcel(cashbilllist, stage);
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Excel Export Failed", e.getMessage());
        }
    }
}