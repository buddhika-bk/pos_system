package lk.webpoint.controller;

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
import javafx.stage.Stage;
import lk.webpoint.dto.SupplierDTO;
import lk.webpoint.service.SupplierService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class SupplierListController implements Initializable {
    public Button addsupplierbtn;
    public TableView<SupplierDTO> supplierTable;
    public TableColumn<SupplierDTO, Integer> supid;
    public TableColumn<SupplierDTO, String> comname;
    public TableColumn<SupplierDTO, String> comemail;
    public TableColumn<SupplierDTO, String> comcontact;
    public TableColumn<SupplierDTO, String> note;
    public TableColumn<SupplierDTO, Void> supupdate;
    public TableColumn<SupplierDTO, Void> supdelete;
    public TextField searchtext;
    public Button searchbtn;

    private final SupplierService supplierService = new SupplierService();
    public Button creditbtn;

    public void addsupplier(ActionEvent actionEvent) throws IOException {
        Parent supplierAddRoot = FXMLLoader.load(getClass().getResource("/view/SupplierAdd.fxml"));
        Stage stage = (Stage) addsupplierbtn.getScene().getWindow();
        stage.setScene(new Scene(supplierAddRoot));
        stage.setTitle("Add Supplier");
        stage.show();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            loadSupplierTable();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load supplier data").show();
        }
    }

    private void loadSupplierTable() throws SQLException, ClassNotFoundException {
        ObservableList<SupplierDTO> list = FXCollections.observableArrayList(supplierService.getAllSuppliers());

        supid.setCellValueFactory(new PropertyValueFactory<>("id"));
        comname.setCellValueFactory(new PropertyValueFactory<>("companyname"));
        comemail.setCellValueFactory(new PropertyValueFactory<>("email"));
        comcontact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        note.setCellValueFactory(new PropertyValueFactory<>("note"));

        // Update Button Column - Green color
        supupdate.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Update");

            {
                btn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
                btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #218838; -fx-text-fill: white; -fx-font-weight: bold;"));
                btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;"));

                btn.setOnAction(event -> {
                    try {
                        SupplierDTO selectedSupplier = getTableView().getItems().get(getIndex());

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SupplierUpdate.fxml"));
                        Parent root = loader.load();

                        SupplierUpdateConroller controller = loader.getController();
                        controller.setSupplierData(selectedSupplier);

                        Stage stage = (Stage) getTableView().getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Update Supplier");
                        stage.show();

                    } catch (IOException e) {
                        e.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Failed to open update form").show();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        // Delete Button Column - Red color
        supdelete.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
                btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #c82333; -fx-text-fill: white; -fx-font-weight: bold;"));
                btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;"));

                btn.setOnAction(event -> {
                    SupplierDTO supplier = getTableView().getItems().get(getIndex());

                    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmation.setTitle("Confirm Delete");
                    confirmation.setHeaderText("Delete Supplier");
                    confirmation.setContentText("Are you sure you want to delete supplier: " + supplier.getCompanyname() + "?");

                    confirmation.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) {
                            boolean deleted = supplierService.deleteSupplierById(supplier.getId());
                            if (deleted) {
                                getTableView().getItems().remove(supplier);
                                new Alert(Alert.AlertType.INFORMATION, "Supplier deleted successfully!").show();
                            } else {
                                new Alert(Alert.AlertType.ERROR, "Delete failed").show();
                            }
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        supplierTable.setItems(list);
    }

    public void searchaction(ActionEvent actionEvent) {
        String keyword = searchtext.getText().trim();

        if (keyword.isEmpty()) {
            try {
                loadSupplierTable(); // reload all if empty
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Failed to reload suppliers").show();
            }
            return;
        }

        ObservableList<SupplierDTO> filteredList = FXCollections.observableArrayList(
                supplierService.searchSuppliersByName(keyword)
        );
        supplierTable.setItems(filteredList);
    }



    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Loading Window");
            alert.setHeaderText("Failed to open " + title);
            alert.setContentText("File not found: " + fxmlPath + "\n\nError: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void creditaction(ActionEvent actionEvent) throws IOException {
        if (creditbtn.isDisabled()) {
            return;
        }
        loadNewWindow("/view/SupplierCreditList.fxml", "Supplier Credit List");
    }
}