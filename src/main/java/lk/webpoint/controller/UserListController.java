package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import lk.webpoint.dto.UserDTO;
import lk.webpoint.service.UserService;

import java.io.IOException;
import java.util.List;

public class UserListController {
    @FXML
    public TableView<UserDTO> userlisttable;
    @FXML
    public TableColumn<UserDTO, Integer> userid;
    @FXML
    public TableColumn<UserDTO, String> username;
    @FXML
    public TableColumn<UserDTO, String> nic;
    @FXML
    public TableColumn<UserDTO, String> contact;
    @FXML
    public TableColumn<UserDTO, String> password;
    @FXML
    public TableColumn<UserDTO, String> userrole;
    @FXML
    public TableColumn<UserDTO, Void> update;
    @FXML
    public TableColumn<UserDTO, Void> delete;

    private UserService userService = new UserService();
    private ObservableList<UserDTO> userList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set up table columns
        userid.setCellValueFactory(new PropertyValueFactory<>("userId"));
        username.setCellValueFactory(new PropertyValueFactory<>("username"));
        nic.setCellValueFactory(new PropertyValueFactory<>("nic"));
        contact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        password.setCellValueFactory(new PropertyValueFactory<>("password"));
        userrole.setCellValueFactory(new PropertyValueFactory<>("userRoleName"));

        // Set up update button column
        update.setCellFactory(param -> new TableCell<UserDTO, Void>() {
            private final Button updateButton = new Button("UPDATE");

            {
                updateButton.setOnAction(event -> {
                    UserDTO user = getTableView().getItems().get(getIndex());
                    openUpdateUserWindow(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(updateButton);
                }
            }
        });

        // Set up delete button column
        delete.setCellFactory(param -> new TableCell<UserDTO, Void>() {
            private final Button deleteButton = new Button("DELETE");

            {
                deleteButton.setOnAction(event -> {
                    UserDTO user = getTableView().getItems().get(getIndex());
                    deleteUser(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });

        // Load user data
        loadUserData();
    }

    private void loadUserData() {
        try {
            List<UserDTO> users = userService.getAllUsers();
            userList.clear();
            userList.addAll(users);
            userlisttable.setItems(userList);
        } catch (Exception e) {
            showAlert("Error", "Failed to load user data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openUpdateUserWindow(UserDTO user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/UserUpdate.fxml"));
            Parent root = loader.load();

            UserUpdateController controller = loader.getController();
            controller.setUserData(user);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Update User");
            stage.show();

            // Refresh table after update window is closed
            stage.setOnHidden(event -> loadUserData());
        } catch (IOException e) {
            showAlert("Error", "Failed to open update window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteUser(UserDTO user) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete User");
        alert.setContentText("Are you sure you want to delete user: " + user.getUsername() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    boolean success = userService.deleteUser(user.getUserId());
                    if (success) {
                        showAlert("Success", "User deleted successfully!");
                        loadUserData();
                    } else {
                        showAlert("Error", "Failed to delete user.");
                    }
                } catch (Exception e) {
                    showAlert("Error", "Failed to delete user: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}