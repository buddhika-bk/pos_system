package lk.webpoint.service;

import lk.webpoint.dto.SupplierDTO;
import lk.webpoint.entity.Supplier;
import lk.webpoint.repo.SupplierRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierService {
    private final SupplierRepo supplierRepo = new SupplierRepo();

    public boolean addSupplier(SupplierDTO supplierDTO) {
        Supplier entity = convertSupplierDTOtoSupplier(supplierDTO);
        try {
            return supplierRepo.saveSupplier(entity);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SupplierDTO> getAllSuppliers() throws SQLException, ClassNotFoundException {
        List<Supplier> suppliers = supplierRepo.findAll();
        List<SupplierDTO> dtos = new ArrayList<>();

        for (Supplier s : suppliers) {
            dtos.add(new SupplierDTO(
                    s.getId(),
                    s.getCompanyname(),
                    s.getContact(),
                    s.getEmail(),
                    s.getNote()
            ));
        }
        return dtos;
    }

    public boolean deleteSupplierById(int id) {
        try {
            return supplierRepo.deleteById(id);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateSupplier(SupplierDTO supplierDTO) {
        Supplier supplier = convertSupplierDTOtoSupplier(supplierDTO);
        try {
            return supplierRepo.updateSupplier(supplier);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public SupplierDTO getSupplierById(int id) {
        try {
            Supplier supplier = supplierRepo.findById(id);
            if (supplier != null) {
                return new SupplierDTO(
                        supplier.getId(),
                        supplier.getCompanyname(),
                        supplier.getContact(),
                        supplier.getEmail(),
                        supplier.getNote()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<SupplierDTO> searchSuppliersByName(String keyword) {
        try {
            List<Supplier> suppliers = supplierRepo.searchByCompanyName(keyword);
            List<SupplierDTO> dtos = new ArrayList<>();

            for (Supplier s : suppliers) {
                dtos.add(new SupplierDTO(
                        s.getId(),
                        s.getCompanyname(),
                        s.getContact(),
                        s.getEmail(),
                        s.getNote()
                ));
            }
            return dtos;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private Supplier convertSupplierDTOtoSupplier(SupplierDTO dto) {
        return new Supplier(
                dto.getId(),
                dto.getCompanyname(),
                dto.getContact(),
                dto.getEmail(),
                dto.getNote()
        );
    }
}