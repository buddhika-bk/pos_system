package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.entity.CreditBillItem;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CreditListViewController implements Initializable {
    @FXML
    private TableView<CreditBillItem> viewitemlisttable;

    @FXML
    private TableColumn<CreditBillItem, String> itemnameview;

    @FXML
    private TableColumn<CreditBillItem, Integer> itwmquntityview;

    @FXML
    private TableColumn<CreditBillItem, Double> itemspriceview;

    private ObservableList<CreditBillItem> itemsList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize table columns
        itemnameview.setCellValueFactory(new PropertyValueFactory<>("itemNameList"));
        itwmquntityview.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        itemspriceview.setCellValueFactory(new PropertyValueFactory<>("itemNetPriceList"));

        // Set the table's items
        viewitemlisttable.setItems(itemsList);
    }

    public void initializeItems(List<CreditBillItem> items) {
        itemsList.clear();
        itemsList.addAll(items);
        viewitemlisttable.refresh(); // Refresh the table to show new data
    }
}