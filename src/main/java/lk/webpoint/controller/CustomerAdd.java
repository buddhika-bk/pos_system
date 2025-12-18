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

public class CustomerAdd {
    public Button customerlistbtn;
    public TextField txtname;
    public TextField txtnic;
    public TextField txtcontact;
    public TextField txtaddress;
    public Button registerbtn;

    private final CustomerService customerService = new CustomerService();

    public void customerlist(ActionEvent actionEvent) throws IOException {
        // Load Dashboard FXML
        Parent customeralistRoot = FXMLLoader.load(getClass().getResource("/view/CustomerList.fxml"));

        // Get current stage from button
        Stage stage = (Stage) customerlistbtn.getScene().getWindow();

        // Set new scene
        Scene scene = new Scene(customeralistRoot);
        stage.setScene(scene);
        stage.setTitle("Customer List");
        stage.show();
    }

    public CustomerDTO collectData(){
        String name = txtname.getText();
        String nic = txtnic.getText();
        String contact = txtcontact.getText();
        String address = txtaddress.getText();

        // Use 0 as default ID (for new customer)
        return new CustomerDTO(0, name, address, nic, contact);
    }


    public void regiteraction(ActionEvent actionEvent) {
        CustomerDTO customerDTO = collectData();

        // Basic field validation
        if (customerDTO.getName().isEmpty() || customerDTO.getNic().isEmpty() ||
                customerDTO.getContact().isEmpty() || customerDTO.getAddress().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please fill in all fields").show();
            return;
        }

        boolean isCustomersave = customerService.addCustomer(customerDTO);
        if(isCustomersave){
            new Alert(Alert.AlertType.INFORMATION,"Customer Added Successfully").show();
            clearFields();
        }else{
            new Alert(Alert.AlertType.ERROR,"Something went wrong").show();
        }
    }

    // Optional clear method
    private void clearFields() {
        txtname.clear();
        txtnic.clear();
        txtcontact.clear();
        txtaddress.clear();
    }

}
