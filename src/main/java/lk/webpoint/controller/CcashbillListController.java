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

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CcashbillListController implements Initializable {
    @FXML public TableView<Cashbill> cashbilllist;
    @FXML public TableColumn<Cashbill, Integer> billid;
    @FXML public TableColumn<Cashbill, LocalDate> billdate;
    @FXML public TableColumn<Cashbill, Integer> itemquantity;
    @FXML public TableColumn<Cashbill, Double> totalprice;
    @FXML public TableColumn<Cashbill, Double> netprice;
    @FXML public TableColumn<Cashbill, Void> viewitem;
    @FXML public DatePicker chckdate;
    @FXML public Button chckbtn;
    @FXML public Label totalamount;

    private final CashbillService cashbillService = new CashbillService(
            new CashbillRepoImpl(),
            new CashBillItemRepoImpl()
    );

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadCashBills();
        setupKeyboardNavigation();
    }

    private void setupTableColumns() {
        billid.setCellValueFactory(new PropertyValueFactory<>("billId"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("billDate"));
        itemquantity.setCellValueFactory(new PropertyValueFactory<>("itemQuantity"));
        totalprice.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        netprice.setCellValueFactory(new PropertyValueFactory<>("netPrice"));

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

        // Add keyboard event handler to the scene for global shortcuts
        Platform.runLater(() -> {
            Scene scene = cashbilllist.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleGlobalKeyPress);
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

    private void handleGlobalKeyPress(KeyEvent event) {
        // Add global shortcuts if needed
        // For example, F5 to refresh the list
        if (event.getCode() == KeyCode.F5) {
            loadCashBills();
            event.consume();
        }
    }

    private void openCashBillItems(Cashbill cashbill) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CashListView.fxml"));
            Parent root = loader.load();

            CashListViewController controller = loader.getController();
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

    private void loadCashBills() {
        try {
            List<Cashbill> cashBills = cashbillService.getAllCashBills();
            ObservableList<Cashbill> bills = FXCollections.observableArrayList(cashBills);
            cashbilllist.setItems(bills);

            // Select the first item if available
            if (!bills.isEmpty()) {
                cashbilllist.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            showErrorAlert("Failed to load cash bills", e.getMessage());
        }
    }

    public void checkaction(ActionEvent actionEvent) {
        LocalDate selectedDate = chckdate.getValue();

        if (selectedDate == null) {
            showAlert("Validation Error", "Please select a date first");
            return;
        }

        try {
            double dailyTotal = calculateDailyTotalNetPrice(selectedDate);
            totalamount.setText(String.format("Rs. %.2f", dailyTotal));
            filterBillsByDate(selectedDate);
        } catch (Exception e) {
            showErrorAlert("Failed to calculate daily total", e.getMessage());
        }
    }

    private double calculateDailyTotalNetPrice(LocalDate date) {
        List<Cashbill> allBills = cashbillService.getAllCashBills();

        return allBills.stream()
                .filter(bill -> bill.getBillDate().equals(date))
                .mapToDouble(Cashbill::getNetPrice)
                .sum();
    }

    private void filterBillsByDate(LocalDate date) {
        List<Cashbill> allBills = cashbillService.getAllCashBills();

        ObservableList<Cashbill> filteredBills = FXCollections.observableArrayList(
                allBills.stream()
                        .filter(bill -> bill.getBillDate().equals(date))
                        .collect(Collectors.toList())
        );

        cashbilllist.setItems(filteredBills);

        // Select the first item if available after filtering
        if (!filteredBills.isEmpty()) {
            cashbilllist.getSelectionModel().selectFirst();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}