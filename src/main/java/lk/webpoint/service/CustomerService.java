package lk.webpoint.service;

import lk.webpoint.dto.CustomerDTO;
import lk.webpoint.entity.Customer;
import lk.webpoint.repo.CreditBillItemRepoImpl;
import lk.webpoint.repo.CreditbillRepoImpl;
import lk.webpoint.repo.CustomerRepo;
import lombok.SneakyThrows;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerService {

    private final CustomerRepo customerRepo = new CustomerRepo();

    public boolean addCustomer(CustomerDTO customer) {
        Customer entity = this.convertCustomerDTOtoCustomer(customer);
        try {
            boolean issave =  customerRepo.saveCustomer(entity);
            return issave;
        } catch (SQLException |ClassNotFoundException e) {
            return false;
        }

    }

    public List<CustomerDTO> getAllCustomers() throws SQLException, ClassNotFoundException {
        List<Customer> customers = customerRepo.findAll(); // assume this exists
        List<CustomerDTO> dtos = new ArrayList<>();
        for (Customer c : customers) {
            dtos.add(new CustomerDTO(c.getId(), c.getName(), c.getAddress(), c.getNic(), c.getContact()));
        }
        return dtos;
    }

    public boolean deleteCustomerById(int id) {
        try {
            return customerRepo.deleteById(id);
        } catch (Exception e) {
            return false;
        }
    }

    public Customer convertCustomerDTOtoCustomer(CustomerDTO customerDTO) {
        Customer customer = new Customer();
        customer.setId(customerDTO.getId()); // Add this if ID is needed
        customer.setName(customerDTO.getName());
        customer.setAddress(customerDTO.getAddress());
        customer.setNic(customerDTO.getNic());
        customer.setContact(customerDTO.getContact());
        return customer;
    }

    public boolean updateCustomer(CustomerDTO customerDTO) {
        Customer customer = convertCustomerDTOtoCustomer(customerDTO);
        try {
            return new CustomerRepo().updateCustomer(customer);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @SneakyThrows
    public List<CustomerDTO> searchCustomersByNic(String nic) {
        List<CustomerDTO> filteredList = new ArrayList<>();
        for (CustomerDTO customer : getAllCustomers()) {
            if (customer.getNic().toLowerCase().contains(nic.toLowerCase())) {
                filteredList.add(customer);
            }
        }
        return filteredList;
    }

    // NEW METHOD: Get customer by name
    @SneakyThrows
    public CustomerDTO getCustomerByName(String name) {
        List<CustomerDTO> allCustomers = getAllCustomers();
        for (CustomerDTO customer : allCustomers) {
            if (customer.getName().equalsIgnoreCase(name)) {
                return customer;
            }
        }
        return null;
    }

    // NEW METHOD: Get customer ID by name
    @SneakyThrows
    public int getCustomerIdByName(String name) {
        CustomerDTO customer = getCustomerByName(name);
        return customer != null ? customer.getId() : -1;
    }
}