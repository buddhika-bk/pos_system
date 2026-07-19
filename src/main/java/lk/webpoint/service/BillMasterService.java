// File name: BillMasterService.java
package lk.webpoint.service;

import lk.webpoint.dto.BillMasterDTO;
import lk.webpoint.entity.BillMaster;
import lk.webpoint.repo.BillMasterRepo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BillMasterService {
    private final BillMasterRepo billMasterRepo = new BillMasterRepo();

    public boolean saveBillMaster(BillMasterDTO billMasterDTO) {
        try {
            BillMaster billMaster = new BillMaster(
                    billMasterDTO.getBillId(),
                    billMasterDTO.getBillDate() != null ? billMasterDTO.getBillDate() : LocalDate.now(),
                    billMasterDTO.getBillTime() != null ? billMasterDTO.getBillTime() : LocalTime.now(),
                    billMasterDTO.getCustomerName() != null ? billMasterDTO.getCustomerName() : "",
                    billMasterDTO.getUserName() != null ? billMasterDTO.getUserName() : "",
                    billMasterDTO.getItemQuantity(),
                    billMasterDTO.getTotalPrice(),
                    billMasterDTO.getDiscountPrice(),
                    billMasterDTO.getExchange(),
                    billMasterDTO.getNetPrice(),
                    billMasterDTO.getPaymentMethod() != null ? billMasterDTO.getPaymentMethod() : "",
                    billMasterDTO.getCardAmount(),
                    billMasterDTO.getCashBalance()
            );

            return billMasterRepo.saveBillMaster(billMaster);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<BillMasterDTO> getAllBillMasters() {
        try {
            List<BillMaster> billMasters = billMasterRepo.getAllBillMasters();
            List<BillMasterDTO> billMasterDTOs = new ArrayList<>();

            for (BillMaster billMaster : billMasters) {
                BillMasterDTO dto = new BillMasterDTO(
                        billMaster.getBillId(),
                        billMaster.getBillDate(),
                        billMaster.getBillTime(),
                        billMaster.getCustomerName(),
                        billMaster.getUserName(),
                        billMaster.getItemQuantity(),
                        billMaster.getTotalPrice(),
                        billMaster.getDiscountPrice(),
                        billMaster.getExchange(),
                        billMaster.getNetPrice(),
                        billMaster.getPaymentMethod(),
                        billMaster.getCardAmount(),
                        billMaster.getCashBalance()
                );
                billMasterDTOs.add(dto);
            }
            return billMasterDTOs;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public BillMasterDTO getBillMasterById(String billId) {
        try {
            BillMaster billMaster = billMasterRepo.getBillMasterById(billId);
            if (billMaster != null) {
                return new BillMasterDTO(
                        billMaster.getBillId(),
                        billMaster.getBillDate(),
                        billMaster.getBillTime(),
                        billMaster.getCustomerName(),
                        billMaster.getUserName(),
                        billMaster.getItemQuantity(),
                        billMaster.getTotalPrice(),
                        billMaster.getDiscountPrice(),
                        billMaster.getExchange(),
                        billMaster.getNetPrice(),
                        billMaster.getPaymentMethod(),
                        billMaster.getCardAmount(),
                        billMaster.getCashBalance()
                );
            }
            return null;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get total income by date range
    public double getTotalIncomeByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            return billMasterRepo.getTotalIncomeByDateRange(fromDate, toDate);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Get income by payment method
    public double getIncomeByPaymentMethod(String paymentMethod, LocalDate fromDate, LocalDate toDate) {
        try {
            return billMasterRepo.getIncomeByPaymentMethod(paymentMethod, fromDate, toDate);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Get all payment methods with amounts
    public java.util.Map<String, Double> getPaymentMethodBreakdown(LocalDate fromDate, LocalDate toDate) {
        try {
            return billMasterRepo.getPaymentMethodBreakdown(fromDate, toDate);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new java.util.HashMap<>();
        }
    }
}