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
                    billMasterDTO.getBillDate(),
                    billMasterDTO.getBillTime(),
                    billMasterDTO.getCustomerName(),
                    billMasterDTO.getUserName(),
                    billMasterDTO.getItemQuantity(),
                    billMasterDTO.getTotalPrice(),
                    billMasterDTO.getDiscountPrice(),
                    billMasterDTO.getExchange(),
                    billMasterDTO.getNetPrice(),
                    billMasterDTO.getPaymentMethod(),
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
}