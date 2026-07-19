package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lk.webpoint.dto.SupplierDTO;
import lk.webpoint.service.SupplierService;

import java.io.IOException;

public class SupplierAdd {
    public TextField txtname;
    public TextField txtemail;
    public Button registerbtn;
    public Button supplierlistbtn;
    public TextField txtcontact;
    public TextField txtnote;

    private final SupplierService supplierService = new SupplierService();

    public void supplierlist(ActionEvent actionEvent) throws IOException {
        Parent supplierListRoot = FXMLLoader.load(getClass().getResource("/view/SupplierList.fxml"));
        Stage stage = (Stage) supplierlistbtn.getScene().getWindow();
        stage.setScene(new Scene(supplierListRoot));
        stage.setTitle("Supplier List");
        stage.show();
    }

    public SupplierDTO collectData() {
        String companyname = txtname.getText();
        String email = txtemail.getText();
        String contact = txtcontact.getText();
        String note = txtnote.getText();

        return new SupplierDTO(0, companyname, contact, email, note);
    }

    public void regiteraction(ActionEvent actionEvent) {
        SupplierDTO supplierDTO = collectData();

        // Basic field validation
        if (supplierDTO.getCompanyname().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Company name is required").show();
            return;
        }

        boolean isSupplierSaved = supplierService.addSupplier(supplierDTO);
        if (isSupplierSaved) {
            new Alert(Alert.AlertType.INFORMATION, "Supplier Added Successfully").show();
            clearFields();
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to add supplier").show();
        }
    }

    private void clearFields() {
        txtname.clear();
        txtemail.clear();
        txtcontact.clear();
        txtnote.clear();
    }
}