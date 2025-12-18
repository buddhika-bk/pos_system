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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import lk.webpoint.dto.CategoryDTO;
import lk.webpoint.service.CategoryService;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CategoryListController implements Initializable {

    public Button addcategorybtn;
    public TableColumn<CategoryDTO, Integer> categoryid;
    public TableColumn<CategoryDTO, String> categoryname;
    public TableColumn<CategoryDTO, Void> categoryaction;
    public TableView<CategoryDTO> categorytabale;

    private final CategoryService categoryService = new CategoryService();
    private final KeyCombination deleteCombination = new KeyCodeCombination(KeyCode.D, KeyCombination.CONTROL_DOWN);

    public void addcategory(ActionEvent actionEvent) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/view/AddCategory.fxml"));
        Stage categoryStage = new Stage();
        categoryStage.setTitle("Add Category");
        categoryStage.setScene(new Scene(root));
        categoryStage.show();

        // Optional: Reload category list after closing AddCategory window
        categoryStage.setOnHiding(event -> {
            try {
                loadCategoryTable();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            // Set button color
            addcategorybtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

            loadCategoryTable();
            setupKeyboardShortcuts();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to load category data").show();
        }
    }

    private void setupKeyboardShortcuts() {
        // Add keyboard event handler to the table
        categorytabale.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (deleteCombination.match(event)) {
                deleteSelectedCategory();
                event.consume();
            }
        });
    }

    private void deleteSelectedCategory() {
        CategoryDTO selectedCategory = categorytabale.getSelectionModel().getSelectedItem();
        if (selectedCategory != null) {
            boolean deleted = categoryService.deleteCategoryById(selectedCategory.getId());
            if (deleted) {
                try {
                    loadCategoryTable(); // refresh table after delete
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new Alert(Alert.AlertType.INFORMATION, "Category deleted!").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Delete failed!").show();
            }
        } else {
            new Alert(Alert.AlertType.WARNING, "Please select a category to delete").show();
        }
    }

    private void loadCategoryTable() throws SQLException, ClassNotFoundException {
        ObservableList<CategoryDTO> list = FXCollections.observableArrayList(categoryService.getAlCategory());

        categoryid.setCellValueFactory(new PropertyValueFactory<>("id"));
        categoryname.setCellValueFactory(new PropertyValueFactory<>("name"));

        categoryaction.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Delete");

            {
                // Set delete button color to red
                deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

                deleteButton.setOnAction(event -> {
                    CategoryDTO category = getTableView().getItems().get(getIndex());
                    boolean deleted = categoryService.deleteCategoryById(category.getId());
                    if (deleted) {
                        try {
                            loadCategoryTable(); // refresh table after delete
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        new Alert(Alert.AlertType.INFORMATION, "Category deleted!").show();
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Delete failed!").show();
                    }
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

        categorytabale.setItems(list);

        // Enable keyboard navigation with arrow keys
        categorytabale.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }
}