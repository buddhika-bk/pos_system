package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.entity.CreditBillItem;
import lk.webpoint.service.CreditBillItemService;
import lk.webpoint.repo.CreditBillItemRepoImpl;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CreditReportlistViewController implements Initializable {
    @FXML public TableView<CreditBillItem> viewitemlisttable;
    @FXML public TableColumn<CreditBillItem, String> itemnameview;
    @FXML public TableColumn<CreditBillItem, Integer> itwmquntityview;
    @FXML public TableColumn<CreditBillItem, Double> itemspriceview;

    private final CreditBillItemService creditBillItemService = new CreditBillItemService(new CreditBillItemRepoImpl());
    private ObservableList<CreditBillItem> itemsList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        itemnameview.setCellValueFactory(new PropertyValueFactory<>("itemNameList"));
        itwmquntityview.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        itemspriceview.setCellValueFactory(new PropertyValueFactory<>("itemNetPriceList"));
        viewitemlisttable.setItems(itemsList);
    }

    public void loadItemsForBill(int creditBillId) {
        List<CreditBillItem> items = creditBillItemService.getItemsByCreditBillId(creditBillId);
        itemsList.clear();
        itemsList.addAll(items);
    }
}