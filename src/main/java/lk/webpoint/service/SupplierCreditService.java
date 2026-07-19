package lk.webpoint.service;

import lk.webpoint.dto.SupplierCreditDTO;
import lk.webpoint.entity.SupplierCredit;
import lk.webpoint.repo.SupplierCreditRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierCreditService {
    private final SupplierCreditRepo supplierCreditRepo = new SupplierCreditRepo();

    // Get all supplier credits
    public List<SupplierCreditDTO> getAllSupplierCredits() {
        try {
            List<SupplierCredit> credits = supplierCreditRepo.getAllSupplierCredits();
            return convertToDTOList(credits);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get supplier credit by company name
    public SupplierCreditDTO getSupplierCreditByCompanyName(String companyName) {
        try {
            SupplierCredit credit = supplierCreditRepo.getSupplierCreditByCompanyName(companyName);
            return credit != null ? convertToDTO(credit) : null;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Update payment for supplier
    public boolean updateSupplierPayment(String companyName, double paymentAmount, String paymentMethod) {
        try {
            return supplierCreditRepo.updateSupplierPayment(companyName, paymentAmount, paymentMethod);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Search suppliers by name
    public List<SupplierCreditDTO> searchSuppliersByName(String keyword) {
        try {
            List<SupplierCredit> credits = supplierCreditRepo.searchSuppliersByName(keyword);
            return convertToDTOList(credits);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get total credit balance
    public double getTotalCreditBalance() {
        try {
            return supplierCreditRepo.getTotalCreditBalance();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Conversion methods
    private SupplierCreditDTO convertToDTO(SupplierCredit entity) {
        SupplierCreditDTO dto = new SupplierCreditDTO();
        dto.setSupplierId(entity.getSupplierId());
        dto.setCompanyName(entity.getCompanyName());
        dto.setContact(entity.getContact());
        dto.setLastBillDate(entity.getLastBillDate());
        dto.setAmount(entity.getAmount());
        dto.setPayAmount(entity.getPayAmount());
        dto.setCreditBalance(entity.getCreditBalance());
        dto.setStatus(entity.getStatus());
        dto.setPaymentMethod(entity.getPaymentMethod());
        return dto;
    }

    private List<SupplierCreditDTO> convertToDTOList(List<SupplierCredit> entityList) {
        List<SupplierCreditDTO> dtoList = new ArrayList<>();
        for (SupplierCredit entity : entityList) {
            dtoList.add(convertToDTO(entity));
        }
        return dtoList;
    }
}