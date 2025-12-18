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
import lk.webpoint.entity.CreditBillItem;
import lk.webpoint.repo.CreditBillItemRepoImpl;
import lk.webpoint.repo.CreditbillRepoImpl;
import lk.webpoint.service.CreditBillItemService;
import lk.webpoint.service.CreditbillService;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class CreditListController implements Initializable {
    @FXML public TableView<CreditbillDTO> creditbilllist;
    @FXML public TableColumn<CreditbillDTO, Integer> billid;
    @FXML public TableColumn<CreditbillDTO, String> cusname;
    @FXML public TableColumn<CreditbillDTO, LocalDate> billdate;
    @FXML public TableColumn<CreditbillDTO, Integer> itemquantity;
    @FXML public TableColumn<CreditbillDTO, Double> totalprice;
    @FXML public TableColumn<CreditbillDTO, Double> netprice;
    @FXML public TableColumn<CreditbillDTO, Double> creditbalance;
    @FXML public TableColumn<CreditbillDTO, Void> creditstatus;
    @FXML public TableColumn<CreditbillDTO, Void> viewitem;

    private final CreditbillService creditbillService = new CreditbillService(
            new CreditbillRepoImpl(),
            new CreditBillItemRepoImpl()
    );

    private final CreditBillItemService creditBillItemService = new CreditBillItemService(new CreditBillItemRepoImpl());
    public TextField cusnic;
    public TextField payamount;
    public Label totalbalance;
    public Label balanceamount;
    public DatePicker chckdate;
    public Button chckbtn;
    public Label totalamount;
    public Button checknicbutton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadCreditBills();
        setupKeyboardNavigation();
        chckdate.setValue(LocalDate.now()); // Set default to today's date
    }

    private void setupTableColumns() {
        billid.setCellValueFactory(new PropertyValueFactory<>("creditbillId"));
        cusname.setCellValueFactory(new PropertyValueFactory<>("creditcustomerName"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("creditbillDate"));
        itemquantity.setCellValueFactory(new PropertyValueFactory<>("credititemQuantity"));
        totalprice.setCellValueFactory(new PropertyValueFactory<>("credittotalPrice"));
        netprice.setCellValueFactory(new PropertyValueFactory<>("creditnetPrice"));

        // Custom cell value factory for credit balance
        creditbalance.setCellValueFactory(cellData -> {
            double balance = cellData.getValue().getCredittotalPrice() - cellData.getValue().getCreditnetPrice();
            return new SimpleDoubleProperty(balance).asObject();
        });

        // Status button column
        creditstatus.setCellFactory(param -> new TableCell<>() {
            private final Button statusBtn = new Button("Status");

            {
                statusBtn.setOnAction(event -> {
                    CreditbillDTO creditbill = getTableView().getItems().get(getIndex());
                    // Add your status button functionality here
                    System.out.println("Status button clicked for bill ID: " + creditbill.getCreditbillId());
                });
            }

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

        // View items button column
        viewitem.setCellFactory(param -> new TableCell<>() {
            private final Button viewBtn = new Button("VIEW");

            {
                // Set green color for the view button
                viewBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                viewBtn.setOnAction(event -> {
                    CreditbillDTO creditbill = getTableView().getItems().get(getIndex());
                    openCreditBillItems(creditbill);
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
                    openCreditBillItems(selectedBill);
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

    private void openCreditBillItems(CreditbillDTO creditbill) {
        try {
            System.out.println("Loading items for bill ID: " + creditbill.getCreditbillId());

            // Load the items for the selected credit bill
            List<CreditBillItem> items = creditBillItemService.getItemsByCreditBillId(creditbill.getCreditbillId());

            System.out.println("Found " + items.size() + " items for bill ID " + creditbill.getCreditbillId());

            // Load the FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreditListView.fxml"));
            Parent root = loader.load();

            // Get the controller
            CreditListViewController controller = loader.getController();
            System.out.println("Passing items to controller: " + items);
            controller.initializeItems(items);

            // Show the window
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Credit Bill Items - ID: " + creditbill.getCreditbillId());
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load items", e.getMessage());
        }
    }

    // In CreditListController.java
    private void loadCreditBills() {
        try {
            System.out.println("Attempting to load credit bills...");
            List<CreditbillDTO> creditBills = creditbillService.getAllCreditBills();
            System.out.println("Retrieved " + creditBills.size() + " credit bills from service");

            if (creditBills.isEmpty()) {
                System.out.println("No credit bills found in database");
            } else {
                System.out.println("First bill details: " + creditBills.get(0).getCreditcustomerName() +
                        ", " + creditBills.get(0).getCredittotalPrice());
            }

            ObservableList<CreditbillDTO> bills = FXCollections.observableArrayList(creditBills);
            creditbilllist.setItems(bills);

            // Select the first item if available
            if (!bills.isEmpty()) {
                creditbilllist.getSelectionModel().selectFirst();
            }

            System.out.println("Table items set: " + creditbilllist.getItems().size());
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to load credit bills");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // In CreditListController.java
    public void chcknicaction(ActionEvent actionEvent) {
        LocalDate selectedDate = chckdate.getValue();

        if (selectedDate == null) {
            showAlert("Error", "Date Required", "Please select a date to check");
            return;
        }

        try {
            double total = creditbillService.getTotalNetPriceByDate(selectedDate);
            totalamount.setText(String.format("%.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate total: " + e.getMessage());
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void checkaction(ActionEvent actionEvent) {
    }
}