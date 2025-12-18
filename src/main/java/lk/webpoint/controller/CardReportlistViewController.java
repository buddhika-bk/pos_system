package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.entity.CardBillItem;
import lk.webpoint.repo.CardBillItemRepoImpl;
import lk.webpoint.service.CardBillItemService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CardReportlistViewController implements Initializable {
    @FXML public TableView<CardBillItem> viewitemlisttable;
    @FXML public TableColumn<CardBillItem, String> itemnameview;
    @FXML public TableColumn<CardBillItem, Integer> itwmquntityview;
    @FXML public TableColumn<CardBillItem, Double> itemspriceview;

    private int cardBillId;
    private final CardBillItemService cardBillItemService = new CardBillItemService(new CardBillItemRepoImpl());

    public void setCardBillId(int cardBillId) {
        this.cardBillId = cardBillId;
        loadCardBillItems();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
    }

    private void setupTableColumns() {
        itemnameview.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        itwmquntityview.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        itemspriceview.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
    }

    private void loadCardBillItems() {
        try {
            List<CardBillItem> items = cardBillItemService.getItemsByCardBillId(cardBillId);
            if (items == null || items.isEmpty()) {
                showAlert("Information", "No items found for this bill");
                return;
            }
            ObservableList<CardBillItem> observableItems = FXCollections.observableArrayList(items);
            viewitemlisttable.setItems(observableItems);
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Error Loading Items", "Failed to load bill items: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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