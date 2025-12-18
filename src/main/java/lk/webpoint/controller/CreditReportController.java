package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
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
import lk.webpoint.dto.CreditbillDTO;
import lk.webpoint.service.CreditbillService;
import lk.webpoint.repo.CreditbillRepoImpl;
import lk.webpoint.repo.CreditBillItemRepoImpl;
import lk.webpoint.util.ExcelExporter;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class CreditReportController implements Initializable {
    public Button viewexcelbtn;
    @FXML
    private TableView<CreditbillDTO> creditbilllist;
    @FXML
    private TableColumn<CreditbillDTO, Integer> billid;
    @FXML
    private TableColumn<CreditbillDTO, String> cusname;
    @FXML
    private TableColumn<CreditbillDTO, LocalDate> billdate;
    @FXML
    private TableColumn<CreditbillDTO, Integer> itemquantity;
    @FXML
    private TableColumn<CreditbillDTO, Double> totalprice;
    @FXML
    private TableColumn<CreditbillDTO, Double> netprice;
    @FXML
    private TableColumn<CreditbillDTO, Double> creditbalance;
    @FXML
    private TableColumn<CreditbillDTO, Void> creditstatus;
    @FXML
    private TableColumn<CreditbillDTO, Void> viewitem;

    private final CreditbillService creditbillService = new CreditbillService(
            new CreditbillRepoImpl(),
            new CreditBillItemRepoImpl()
    );

    private LocalDate fromDate;
    private LocalDate toDate;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupKeyboardNavigation();
    }

    private void setupTableColumns() {
        // Configure table columns using PropertyValueFactory
        billid.setCellValueFactory(new PropertyValueFactory<>("creditbillId"));
        cusname.setCellValueFactory(new PropertyValueFactory<>("creditcustomerName"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("creditbillDate"));
        itemquantity.setCellValueFactory(new PropertyValueFactory<>("credititemQuantity"));
        totalprice.setCellValueFactory(new PropertyValueFactory<>("credittotalPrice"));
        netprice.setCellValueFactory(new PropertyValueFactory<>("creditnetPrice"));

        // Calculate and display credit balance
        creditbalance.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(
                        cellData.getValue().getCredittotalPrice() -
                                cellData.getValue().getCreditnetPrice()
                ).asObject()
        );

        // Status button column
        creditstatus.setCellFactory(param -> new TableCell<>() {
            private final Button statusBtn = new Button("Pending");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(statusBtn);
                }
            }
        });

        // View items button column with functionality
        viewitem.setCellFactory(param -> new TableCell<>() {
            private final Button viewBtn = new Button("View");

            {
                // Set green color for the view button
                viewBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                viewBtn.setOnAction(event -> {
                    CreditbillDTO creditbill = getTableView().getItems().get(getIndex());
                    openBillItemsWindow(creditbill.getCreditbillId());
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
        creditbilllist.setOnKeyPressed(this::handleTableKeyPress);

        // Ensure the table is focusable and request focus
        creditbilllist.setFocusTraversable(true);

        // Select the first item when table is loaded
        Platform.runLater(() -> {
            creditbilllist.requestFocus();
            if (!creditbilllist.getItems().isEmpty()) {
                creditbilllist.getSelectionModel().selectFirst();
            }
        });
    }

    private void handleTableKeyPress(KeyEvent event) {
        if (creditbilllist.getItems().isEmpty()) {
            return; // No items to navigate
        }

        KeyCode code = event.getCode();
        int selectedIndex = creditbilllist.getSelectionModel().getSelectedIndex();
        int itemCount = creditbilllist.getItems().size();

        switch (code) {
            case UP:
                if (selectedIndex > 0) {
                    creditbilllist.getSelectionModel().select(selectedIndex - 1);
                    creditbilllist.scrollTo(selectedIndex - 1);
                }
                event.consume();
                break;

            case DOWN:
                if (selectedIndex < itemCount - 1) {
                    creditbilllist.getSelectionModel().select(selectedIndex + 1);
                    creditbilllist.scrollTo(selectedIndex + 1);
                }
                event.consume();
                break;

            case ENTER:
                if (selectedIndex >= 0) {
                    CreditbillDTO selectedBill = creditbilllist.getSelectionModel().getSelectedItem();
                    openBillItemsWindow(selectedBill.getCreditbillId());
                }
                event.consume();
                break;

            case HOME:
                if (itemCount > 0) {
                    creditbilllist.getSelectionModel().selectFirst();
                    creditbilllist.scrollTo(0);
                }
                event.consume();
                break;

            case END:
                if (itemCount > 0) {
                    creditbilllist.getSelectionModel().selectLast();
                    creditbilllist.scrollTo(itemCount - 1);
                }
                event.consume();
                break;

            case PAGE_UP:
                if (itemCount > 0) {
                    int newIndex = Math.max(0, selectedIndex - 10);
                    creditbilllist.getSelectionModel().select(newIndex);
                    creditbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;

            case PAGE_DOWN:
                if (itemCount > 0) {
                    int newIndex = Math.min(itemCount - 1, selectedIndex + 10);
                    creditbilllist.getSelectionModel().select(newIndex);
                    creditbilllist.scrollTo(newIndex);
                }
                event.consume();
                break;
        }
    }

    public void setDateRange(LocalDate fromDate, LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        loadCreditBills();
    }

    private void loadCreditBills() {
        try {
            if (fromDate != null && toDate != null) {
                List<CreditbillDTO> creditBills = creditbillService.getCreditBillsByDateRange(fromDate, toDate);
                ObservableList<CreditbillDTO> observableList = FXCollections.observableArrayList(creditBills);
                creditbilllist.setItems(observableList);

                // Select the first item if available
                if (!observableList.isEmpty()) {
                    creditbilllist.getSelectionModel().selectFirst();
                }
            }
        } catch (Exception e) {
            showErrorAlert("Failed to load credit bills", e.getMessage());
            e.printStackTrace();
        }
    }

    private void openBillItemsWindow(int billId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreditReportListView.fxml"));
            Parent root = loader.load();

            CreditReportlistViewController controller = loader.getController();
            controller.loadItemsForBill(billId);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Bill Items - ID: " + billId);
            stage.show();
        } catch (IOException e) {
            showErrorAlert("Failed to open bill items window", e.getMessage());
            e.printStackTrace();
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
            ExcelExporter.exportCreditBillsToExcel(creditbilllist, stage);
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Excel Export Failed", e.getMessage());
        }
    }
}