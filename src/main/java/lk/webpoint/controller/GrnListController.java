package lk.webpoint.controller;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.util.SinhalaTransliterator;
import lk.webpoint.util.UserSession;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class GrnListController implements Initializable {

    public TextField itemname;
    public Button serachbtn;
    public TextField itemnamesinhala;
    public Label userrole;
    public Label username;
    public Button notifibtn;
    public Button refreshBtn;
    public CheckBox alertbox;  // Alert box checkbox

    @FXML private Button addgrnbtn;
    @FXML private TableView<GrnDTO> grntable;
    @FXML private TableColumn<GrnDTO, Integer> grnidlist;
    @FXML private TableColumn<GrnDTO, String> itemcodelist;
    @FXML private TableColumn<GrnDTO, String> batchnolist;
    @FXML private TableColumn<GrnDTO, String> itemnamelist;
    @FXML private TableColumn<GrnDTO, String> supplierlist;
    @FXML private TableColumn<GrnDTO, String> billnolist;
    @FXML private TableColumn<GrnDTO, Integer> quantitylist;
    @FXML private TableColumn<GrnDTO, Double> buycostlist;
    @FXML private TableColumn<GrnDTO, Double> buydiscountlist;
    @FXML private TableColumn<GrnDTO, Double> labelpricelist;
    @FXML private TableColumn<GrnDTO, Double> netpricelist;
    @FXML private TableColumn<GrnDTO, Double> totalpricelist;
    @FXML private TableColumn<GrnDTO, Void> updateaction;
    @FXML private TableColumn<GrnDTO, Void> deleteaction;

    private final GrnService grnService = new GrnService();
    private ObservableList<GrnDTO> allGrns = FXCollections.observableArrayList();
    private String currentUserRole;
    private String currentUsername;

    // Flag to track if low stock alerts should be shown
    private boolean showLowStockAlerts = false;

    // Timeline for periodic low stock checks
    private Timeline lowStockCheckTimeline;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Get current user role and username from UserSession
            currentUserRole = UserSession.getCurrentUserRole();
            currentUsername = UserSession.getCurrentUsername();

            System.out.println("GrnListController - Current user: " + currentUsername + ", Role: " + currentUserRole);

            configureTable();
            loadGrnData();
            setupActionButtons();
            setupKeyboardNavigation();
            setupSearchFunctionality();
            setupSinhalaTransliteration();
            setupRoleBasedAccess();
            setupAlertBoxListener();

            // Set username and role labels
            updateUserLabels();

            // Initialize low stock check timeline (but don't start it)
            initializeLowStockCheck();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupRoleBasedAccess() {
        // Check if user should have restricted access (Cashier role)
        boolean isCashier = "Cashier".equals(currentUserRole);
        System.out.println("Is Cashier user: " + isCashier);

        // Hide action columns for Cashier users
        if (updateaction != null) {
            updateaction.setVisible(!isCashier);
        }
        if (deleteaction != null) {
            deleteaction.setVisible(!isCashier);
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

    private void setupKeyboardNavigation() {
        // Add keyboard event handler to the table
        grntable.setOnKeyPressed(this::handleTableKeyPress);

        // Ensure the table is focusable and request focus
        grntable.setFocusTraversable(true);

        // Select the first item when table is loaded
        Platform.runLater(() -> {
            grntable.requestFocus();
            if (!grntable.getItems().isEmpty()) {
                grntable.getSelectionModel().selectFirst();
            }
        });
    }

    private void handleTableKeyPress(KeyEvent event) {
        if (grntable.getItems().isEmpty()) {
            return; // No items to navigate
        }

        KeyCode code = event.getCode();
        int selectedIndex = grntable.getSelectionModel().getSelectedIndex();
        int itemCount = grntable.getItems().size();

        // Consume the event first to prevent default behavior
        event.consume();

        switch (code) {
            case UP:
                if (selectedIndex > 0) {
                    grntable.getSelectionModel().select(selectedIndex - 1);
                    grntable.scrollTo(selectedIndex - 1);
                } else if (selectedIndex == -1 && itemCount > 0) {
                    // If no selection, select the last item
                    grntable.getSelectionModel().selectLast();
                    grntable.scrollTo(itemCount - 1);
                }
                break;

            case DOWN:
                if (selectedIndex < itemCount - 1) {
                    grntable.getSelectionModel().select(selectedIndex + 1);
                    grntable.scrollTo(selectedIndex + 1);
                } else if (selectedIndex == -1 && itemCount > 0) {
                    // If no selection, select the first item
                    grntable.getSelectionModel().selectFirst();
                    grntable.scrollTo(0);
                }
                break;

            case HOME:
                if (itemCount > 0) {
                    grntable.getSelectionModel().selectFirst();
                    grntable.scrollTo(0);
                }
                break;

            case END:
                if (itemCount > 0) {
                    grntable.getSelectionModel().selectLast();
                    grntable.scrollTo(itemCount - 1);
                }
                break;

            case PAGE_UP:
                if (itemCount > 0) {
                    int newIndex = Math.max(0, selectedIndex - 10);
                    grntable.getSelectionModel().select(newIndex);
                    grntable.scrollTo(newIndex);
                }
                break;

            case PAGE_DOWN:
                if (itemCount > 0) {
                    int newIndex = Math.min(itemCount - 1, selectedIndex + 10);
                    grntable.getSelectionModel().select(newIndex);
                    grntable.scrollTo(newIndex);
                }
                break;

            default:
                // Don't consume other keys to allow default behavior
                event.consume();
                break;
        }

        // Handle Ctrl+U for update and Ctrl+D for delete
        if (event.isControlDown()) {
            int currentIndex = grntable.getSelectionModel().getSelectedIndex();
            if (currentIndex >= 0) {
                GrnDTO selectedGrn = grntable.getSelectionModel().getSelectedItem();
                if (code == KeyCode.U) {
                    openUpdatePage(selectedGrn);
                } else if (code == KeyCode.D) {
                    deleteGrn(selectedGrn.getId());
                }
            }
        }
    }

    // Setup alert box listener
    private void setupAlertBoxListener() {
        alertbox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            showLowStockAlerts = newValue;

            if (newValue) {
                // Start checking for low stock when checkbox is selected
                startLowStockCheck();
                // Check immediately
                checkForLowStock(allGrns);
            } else {
                // Stop checking when checkbox is deselected
                stopLowStockCheck();
            }
        });
    }

    // Initialize low stock check timeline
    private void initializeLowStockCheck() {
        lowStockCheckTimeline = new Timeline(
                new KeyFrame(Duration.minutes(30), event -> {
                    if (showLowStockAlerts) {
                        try {
                            List<GrnDTO> list = grnService.getAllGrns();
                            checkForLowStock(list);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                })
        );
        lowStockCheckTimeline.setCycleCount(Animation.INDEFINITE);
        // Don't start automatically - will be started when checkbox is selected
    }

    // Start low stock check
    private void startLowStockCheck() {
        if (lowStockCheckTimeline != null && lowStockCheckTimeline.getStatus() != Animation.Status.RUNNING) {
            lowStockCheckTimeline.play();
            System.out.println("Low stock check started");
        }
    }

    // Stop low stock check
    private void stopLowStockCheck() {
        if (lowStockCheckTimeline != null) {
            lowStockCheckTimeline.stop();
            System.out.println("Low stock check stopped");
        }
    }

    // Add this method to set up Sinhala transliteration
    private void setupSinhalaTransliteration() {
        itemnamesinhala.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                String sinhalaText = SinhalaTransliterator.transliterate(newValue);
                itemname.setText(sinhalaText);
            } else {
                itemname.clear();
            }
        });
    }

    private void setupSearchFunctionality() {
        // Real-time search as user types
        itemname.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                // If search field is empty, show all GRNs
                grntable.setItems(allGrns);
            } else {
                // Filter GRNs based on the entered text
                filterGrnsByItemName(newValue.trim());
            }
        });
    }

    private void filterGrnsByItemName(String searchText) {
        try {
            ObservableList<GrnDTO> filteredGrns = FXCollections.observableArrayList(
                    grnService.getGrnsByItemName(searchText)
            );
            grntable.setItems(filteredGrns);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to filter GRNs: " + e.getMessage());
        }
    }

    private void configureTable() {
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

        quantitylist.setCellFactory(column -> new TableCell<GrnDTO, Integer>() {
            @Override
            protected void updateItem(Integer quantity, boolean empty) {
                super.updateItem(quantity, empty);

                if (empty || quantity == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(quantity.toString());

                    if (quantity < 10) {
                        setStyle("-fx-background-color: #ffcccc; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    private void setupActionButtons() {
        updateaction.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Update");

            {
                btn.getStyleClass().add("update-btn");
                btn.setStyle("-fx-cursor: hand; -fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8;");
                btn.setOnAction(event -> {
                    GrnDTO dto = getTableView().getItems().get(getIndex());
                    openUpdatePage(dto);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        //Delete Button Column
        deleteaction.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                btn.getStyleClass().add("delete-btn");
                btn.setStyle("-fx-cursor: hand; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8;");
                btn.setOnAction(event -> {
                    GrnDTO dto = getTableView().getItems().get(getIndex());
                    deleteGrn(dto.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void loadGrnData() {
        try {
            List<GrnDTO> list = grnService.getAllGrns();
            allGrns = FXCollections.observableArrayList(list);
            grntable.setItems(allGrns);
            grntable.refresh(); // Force table refresh

            // Check for low stock only if alert box is selected
            if (showLowStockAlerts) {
                checkForLowStock(list);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to load GRN data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteGrn(int id) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete Grn" + "?",
                ButtonType.YES, ButtonType.NO);

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    if (grnService.deleteGrnById(id)) {
                        new Alert(Alert.AlertType.INFORMATION, "GRN deleted successfully").show();
                        Platform.runLater(() -> loadGrnData()); // Ensure UI update
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Failed to delete GRN").show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "Error deleting GRN: " + e.getMessage()).show();
                }
            }
        });
    }

    private void openUpdatePage(GrnDTO dto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GrnUpdate.fxml"));

            // Print debug info
            System.out.println("Loading FXML from: " + getClass().getResource("/view/GrnUpdate.fxml"));

            Parent root = loader.load();
            GrnUpdateController controller = loader.getController();

            // Verify controller and data
            if (controller == null) {
                throw new RuntimeException("Controller is null - check FXML file");
            }

            controller.setGrnData(dto);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Update GRN");
            stage.setOnHiding(e -> loadGrnData());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("FXML Loading Error", "Failed to load update form: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Unexpected error: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void addgrn(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GrnAdd.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Add GRN");
            stage.setOnHiding(e -> loadGrnData()); // Refresh table after closing add window
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error opening Add GRN page").show();
        }
    }

    @FXML
    public void refreshData(ActionEvent event) {
        loadGrnData();
    }

    private void checkForLowStock(List<GrnDTO> grnList) {
        // Only show alerts if the checkbox is selected
        if (!showLowStockAlerts) {
            return;
        }

        Platform.runLater(() -> {
            for (GrnDTO grn : grnList) {
                if (grn.getQuantity() < 10) {
                    showLowStockAlert(grn);
                }
            }
        });
    }

    private void showLowStockAlert(GrnDTO grn) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Low Stock Warning");
        alert.setHeaderText("Low Stock Alert");
        alert.setContentText(String.format(
                "Item %s (%s) is running low! Current stock: %d",
                grn.getItemCode(),
                grn.getItemName(),
                grn.getQuantity()
        ));
        alert.show();
    }

    public void searchaction(ActionEvent actionEvent) {
        String searchName = itemname.getText().trim();

        if (searchName.isEmpty()) {
            // If search field is empty, show all GRNs
            grntable.setItems(allGrns);
            showAlert("Search Error", "Please enter an item name to search");
            return;
        }

        try {
            // Search for exact or similar matches
            ObservableList<GrnDTO> searchResults = FXCollections.observableArrayList(
                    grnService.getGrnsByExactItemName(searchName)
            );

            if (searchResults.isEmpty()) {
                showAlert("Search Result", "No GRNs found with item name: " + searchName);
                // Fall back to partial search if exact match not found
                searchResults = FXCollections.observableArrayList(
                        grnService.getGrnsByItemName(searchName)
                );

                if (searchResults.isEmpty()) {
                    showAlert("Search Result", "No GRNs found matching: " + searchName);
                } else {
                    grntable.setItems(searchResults);
                    showInfoAlert("Found " + searchResults.size() + " GRN(s) containing: " + searchName);
                }
            } else {
                grntable.setItems(searchResults);
                showInfoAlert("Found " + searchResults.size() + " GRN(s) with exact name: " + searchName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to search GRNs: " + e.getMessage());
        }
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Search Result");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Method to refresh the table (useful after updates)
    public void refreshTable() {
        try {
            allGrns = FXCollections.observableArrayList(grnService.getAllGrns());
            grntable.setItems(allGrns);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to refresh table: " + e.getMessage());
        }
    }

    public void setUserData(String username, String userRole) {
        this.currentUsername = username;
        this.currentUserRole = userRole;

        // Update the UI labels
        updateUserLabels();

        // Setup role-based access after setting user data
        setupRoleBasedAccess();
    }

    private void loadNewWindow(String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public void notifxicationaction(ActionEvent actionEvent) throws IOException {
        if (notifibtn.isDisabled()) {
            return;
        }
        loadNewWindow("/view/ExpireItem.fxml", "Expire Item List");
    }
}