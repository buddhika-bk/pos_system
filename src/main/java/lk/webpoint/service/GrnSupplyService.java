package lk.webpoint.service;

import lk.webpoint.dto.GrnSupplyDTO;
import lk.webpoint.entity.GrnSupply;
import lk.webpoint.repo.GrnSupplyRepo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnSupplyService {

    private final GrnSupplyRepo grnSupplyRepo = new GrnSupplyRepo();

    public boolean saveGrnSupply(GrnSupplyDTO grnSupplyDTO) {
        GrnSupply grnSupply = convertToEntity(grnSupplyDTO);
        try {
            return grnSupplyRepo.saveGrnSupply(grnSupply);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateGrnSupply(GrnSupplyDTO grnSupplyDTO) {
        GrnSupply grnSupply = convertToEntity(grnSupplyDTO);
        try {
            return grnSupplyRepo.updateGrnSupply(grnSupply);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGrnSupply(String billRefNo) {
        try {
            return grnSupplyRepo.deleteGrnSupply(billRefNo);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public GrnSupplyDTO getGrnSupplyByBillRefNo(String billRefNo) {
        try {
            GrnSupply grnSupply = grnSupplyRepo.findGrnSupplyByBillRefNo(billRefNo);
            return grnSupply != null ? convertToDTO(grnSupply) : null;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<GrnSupplyDTO> getAllGrnSupplies() {
        try {
            List<GrnSupply> grnSupplyList = grnSupplyRepo.findAll();
            return convertToDTOList(grnSupplyList);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<GrnSupplyDTO> getGrnSuppliesBySupplier(String supplierName) {
        try {
            List<GrnSupply> grnSupplyList = grnSupplyRepo.searchBySupplierName(supplierName);
            return convertToDTOList(grnSupplyList);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<GrnSupplyDTO> getGrnSuppliesByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            List<GrnSupply> grnSupplyList = grnSupplyRepo.findByDateRange(fromDate, toDate);
            return convertToDTOList(grnSupplyList);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean isBillRefNoExists(String billRefNo) {
        try {
            return grnSupplyRepo.isBillRefNoExists(billRefNo);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Additional methods for payment method filtering
    public List<GrnSupplyDTO> getGrnSuppliesByPaymentMethod(String paymentMethod) {
        try {
            List<GrnSupply> grnSupplyList = grnSupplyRepo.findByPaymentMethod(paymentMethod);
            return convertToDTOList(grnSupplyList);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Method to get total cost by supplier
    public double getTotalCostBySupplier(String supplierName) {
        try {
            return grnSupplyRepo.getTotalCostBySupplier(supplierName);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Method to get total cost by date range
    public double getTotalCostByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            return grnSupplyRepo.getTotalCostByDateRange(fromDate, toDate);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Method to get total items by supplier
    public int getTotalItemsBySupplier(String supplierName) {
        try {
            return grnSupplyRepo.getTotalItemsBySupplier(supplierName);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Method to get summary statistics
    public Object[] getSummaryStatistics() {
        try {
            return grnSupplyRepo.getSummaryStatistics();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new Object[] {0, 0, 0.0, 0.0, 0.0};
        }
    }

    // Method to get monthly summary
    public List<Object[]> getMonthlySummary(int year) {
        try {
            return grnSupplyRepo.getMonthlySummary(year);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get GrnSupply by ID
    public GrnSupplyDTO getGrnSupplyById(int id) {
        try {
            GrnSupply grnSupply = grnSupplyRepo.findById(id);
            return grnSupply != null ? convertToDTO(grnSupply) : null;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Delete GrnSupply by ID
    public boolean deleteGrnSupplyById(int id) {
        try {
            return grnSupplyRepo.deleteById(id);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Conversion methods
    private GrnSupply convertToEntity(GrnSupplyDTO dto) {
        GrnSupply entity = new GrnSupply();
        entity.setGrnsupplyId(dto.getGrnsupplyId());
        entity.setSupplierName(dto.getSupplierName());
        entity.setBillRefNo(dto.getBillRefNo());
        entity.setGrnDate(dto.getGrnDate());
        entity.setPaymentMethod(dto.getPaymentMethod());
        entity.setCashAmount(dto.getCashAmount());
        entity.setCardAmount(dto.getCardAmount());
        entity.setTotalItems(dto.getTotalItems());
        entity.setTotalCost(dto.getTotalCost());
        return entity;
    }

    private GrnSupplyDTO convertToDTO(GrnSupply entity) {
        return new GrnSupplyDTO(
                entity.getGrnsupplyId(),
                entity.getSupplierName(),
                entity.getBillRefNo(),
                entity.getGrnDate(),
                entity.getPaymentMethod(),
                entity.getCashAmount(),
                entity.getCardAmount(),
                entity.getTotalItems(),
                entity.getTotalCost()
        );
    }

    private List<GrnSupplyDTO> convertToDTOList(List<GrnSupply> entityList) {
        List<GrnSupplyDTO> dtoList = new ArrayList<>();
        for (GrnSupply entity : entityList) {
            dtoList.add(convertToDTO(entity));
        }
        return dtoList;
    }
}