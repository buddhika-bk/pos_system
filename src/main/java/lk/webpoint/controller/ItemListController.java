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
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.service.ItemService;
import lk.webpoint.util.SinhalaTransliterator;
import lk.webpoint.util.UserSession;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ItemListController implements Initializable {

    @FXML public Button additembtn;
    @FXML public Button categorybtn;
    @FXML public TableView<ItemDTO> itemTable;
    @FXML public TableColumn<ItemDTO, String> itemcodelist;
    @FXML public TableColumn<ItemDTO, String> categorylist;
    @FXML public TableColumn<ItemDTO, String> namelist;
    @FXML public TableColumn<ItemDTO, String> unitlist;
    @FXML public TableColumn<ItemDTO, String> batchno;
    @FXML public TableColumn<ItemDTO, String> barcodelist;
    @FXML public TableColumn<ItemDTO, Double> labelpricelist;
    @FXML public TableColumn<ItemDTO, Double> discountlist;
    @FXML public TableColumn<ItemDTO, Double> netpricelist;
    @FXML public TableColumn<ItemDTO, Double> wholepricelist;
    @FXML public TableColumn<ItemDTO, Double> wholediscountlist;
    @FXML public TableColumn<ItemDTO, Void> updateaction;
    @FXML public TableColumn<ItemDTO, Void> deleteaction;

    private final ItemService itemService = new ItemService();
    public TextField itemname;
    public Button searchbtn;
    public TextField itemnamesinahala;
    public Label userrole;
    public Label username;

    private ObservableList<ItemDTO> allItems = FXCollections.observableArrayList();
    private String currentUserRole;
    private String currentUsername;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Get current user role and username from UserSession
            currentUserRole = UserSession.getCurrentUserRole();
            currentUsername = UserSession.getCurrentUsername();

            System.out.println("ItemListController - Current user: " + currentUsername + ", Role: " + currentUserRole);

            initializeTableColumns();
            loadItemData();
            setupActionButtons();
            setupSearchFunctionality();
            setupSinhalaTransliteration();
            setupRoleBasedAccess();

            // Set username and role labels
            updateUserLabels();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to initialize: " + e.getMessage());
        }
    }

    private void updateUserLabels() {
        if (username != null) {
            username.setText("User: " + (currentUsername != null ? currentUsername : "N/A"));
        }
        if (userrole != null) {
            userrole.setText("Role: " + (currentUserRole != null ? currentUserRole : "N/A"));
        }
    }

    // Add this method to set user data (if called from another controller)
    public void setUserData(String username, String userRole) {
        this.currentUsername = username;
        this.currentUserRole = userRole;

        // Update the UI labels
        updateUserLabels();

        // Setup role-based access after setting user data
        setupRoleBasedAccess();
    }

    private void setupRoleBasedAccess() {
        // Check if user should have restricted access (Cashier role)
        boolean isCashier = "Cashier".equals(currentUserRole);
        System.out.println("Is Cashier user: " + isCashier);

        // Hide category button for Cashier users
        if (categorybtn != null) {
            categorybtn.setVisible(!isCashier);
            categorybtn.setManaged(!isCashier);
        }

        // Hide action columns for Cashier users
        if (updateaction != null) {
            updateaction.setVisible(!isCashier);
        }
        if (deleteaction != null) {
            deleteaction.setVisible(!isCashier);
        }

        // Also hide add item button for Cashier users if needed
        if (additembtn != null) {
            additembtn.setVisible(!isCashier);
            additembtn.setManaged(!isCashier);
        }
    }

    private void initializeTableColumns() {
        // Regular columns
        itemcodelist.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        categorylist.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        namelist.setCellValueFactory(new PropertyValueFactory<>("name"));
        unitlist.setCellValueFactory(new PropertyValueFactory<>("unit"));
        batchno.setCellValueFactory(new PropertyValueFactory<>("batchno"));
        barcodelist.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        labelpricelist.setCellValueFactory(new PropertyValueFactory<>("labelPrice"));
        discountlist.setCellValueFactory(new PropertyValueFactory<>("customerDiscount"));
        netpricelist.setCellValueFactory(new PropertyValueFactory<>("netPrice"));
        wholepricelist.setCellValueFactory(new PropertyValueFactory<>("wholePrice"));
        wholediscountlist.setCellValueFactory(new PropertyValueFactory<>("wholeDiscount"));
    }

    private void setupSinhalaTransliteration() {
        itemnamesinahala.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                String sinhalaText = SinhalaTransliterator.transliterate(newValue);
                itemname.setText(sinhalaText);
            } else {
                itemname.clear();
            }
        });
    }

    private void loadItemData() throws SQLException, ClassNotFoundException {
        allItems = FXCollections.observableArrayList(itemService.getAllItems());
        itemTable.setItems(allItems);
    }

    private void setupSearchFunctionality() {
        // Real-time search as user types
        itemname.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                // If search field is empty, show all items
                itemTable.setItems(allItems);
            } else {
                // Filter items based on the entered text
                filterItemsByName(newValue.trim());
            }
        });
    }

    private void filterItemsByName(String searchText) {
        try {
            ObservableList<ItemDTO> filteredItems = FXCollections.observableArrayList(
                    itemService.getItemsByName(searchText)
            );
            itemTable.setItems(filteredItems);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error filtering items: " + e.getMessage());
        }
    }

    private void setupActionButtons() {
        // Update Button Column - GREEN color
        updateaction.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Update");

            {
                btn.getStyleClass().add("update-btn");
                btn.setStyle("-fx-cursor: hand; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8;");
                btn.setOnAction(event -> {
                    ItemDTO item = getTableView().getItems().get(getIndex());
                    openUpdateForm(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                // Only show button if user is not Cashier
                if (empty || "Cashier".equals(currentUserRole)) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });

        // Delete Button Column - RED color
        deleteaction.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                btn.getStyleClass().add("delete-btn");
                btn.setStyle("-fx-cursor: hand; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8;");
                btn.setOnAction(event -> {
                    ItemDTO item = getTableView().getItems().get(getIndex());
                    deleteItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                // Only show button if user is not Cashier
                if (empty || "Cashier".equals(currentUserRole)) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });
    }

    private void openUpdateForm(ItemDTO item) {
        // Check permission before opening update form
        if ("Cashier".equals(currentUserRole)) {
            showAlert("You don't have permission to update items");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ItemUpdate.fxml"));
            Parent root = loader.load();

            ItemUpdateConroller controller = loader.getController();
            controller.setItemData(item);

            Stage stage = (Stage) itemTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Update Item");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Failed to open update form");
        }
    }

    private void deleteItem(ItemDTO item) {
        // Check permission before deleting
        if ("Cashier".equals(currentUserRole)) {
            showAlert("You don't have permission to delete items");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete item " + item.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    boolean deleted = itemService.deleteItemById(item.getId());
                    if (deleted) {
                        // Remove from both allItems and current table view
                        allItems.remove(item);
                        itemTable.getItems().remove(item);
                        showAlert("Item deleted successfully!");
                    } else {
                        showAlert("Delete failed");
                    }
                } catch (Exception e) {
                    showAlert("Error deleting item: " + e.getMessage());
                }
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.show();
    }

    public void additem(ActionEvent actionEvent) throws IOException {
        // Check permission before adding item
        if ("Cashier".equals(currentUserRole)) {
            showAlert("You don't have permission to add items");
            return;
        }

        Parent root = FXMLLoader.load(getClass().getResource("/view/ItemAdd.fxml"));
        Stage stage = (Stage) additembtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Add Item");
        stage.show();
    }

    public void category(ActionEvent actionEvent) throws IOException {
        // Check permission before accessing category
        if ("Cashier".equals(currentUserRole)) {
            showAlert("You don't have permission to access categories");
            return;
        }

        Parent root = FXMLLoader.load(getClass().getResource("/view/CategoryList.fxml"));
        Stage stage = (Stage) categorybtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Category List");
        stage.show();
    }

    public void searchaction(ActionEvent actionEvent) {
        String searchName = itemname.getText().trim();

        if (searchName.isEmpty()) {
            // If search field is empty, show all items
            itemTable.setItems(allItems);
            showAlert("Please enter an item name to search");
            return;
        }

        try {
            // Search for exact or similar matches
            ObservableList<ItemDTO> searchResults = FXCollections.observableArrayList(
                    itemService.getItemsByName(searchName)
            );

            if (searchResults.isEmpty()) {
                showAlert("No items found with name: " + searchName);
            } else {
                itemTable.setItems(searchResults);
                showInfoAlert("Found " + searchResults.size() + " item(s) matching: " + searchName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error searching items: " + e.getMessage());
        }
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.show();
    }

    // Method to refresh the table (useful after updates)
    public void refreshTable() {
        try {
            allItems = FXCollections.observableArrayList(itemService.getAllItems());
            itemTable.setItems(allItems);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to refresh table: " + e.getMessage());
        }
    }
}