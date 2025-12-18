package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lk.webpoint.dto.CustomerDTO;
import lk.webpoint.service.CustomerService;

import java.io.IOException;

public class CustomerUpdateConroller {
    public TextField cusupname;
    public TextField cusupnic;
    public TextField cusupcontact;
    public TextField cusupaddress;
    public Button updatebtn;

    private CustomerDTO customer;  // Store current customer

    public void setCustomerData(CustomerDTO customer) {
        this.customer = customer;
        cusupname.setText(customer.getName());
        cusupnic.setText(customer.getNic());
        cusupcontact.setText(customer.getContact());
        cusupaddress.setText(customer.getAddress());
    }

    public void cutomerupdateaction(ActionEvent actionEvent) {
        // Collect updated data from fields
        String name = cusupname.getText();
        String nic = cusupnic.getText();
        String contact = cusupcontact.getText();
        String address = cusupaddress.getText();

        // Update customer DTO
        customer.setName(name);
        customer.setNic(nic);
        customer.setContact(contact);
        customer.setAddress(address);

        // Call service update method (you need to implement this)
        CustomerService service = new CustomerService();
        boolean success = service.updateCustomer(customer);

        if (success) {
            new Alert(Alert.AlertType.INFORMATION, "Customer updated successfully").show();

            // Navigate back to customer list page
            try {
                Parent customerListRoot = FXMLLoader.load(getClass().getResource("/view/CustomerList.fxml"));
                Stage stage = (Stage) updatebtn.getScene().getWindow();
                stage.setScene(new Scene(customerListRoot));
                stage.setTitle("Customer List");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }

        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to update customer").show();
        }
    }
}
