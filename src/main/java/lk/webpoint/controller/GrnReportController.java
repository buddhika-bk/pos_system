package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.util.ExcelExporter;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class GrnReportController implements Initializable {
    @FXML public TableView<GrnDTO> grnreporttable;
    @FXML public TableColumn<GrnDTO, Integer> grnidlist;
    @FXML public TableColumn<GrnDTO, String> itemcodelist;
    @FXML public TableColumn<GrnDTO, String> batchnolist;
    @FXML public TableColumn<GrnDTO, String> itemnamelist;
    @FXML public TableColumn<GrnDTO, String> supplierlist;
    @FXML public TableColumn<GrnDTO, String> billnolist;
    @FXML public TableColumn<GrnDTO, Integer> quantitylist;
    @FXML public TableColumn<GrnDTO, Double> buycostlist;
    @FXML public TableColumn<GrnDTO, Double> buydiscountlist;
    @FXML public TableColumn<GrnDTO, Double> labelpricelist;
    @FXML public TableColumn<GrnDTO, Double> netpricelist;
    @FXML public TableColumn<GrnDTO, Double> totalpricelist;
    @FXML public TableColumn<GrnDTO, LocalDate> grndatelist;
    @FXML public Button grnexcelbtn;

    private final GrnService grnService = new GrnService();
    private LocalDate fromDate;
    private LocalDate toDate;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Check if all table columns are properly initialized
//        if (grnidlist != null && itemcodelist != null && batchnolist != null &&
//                itemnamelist != null && supplierlist != null && billnolist != null &&
//                quantitylist != null && buycostlist != null && buydiscountlist != null &&
//                labelpricelist != null && netpricelist != null && totalpricelist != null &&
//                grndatelist != null) {
            initializeTableColumns();
//        } else {
//            System.err.println("One or more TableColumn components are null. Check FXML file.");
//        }
    }

    private void initializeTableColumns() {
        try {
            grnidlist.setCellValueFactory(new PropertyValueFactory<>("id"));
            itemcodelist.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
            batchnolist.setCellValueFactory(new PropertyValueFactory<>("batchNo"));
            itemnamelist.setCellValueFactory(new PropertyValueFactory<>("itemName"));
            supplierlist.setCellValueFactory(new PropertyValueFactory<>("supplier"));
            billnolist.setCellValueFactory(new PropertyValueFactory<>("billRefNo"));
            quantitylist.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            buycostlist.setCellValueFactory(new PropertyValueFactory<>("buyingCost"));
            buydiscountlist.setCellValueFactory(new PropertyValueFactory<>("buyDiscount"));
            labelpricelist.setCellValueFactory(new PropertyValueFactory<>("labelPrice"));
            netpricelist.setCellValueFactory(new PropertyValueFactory<>("netPrice"));
            totalpricelist.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
            grndatelist.setCellValueFactory(new PropertyValueFactory<>("grnDate"));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error initializing table columns: " + e.getMessage());
        }
    }

    public void setDateRange(LocalDate fromDate, LocalDate toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        loadGrnData();
    }

    private void loadGrnData() {
        try {
            List<GrnDTO> grnList = grnService.getGrnsByDateRange(fromDate, toDate);
            ObservableList<GrnDTO> observableList = FXCollections.observableArrayList(grnList);
            grnreporttable.setItems(observableList);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load GRN data", e.getMessage());
        }
    }

    public void grnexcelaction(ActionEvent actionEvent) {
        try {
            // Get the stage from any component in the scene
            Stage stage = (Stage) grnexcelbtn.getScene().getWindow();
            ExcelExporter.exportGrnToExcel(grnreporttable, stage);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Excel Export Failed", e.getMessage());
        }
    }

    private void showAlert(String title, String header, String content) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }
}