package lk.webpoint.controller;

import javafx.beans.property.SimpleStringProperty;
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
import lk.webpoint.dto.RoleDTO;
import lk.webpoint.service.RoleService;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class RoleListController implements Initializable {

    public Button addrolebtn;
    public TableView<RoleDTO> rolelisttable;
    public TableColumn<RoleDTO, Integer> roleid;
    public TableColumn<RoleDTO, String> rolename;
    public TableColumn<RoleDTO, String> action;

    private final RoleService roleService = new RoleService();
    private final ObservableList<RoleDTO> roleList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTableColumns();
        loadRoleData();
    }

    private void initializeTableColumns() {
        roleid.setCellValueFactory(new PropertyValueFactory<>("roleId"));
        rolename.setCellValueFactory(new PropertyValueFactory<>("roleName"));

        // Action column with delete button
        action.setCellValueFactory(cellData -> new SimpleStringProperty(""));
        action.setCellFactory(column -> new TableCell<RoleDTO, String>() {
            private final Button deleteButton = new Button("DELETE");

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    deleteButton.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white;");
                    deleteButton.setOnAction(event -> {
                        RoleDTO role = getTableView().getItems().get(getIndex());
                        deleteRole(role.getRoleId(), role.getRoleName());
                    });
                    setGraphic(deleteButton);
                }
            }
        });
    }

    private void loadRoleData() {
        try {
            roleList.clear();
            roleList.addAll(roleService.getAllRoles());
            rolelisttable.setItems(roleList);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load role data: " + e.getMessage());
        }
    }

    private void deleteRole(int roleId, String roleName) {
        try {
            // Confirm deletion
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirm Delete");
            confirmation.setHeaderText("Delete Role");
            confirmation.setContentText("Are you sure you want to delete the role: " + roleName + "?");

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    if (roleService.deleteRole(roleId)) {
                        showAlert("Success", "Role deleted successfully!");
                        loadRoleData(); // Refresh the table
                    } else {
                        showAlert("Error", "Failed to delete role");
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An error occurred while deleting: " + e.getMessage());
        }
    }

    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();

        // Refresh the table when the add role window is closed
        stage.setOnHidden(event -> loadRoleData());
    }

    public void addroleaction(ActionEvent actionEvent) throws IOException {
        loadNewWindow("/view/RoleAdd.fxml", "Add Role");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}