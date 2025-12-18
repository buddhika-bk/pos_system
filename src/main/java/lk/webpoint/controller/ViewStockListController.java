package lk.webpoint.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.dto.StockDTO;
import lk.webpoint.service.StockService;

import java.net.URL;
import java.util.ResourceBundle;

public class ViewStockListController implements Initializable {
    public TableView<StockDTO> viewlisttable;
    public TableColumn<StockDTO, Integer> stockid;
    public TableColumn<StockDTO, String> stockdate;
    public TableColumn<StockDTO, String> itemcode;
    public TableColumn<StockDTO, String> itemname;
    public TableColumn<StockDTO, Double> labelprice;
    public TableColumn<StockDTO, Integer> quantity;
    public TableColumn<StockDTO, String> addstock;
    public TableColumn<StockDTO, String> outstock;
    public TableColumn<StockDTO, String> purpose;

    private final StockService stockService = new StockService();
    private final ObservableList<StockDTO> stockList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTableColumns();
        loadStockData(); // Load data automatically when the window opens
    }

    private void initializeTableColumns() {
        stockid.setCellValueFactory(new PropertyValueFactory<>("stockId"));
        stockdate.setCellValueFactory(new PropertyValueFactory<>("stockDate"));
        itemcode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        itemname.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        labelprice.setCellValueFactory(new PropertyValueFactory<>("labelPrice"));
        quantity.setCellValueFactory(new PropertyValueFactory<>("stockAmount"));
        purpose.setCellValueFactory(new PropertyValueFactory<>("purpose"));

        // Custom cell value factories for boolean columns
        addstock.setCellValueFactory(cellData -> {
            boolean value = cellData.getValue().isAddStock();
            return new SimpleStringProperty(value ? "YES" : "-");
        });

        outstock.setCellValueFactory(cellData -> {
            boolean value = cellData.getValue().isOutStock();
            return new SimpleStringProperty(value ? "YES" : "-");
        });
    }

    public void loadStockData() {
        try {
            stockList.clear();
            stockList.addAll(stockService.getAllStockAdjustments());
            viewlisttable.setItems(stockList);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load stock data: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}