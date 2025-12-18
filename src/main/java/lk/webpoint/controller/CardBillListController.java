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
import javafx.util.Callback;
import lk.webpoint.dto.CardbillDTO;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.repo.CardBillItemRepoImpl;
import lk.webpoint.repo.CardRepoImpl;
import lk.webpoint.service.CardBillService;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CardBillListController implements Initializable {
    @FXML public TableView<Cardbill> cashbilllist;
    @FXML public TableColumn<Cardbill, Integer> billid;
    @FXML public TableColumn<Cardbill, LocalDate> billdate;
    @FXML public TableColumn<Cardbill, Integer> itemquantity;
    @FXML public TableColumn<Cardbill, Double> totalprice;
    @FXML public TableColumn<Cardbill, Double> netprice;
    @FXML public TableColumn<Cardbill, Void> viewitem;
    @FXML public DatePicker chckdate;
    @FXML public Button chckbtn;
    @FXML public Label totalamount;

    private final CardBillService cardBillService = new CardBillService(
            new CardRepoImpl(),
            new CardBillItemRepoImpl()
    );

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadCardBills();
        setupViewButtonColumn();
        setupKeyboardNavigation();
    }

    private void setupTableColumns() {
        billid.setCellValueFactory(new PropertyValueFactory<>("billId"));
        billdate.setCellValueFactory(new PropertyValueFactory<>("billDate"));
        itemquantity.setCellValueFactory(new PropertyValueFactory<>("itemQuantity"));
        totalprice.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        netprice.setCellValueFactory(new PropertyValueFactory<>("netPrice"));
    }

    private void setupViewButtonColumn() {
        Callback<TableColumn<Cardbill, Void>, TableCell<Cardbill, Void>> cellFactory =
                new Callback<TableColumn<Cardbill, Void>, TableCell<Cardbill, Void>>() {
                    @Override
                    public TableCell<Cardbill, Void> call(final TableColumn<Cardbill, Void> param) {
                        final TableCell<Cardbill, Void> cell = new TableCell<Cardbill, Void>() {
                            private final Button viewBtn = new Button("VIEW");

                            {
                                viewBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
                                viewBtn.setOnAction((ActionEvent event) -> {
                                    Cardbill cardbill = getTableView().getItems().get(getIndex());
                                    openCardBillItemsView(cardbill);
                                });

                                // Add mouse click event to the entire cell
                                setOnMouseClicked(event -> {
                                    if (!isEmpty() && event.getClickCount() == 1) {
                                        Cardbill cardbill = getTableView().getItems().get(getIndex());
                                        openCardBillItemsView(cardbill);
                                    }
                                });

                                // Style the cell to look clickable
                                setStyle("-fx-cursor: hand; -fx-alignment: center;");
                            }

                            @Override
                            public void updateItem(Void item, boolean empty) {
                                super.updateItem(item, empty);
                                if (empty) {
                                    setGraphic(null);
                                    setStyle(""); // Reset style when empty
                                } else {
                                    setGraphic(viewBtn);
                                    setStyle("-fx-cursor: hand; -fx-alignment: center;"); // Apply style when not empty
                                }
                            }
                        };
                        return cell;
                    }
                };

        viewitem.setCellFactory(cellFactory);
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
                    Cardbill selectedBill = cashbilllist.getSelectionModel().getSelectedItem();
                    openCardBillItemsView(selectedBill);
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

    private void openCardBillItemsView(Cardbill cardbill) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CardListView.fxml"));
            Parent root = loader.load();

            CardListViewController controller = loader.getController();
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

    private void loadCardBills() {
        try {
            // Convert DTOs to Entities
            List<CardbillDTO> cardBillDTOs = cardBillService.getAllCardBillsAsDTO();
            List<Cardbill> cardBills = convertDTOsToEntities(cardBillDTOs);

            ObservableList<Cardbill> bills = FXCollections.observableArrayList(cardBills);
            cashbilllist.setItems(bills);

            // Select the first item if available
            if (!bills.isEmpty()) {
                cashbilllist.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            showErrorAlert("Failed to load card bills", e.getMessage());
        }
    }

    private List<Cardbill> convertDTOsToEntities(List<CardbillDTO> dtos) {
        return dtos.stream()
                .map(dto -> {
                    Cardbill cardbill = new Cardbill(
                            dto.getBillDate(),
                            dto.getItemQuantity(),
                            dto.getTotalPrice(),
                            dto.getNetPrice(),
                            dto.getPaymentMethod()
                    );
                    cardbill.setBillId(dto.getBillId());
                    return cardbill;
                })
                .collect(Collectors.toList());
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
        List<Cardbill> allBills = cashbilllist.getItems(); // Use current table items

        return allBills.stream()
                .filter(bill -> bill.getBillDate().equals(date))
                .mapToDouble(Cardbill::getNetPrice)
                .sum();
    }

    private void filterBillsByDate(LocalDate date) {
        List<Cardbill> allBills = cashbilllist.getItems(); // Use current table items

        ObservableList<Cardbill> filteredBills = FXCollections.observableArrayList(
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