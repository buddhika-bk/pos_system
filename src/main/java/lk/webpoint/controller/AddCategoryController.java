package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import lk.webpoint.dto.CategoryDTO;
import lk.webpoint.service.CategoryService;


public class AddCategoryController {
    public TextField categorytext;
    public Button addbtn;

    private final CategoryService categoryService = new CategoryService();


    public CategoryDTO collectData(){
        String name = categorytext.getText();
        // Use 0 as default ID (for new category)
        return new CategoryDTO(0, name);
    }

    public void addaction(ActionEvent actionEvent) {
        CategoryDTO categoryDTO = collectData();

        // Basic field validation
        if (categoryDTO.getName().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields").show();
            return;
        }

        boolean isCustomersave = categoryService.addCategory(categoryDTO);
        if(isCustomersave){
            new Alert(Alert.AlertType.INFORMATION,"Category Added Successfully").show();

            clearFields();
        }else{
            new Alert(Alert.AlertType.ERROR,"Something went wrong").show();
        }
    }

    // Optional clear method
    private void clearFields() {
        categorytext.clear();

    }

}
