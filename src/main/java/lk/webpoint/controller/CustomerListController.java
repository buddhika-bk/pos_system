package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import lk.webpoint.dto.CustomerDTO;
import lk.webpoint.service.CustomerService;
import lombok.SneakyThrows;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CustomerListController implements Initializable {
    public Button addcustomerbtn;
    public TableView<CustomerDTO> customerTable;
    public TableColumn<CustomerDTO, Integer> cusid;
    public TableColumn<CustomerDTO, String> cusname;
    public TableColumn<CustomerDTO, String> cusnic;
    public TableColumn<CustomerDTO, String> cuscontact;
    public TableColumn<CustomerDTO, String> cusaddress;
    public TableColumn<CustomerDTO, Void> cusupdate;
    public TableColumn<CustomerDTO, Void> cusdelete;

    private final CustomerService customerService = new CustomerService();
    public Button searchbtn;
    public TextField searchtext;
    public Button creditbtn;

    public void addcustomer(ActionEvent actionEvent) throws IOException {
        Parent customeraddRoot = FXMLLoader.load(getClass().getResource("/view/CustomerAdd.fxml"));
        Stage stage = (Stage) addcustomerbtn.getScene().getWindow();
        stage.setScene(new Scene(customeraddRoot));
        stage.setTitle("Add Customer");
        stage.show();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            loadCustomerTable();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load customer data").show();
        }
    }

    private void loadCustomerTable() throws SQLException, ClassNotFoundException {
        ObservableList<CustomerDTO> list = FXCollections.observableArrayList(customerService.getAllCustomers());

        cusid.setCellValueFactory(new PropertyValueFactory<>("id"));
        cusname.setCellValueFactory(new PropertyValueFactory<>("name"));
        cusnic.setCellValueFactory(new PropertyValueFactory<>("nic"));
        cuscontact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        cusaddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        // Update Button Column - Green color
        cusupdate.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Update");

            {
                // Set green background and white text for Update button
                btn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");

                // Add hover effect
                btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #218838; -fx-text-fill: white; -fx-font-weight: bold;"));
                btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;"));

                btn.setOnAction(event -> {
                    try {
                        CustomerDTO selectedCustomer = getTableView().getItems().get(getIndex());

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CustomerUpdate.fxml"));
                        Parent root = loader.load();

                        CustomerUpdateConroller controller = loader.getController();
                        controller.setCustomerData(selectedCustomer);

                        Stage stage = (Stage) getTableView().getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Update Customer");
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
        cusdelete.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                // Set red background and white text for Delete button
                btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");

                // Add hover effect
                btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #c82333; -fx-text-fill: white; -fx-font-weight: bold;"));
                btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;"));

                btn.setOnAction(event -> {
                    CustomerDTO customer = getTableView().getItems().get(getIndex());

                    // Add confirmation dialog before deleting
                    Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmation.setTitle("Confirm Delete");
                    confirmation.setHeaderText("Delete Customer");
                    confirmation.setContentText("Are you sure you want to delete customer: " + customer.getName() + "?");

                    confirmation.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) {
                            boolean deleted = customerService.deleteCustomerById(customer.getId());
                            if (deleted) {
                                getTableView().getItems().remove(customer);
                                new Alert(Alert.AlertType.INFORMATION, "Customer deleted successfully!").show();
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

        customerTable.setItems(list);
    }

    public void searchaction(ActionEvent actionEvent) {
        String keyword = searchtext.getText().trim();

        if (keyword.isEmpty()) {
            try {
                loadCustomerTable(); // reload all if empty
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Failed to reload customers").show();
            }
            return;
        }

        ObservableList<CustomerDTO> filteredList = FXCollections.observableArrayList(
                customerService.searchCustomersByNic(keyword)
        );
        customerTable.setItems(filteredList);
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
        loadNewWindow("/view/CustomerCreditList.fxml", "Customer Credit List");
    }
}