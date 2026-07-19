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

public class SupplierUpdateConroller {
    public TextField comname;
    public TextField comemail;
    public TextField supcontact;
    public TextField supnote;
    public Button updatebtn;

    private SupplierDTO supplier;

    public void setSupplierData(SupplierDTO supplier) {
        this.supplier = supplier;
        comname.setText(supplier.getCompanyname());
        comemail.setText(supplier.getEmail());
        supcontact.setText(supplier.getContact());
        supnote.setText(supplier.getNote());
    }

    public void supplierupdateaction(ActionEvent actionEvent) {
        // Collect updated data from fields
        String companyname = comname.getText();
        String email = comemail.getText();
        String contact = supcontact.getText();
        String note = supnote.getText();

        // Update supplier DTO
        supplier.setCompanyname(companyname);
        supplier.setEmail(email);
        supplier.setContact(contact);
        supplier.setNote(note);

        // Call service update method
        SupplierService service = new SupplierService();
        boolean success = service.updateSupplier(supplier);

        if (success) {
            new Alert(Alert.AlertType.INFORMATION, "Supplier updated successfully").show();

            // Navigate back to supplier list page
            try {
                Parent supplierListRoot = FXMLLoader.load(getClass().getResource("/view/SupplierList.fxml"));
                Stage stage = (Stage) updatebtn.getScene().getWindow();
                stage.setScene(new Scene(supplierListRoot));
                stage.setTitle("Supplier List");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }

        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to update supplier").show();
        }
    }
}