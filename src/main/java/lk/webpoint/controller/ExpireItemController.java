package lk.webpoint.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.webpoint.dto.ExpireItemDTO;
import lk.webpoint.service.ExpireItemService;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ExpireItemController implements Initializable {
    @FXML public TableView<ExpireItemDTO> itemTable;
    @FXML public TableColumn<ExpireItemDTO, String> itemcodelist;
    @FXML public TableColumn<ExpireItemDTO, String> namelist;
    @FXML public TableColumn<ExpireItemDTO, Integer> quantitylist;
    @FXML public TableColumn<ExpireItemDTO, Double> costlist;
    @FXML public TableColumn<ExpireItemDTO, String> supplierlist;
    @FXML public TableColumn<ExpireItemDTO, Double> totalcostlist;
    @FXML public TableColumn<ExpireItemDTO, LocalDate> expirelist;
    @FXML public TableColumn<ExpireItemDTO, String> statuslist;
    @FXML public Label userrole;
    @FXML public Label totalItemsLabel;
    @FXML public Label totalCostLabel;
    @FXML public Label nearExpireLabel;
    @FXML public Label alreadyExpiredLabel;
    @FXML public Button refreshBtn;

    private final ExpireItemService expireItemService = new ExpireItemService();
    private ObservableList<ExpireItemDTO> itemList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            System.out.println("Initializing ExpireItemController...");

            // Set up table columns
            setupTableColumns();

            // Load data
            loadExpireItems();

            // Set up refresh button
            if (refreshBtn != null) {
                refreshBtn.setOnAction(event -> {
                    System.out.println("Refresh button clicked");
                    loadExpireItems();
                });
            }

            // Set user role if available
            if (userrole != null) {
                userrole.setText("Shop Owner"); // You can update this dynamically
            }

            System.out.println("ExpireItemController initialized successfully");
        } catch (Exception e) {
            System.err.println("Error initializing ExpireItemController: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Initialization Error",
                    "Failed to initialize the Expire Items window: " + e.getMessage());
        }
    }

    private void setupTableColumns() {
        try {
            System.out.println("Setting up table columns...");

            // Set cell value factories
            if (itemcodelist != null) {
                itemcodelist.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
                itemcodelist.setCellFactory(col -> new TableCell<ExpireItemDTO, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                    }
                });
            }

            if (namelist != null) {
                namelist.setCellValueFactory(new PropertyValueFactory<>("itemName"));
            }

            if (quantitylist != null) {
                quantitylist.setCellValueFactory(new PropertyValueFactory<>("quantity"));
                quantitylist.setCellFactory(col -> new TableCell<ExpireItemDTO, Integer>() {
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item != null ? String.valueOf(item) : "");
                    }
                });
            }

            if (costlist != null) {
                costlist.setCellValueFactory(new PropertyValueFactory<>("buyingCost"));
                costlist.setCellFactory(col -> new TableCell<ExpireItemDTO, Double>() {
                    @Override
                    protected void updateItem(Double item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item != null ? String.format("Rs. %.2f", item) : "");
                    }
                });
            }

            if (supplierlist != null) {
                supplierlist.setCellValueFactory(new PropertyValueFactory<>("supplier"));
            }

            if (totalcostlist != null) {
                totalcostlist.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
                totalcostlist.setCellFactory(col -> new TableCell<ExpireItemDTO, Double>() {
                    @Override
                    protected void updateItem(Double item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item != null ? String.format("Rs. %.2f", item) : "");
                    }
                });
            }

            if (expirelist != null) {
                expirelist.setCellValueFactory(new PropertyValueFactory<>("expireDate"));
                expirelist.setCellFactory(col -> new TableCell<ExpireItemDTO, LocalDate>() {
                    @Override
                    protected void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item != null ? item.toString() : "");
                    }
                });
            }

            if (statuslist != null) {
                statuslist.setCellValueFactory(new PropertyValueFactory<>("status"));
                statuslist.setCellFactory(col -> new TableCell<ExpireItemDTO, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                        if (!empty && item != null) {
                            if ("EXPIRED".equals(item)) {
                                setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                            } else if ("NEAR EXPIRE".equals(item)) {
                                setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                            }
                        }
                    }
                });
            }

            if (itemTable != null) {
                itemTable.setItems(itemList);
            }

            System.out.println("Table columns setup complete");
        } catch (Exception e) {
            System.err.println("Error setting up table columns: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void loadExpireItems() {
        try {
            System.out.println("Loading expire items...");

            if (itemList == null) {
                itemList = FXCollections.observableArrayList();
            }

            itemList.clear();
            ObservableList<ExpireItemDTO> items = expireItemService.getExpireItems();

            System.out.println("Found " + items.size() + " expire items");

            if (items.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "No Expiry Items",
                        "No items are expiring within 5 days or already expired.");
            } else {
                itemList.addAll(items);
                updateStatistics();

                // Debug: Print first few items
                for (int i = 0; i < Math.min(3, items.size()); i++) {
                    ExpireItemDTO dto = items.get(i);
                    System.out.println("Item " + (i+1) + ": " + dto.getItemName() +
                            ", Status: " + dto.getStatus() +
                            ", Expire Date: " + dto.getExpireDate());
                }
            }

            // Refresh table
            if (itemTable != null) {
                itemTable.refresh();
            }

        } catch (Exception e) {
            System.err.println("Error loading expire items: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to load expire items: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            if (totalItemsLabel == null || totalCostLabel == null ||
                    nearExpireLabel == null || alreadyExpiredLabel == null) {
                System.err.println("One or more statistics labels are null!");
                return;
            }

            int totalItems = itemList.size();
            int nearExpireCount = 0;
            int alreadyExpiredCount = 0;
            double totalCost = 0.0;

            for (ExpireItemDTO item : itemList) {
                totalCost += item.getTotalCost();
                String status = item.getStatus();
                if (status != null) {
                    if (status.equals("NEAR EXPIRE")) {
                        nearExpireCount++;
                    } else if (status.equals("EXPIRED")) {
                        alreadyExpiredCount++;
                    }
                }
            }

            totalItemsLabel.setText(" " + totalItems);
            totalCostLabel.setText("" + String.format("%.2f", totalCost));
            nearExpireLabel.setText("" + nearExpireCount);
            alreadyExpiredLabel.setText("" + alreadyExpiredCount);

            System.out.println("Statistics updated: Total=" + totalItems +
                    ", Near Expire=" + nearExpireCount +
                    ", Already Expired=" + alreadyExpiredCount);

        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void refreshAction() {
        loadExpireItems();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        try {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        } catch (Exception e) {
            System.err.println("Error showing alert: " + e.getMessage());
        }
    }
}