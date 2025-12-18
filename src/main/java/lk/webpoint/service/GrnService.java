package lk.webpoint.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.entity.Grn;
import lk.webpoint.repo.GrnRepo;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnService {
    private final GrnRepo grnRepo = new GrnRepo();

    public boolean addGrn(GrnDTO dto) {
        try {
            Grn grn = mapToEntity(dto);
            return grnRepo.saveGrn(grn);
        } catch (Exception e) {
            showAlert("Error saving GRN: " + e.getMessage());
            return false;
        }
    }

    public List<GrnDTO> getAllGrns() {
        try {
            List<Grn> list = grnRepo.getAllGrns();
            List<GrnDTO> dtos = new ArrayList<>();
            for (Grn g : list) dtos.add(mapToDTO(g));
            return dtos;
        } catch (Exception e) {
            showAlert("Failed to load GRN list: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean updateGrn(GrnDTO dto) {
        try {
            // First get the current GRN to verify it exists
            Grn existingGrn = grnRepo.getGrnById(dto.getId());
            if (existingGrn == null) {
                showAlert("Error: GRN not found with ID: " + dto.getId());
                return false;
            }

            // Update the GRN
            return grnRepo.updateGrn(mapToEntity(dto));
        } catch (Exception e) {
            showAlert("Error updating GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGrnById(int id) {
        try {
            return grnRepo.deleteGrn(id);
        } catch (Exception e) {
            showAlert("Error deleting GRN: " + e.getMessage());
            return false;
        }
    }

    public GrnDTO getGrnById(int id) throws SQLException, ClassNotFoundException {
        Grn grn = grnRepo.getGrnById(id);
        return grn != null ? mapToDTO(grn) : null;
    }

    private Grn mapToEntity(GrnDTO dto) {
        return new Grn(
                dto.getId(),
                dto.getItemCode(),
                dto.getItemName(),
                dto.getSupplier(),
                dto.getBillRefNo(),
                dto.getQuantity(),
                dto.getNetPrice(),
                dto.getBuyingCost(),
                dto.getBuyDiscount(),
                dto.getTotalCost(),
                dto.getLabelPrice(),
                dto.getDiscountPrice(),
                dto.getWholePrice(),
                dto.getBatchNo(),
                dto.getGrnDate(),
                dto.getBarcode(),// Add the date parameter
                dto.getExpireDate()
        );
    }

    private GrnDTO mapToDTO(Grn grn) {
        return new GrnDTO(
                grn.getId(),
                grn.getItemCode(),
                grn.getItemName(),
                grn.getSupplier(),
                grn.getBillRefNo(),
                grn.getQuantity(),
                grn.getNetPrice(),
                grn.getBuyingCost(),
                grn.getBuyDiscount(),
                grn.getTotalCost(),
                grn.getLabelPrice(),
                grn.getDiscountPrice(),
                grn.getWholePrice(),
                grn.getBatchNo(),
                grn.getGrnDate() ,
                grn.getBarcode(),// Add the date parameter
                grn.getExpireDate()
        );
    }

    private void showAlert(String msg) {
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, msg).show());
    }

    public GrnDTO getGrnByItemCode(String itemCode) throws SQLException, ClassNotFoundException {
        try {
            Grn grn = grnRepo.getGrnByItemCode(itemCode);
            if (grn != null) {
                return mapToDTO(grn);
            }
            return null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item code: " + e.getMessage());
            throw e;
        }
    }

    public GrnDTO getGrnByItemName(String itemName) throws SQLException, ClassNotFoundException {
        try {
            Grn grn = grnRepo.getGrnByItemName(itemName);
            if (grn != null) {
                return mapToDTO(grn);
            }
            return null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item name: " + e.getMessage());
            throw e;
        }
    }

    public GrnDTO getGrnByItemCodeForUpdate(String itemCode, Connection connection)
            throws SQLException, ClassNotFoundException {
        try {
            Grn grn = grnRepo.getGrnByItemCodeForUpdate(itemCode, connection);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item code: " + e.getMessage());
            throw e;
        }
    }

    public boolean updateGrn(GrnDTO dto, Connection connection) {
        try {
            // Use the new method that only updates quantity
            return grnRepo.updateGrnQuantityOnly(mapToEntity(dto), connection);
        } catch (Exception e) {
            showAlert("Error updating GRN quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateGrnFull(GrnDTO dto, Connection connection) {
        try {
            // Use the method that updates all fields
            return grnRepo.updateGrnFull(mapToEntity(dto), connection);
        } catch (Exception e) {
            showAlert("Error updating GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean validateStockAdjustment(int currentQuantity, int adjustment, boolean isAdd) {
        if (isAdd) {
            return true; // Adding can't cause negative stock
        } else {
            return (currentQuantity - adjustment) >= 0;
        }
    }

    // Add these methods to GrnService.java

    public List<GrnDTO> getGrnsByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            List<Grn> grnList = grnRepo.getGrnsByDateRange(fromDate, toDate);
            List<GrnDTO> dtos = new ArrayList<>();
            for (Grn grn : grnList) {
                dtos.add(mapToDTO(grn));
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Failed to load GRNs by date range: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public double getTotalCostByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            return grnRepo.getTotalCostByDateRange(fromDate, toDate);
        } catch (Exception e) {
            showAlert("Failed to calculate total cost: " + e.getMessage());
            return 0.0;
        }
    }

    public boolean updateGrnQuantity(int id, int newQuantity) {
        try {
            return grnRepo.updateGrnQuantity(id, newQuantity);
        } catch (Exception e) {
            showAlert("Error updating GRN quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Add these methods to your GrnService class

    public List<GrnDTO> getGrnsByItemName(String itemName) {
        try {
            List<Grn> grnList = grnRepo.findGrnsByItemName(itemName);
            List<GrnDTO> dtos = new ArrayList<>();
            for (Grn grn : grnList) {
                dtos.add(mapToDTO(grn));
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Failed to search GRNs by item name: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<GrnDTO> getGrnsByExactItemName(String itemName) {
        try {
            List<Grn> grnList = grnRepo.findGrnsByExactItemName(itemName);
            List<GrnDTO> dtos = new ArrayList<>();
            for (Grn grn : grnList) {
                dtos.add(mapToDTO(grn));
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Failed to search GRNs by exact item name: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<String> getAllDistinctItemNames() {
        try {
            return grnRepo.getDistinctItemNames();
        } catch (Exception e) {
            showAlert("Failed to get distinct item names: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public GrnDTO getGrnByBarcode(String barcode) throws SQLException, ClassNotFoundException {
        try {
            Grn grn = grnRepo.getGrnByBarcode(barcode);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error finding GRN by barcode: " + e.getMessage());
            throw e;
        }
    }
}