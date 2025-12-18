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
import lk.webpoint.entity.Cardbill;
import lk.webpoint.repo.CardBillItemRepoImpl;
import lk.webpoint.repo.CardRepoImpl;
import lk.webpoint.service.CardBillService;
import lk.webpoint.util.ExcelExporter;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CardReportController implements Initializable {
    @FXML public TableView<Cardbill> cardbilllist;
    @FXML public TableColumn<Cardbill, Integer> billid;
    @FXML public TableColumn<Cardbill, LocalDate> billdate;
    @FXML public TableColumn<Cardbill, Integer> itemquantity;
    @FXML public TableColumn<Cardbill, Double> totalprice;
    @FXML public TableColumn<Cardbill, Double> netprice;
    @FXML public TableColumn<Cardbill, String> paymethod;
    @FXML public TableColumn<Cardbill, Void> viewitem;
    public Button viewexcelbtn;

    private LocalDate fromDate;
    private LocalDate toDate;

    private final CardBillService cardBillService = new CardBillService(
            new CardRepoImpl(),
            new CardBillItemRepoImpl()
    );

    public void setDateRange(LocalDate fromDate, LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        loadCardBillsByDateRange();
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
                    Cardbill cardbill = getTableView().getItems().get(getIndex());
                    openCardBillItems(cardbill);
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
        cardbilllist.setOnKeyPressed(this::handleTableKeyPress);

        // Ensure the table is focusable and request focus
        cardbilllist.setFocusTraversable(true);

        // Select the first item when table is loaded
        Platform.runLater(() -> {
            cardbilllist.requestFocus();
            if (!cardbilllist.getItems().isEmpty()) {
                cardbilllist.getSelectionModel().selectFirst();
            }
        });
    }

    private void handleTableKeyPress(KeyEvent event) {
        if (cardbilllist.getItems().isEmpty()) {
            return; // No items to navigate
        }

        KeyCode code = event.getCode();
        int selectedIndex = cardbilllist.getSelectionModel().getSelectedIndex();
        int itemCount = cardbilllist.getItems().size();

        switch (code) {
            case UP:
                if (selectedIndex > 0) {
                    cardbilllist.getSelectionModel().select(selectedIndex - 1);
                    cardbilllist.scrollTo(selectedIndex - 1);
                }
                event.consume();
                break;

            case DOWN:
                if (selectedIndex < itemCount - 1) {
                    cardbilllist.getSelectionModel().select(selectedIndex + 1);
                    cardbilllist.scrollTo(selectedIndex + 1);
                }
                event.consume();
                break;

            case ENTER:
                if (selectedIndex >= 0) {
                    Cardbill selectedBill = cardbilllist.getSelectionModel().getSelectedItem();
                    openCardBillItems(selectedBill);
                }
                event.consume();
                break;

            case HOME:
                if (itemCount > 0) {
                    cardbilllist.getSelectionModel().selectFirst();
                    cardbilllist.scrollTo(0);
                }
                event.consume();
                break;

            case END:
                if (itemCount > 0) {
                    cardbilllist.getSelectionModel().selectLast();
                    cardbilllist.scrollTo(itemCount - 1);
                }
                event.consume();
                break;

            case PAGE_UP:
                if (itemCount > 0) {
                    int newIndex = Math.max(0, selectedIndex - 10);
                    cardbilllist.getSelectionModel().select(newIndex);
                    cardbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;

            case PAGE_DOWN:
                if (itemCount > 0) {
                    int newIndex = Math.min(itemCount - 1, selectedIndex + 10);
                    cardbilllist.getSelectionModel().select(newIndex);
                    cardbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;
        }
    }

    private void openCardBillItems(Cardbill cardbill) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CardReportListView.fxml"));
            Parent root = loader.load();

            CardReportlistViewController controller = loader.getController();
            controller.setCardBillId(cardbill.getBillId());

            Stage stage = new Stage();
            stage.setTitle("Card Bill Items - Bill ID: " + cardbill.getBillId());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Failed to open bill items", e.getMessage());
        }
    }

    private void loadCardBillsByDateRange() {
        try {
            List<Cardbill> allBills = cardBillService.getAllCardBills();
            ObservableList<Cardbill> filteredBills = FXCollections.observableArrayList(
                    allBills.stream()
                            .filter(bill -> !bill.getBillDate().isBefore(fromDate) && !bill.getBillDate().isAfter(toDate))
                            .collect(Collectors.toList())
            );

            cardbilllist.setItems(filteredBills);

            // Select the first item if available after filtering
            if (!filteredBills.isEmpty()) {
                cardbilllist.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            showErrorAlert("Failed to load card bills", e.getMessage());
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
            ExcelExporter.exportCardBillsToExcel(cardbilllist, stage);
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Excel Export Failed", e.getMessage());
        }
    }
}