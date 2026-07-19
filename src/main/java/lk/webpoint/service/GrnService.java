package lk.webpoint.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import lk.webpoint.dto.GrnDTO;
import lk.webpoint.dto.IncomeOutcomeDTO;
import lk.webpoint.entity.Grn;
import lk.webpoint.repo.GrnRepo;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GrnService {
    private final GrnRepo grnRepo = new GrnRepo();

    // Save GRN
    public boolean addGrn(GrnDTO dto) {
        try {
            Grn grn = mapToEntity(dto);
            return grnRepo.saveGrn(grn);
        } catch (Exception e) {
            showAlert("Error saving GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Get all GRNs
    public List<GrnDTO> getAllGrns() {
        try {
            List<Grn> list = grnRepo.getAllGrns();
            List<GrnDTO> dtos = new ArrayList<>();
            for (Grn g : list) {
                dtos.add(mapToDTO(g));
            }
            return dtos;
        } catch (Exception e) {
            showAlert("Failed to load GRN list: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Update GRN
    public boolean updateGrn(GrnDTO dto) {
        try {
            Grn existingGrn = grnRepo.getGrnById(dto.getId());
            if (existingGrn == null) {
                showAlert("Error: GRN not found with ID: " + dto.getId());
                return false;
            }
            return grnRepo.updateGrn(mapToEntity(dto));
        } catch (Exception e) {
            showAlert("Error updating GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Delete GRN by ID
    public boolean deleteGrnById(int id) {
        try {
            return grnRepo.deleteGrn(id);
        } catch (Exception e) {
            showAlert("Error deleting GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Get GRN by ID
    public GrnDTO getGrnById(int id) {
        try {
            Grn grn = grnRepo.getGrnById(id);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error getting GRN by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Get GRN by item code
    // Add this method to GrnService.java to get GRN by item code for checking existence
    public GrnDTO getGrnByItemCode(String itemCode) {
        try {
            Grn grn = grnRepo.getGrnByItemCode(itemCode);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item code: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Get GRN by item name (single match)
    public GrnDTO getGrnByItemName(String itemName) {
        try {
            Grn grn = grnRepo.getGrnByItemName(itemName);
            if (grn != null) {
                return mapToDTO(grn);
            }
            return null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item name: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Get GRN by item code for update (with connection)
    public GrnDTO getGrnByItemCodeForUpdate(String itemCode, Connection connection) {
        try {
            Grn grn = grnRepo.getGrnByItemCodeForUpdate(itemCode, connection);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error finding GRN by item code: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Update GRN quantity only (with connection)
    public boolean updateGrn(GrnDTO dto, Connection connection) {
        try {
            Grn grn = mapToEntity(dto);
            return grnRepo.updateGrnQuantityOnly(grn, connection);
        } catch (Exception e) {
            showAlert("Error updating GRN quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Update GRN full (all fields with connection)
    public boolean updateGrnFull(GrnDTO dto, Connection connection) {
        try {
            Grn grn = mapToEntity(dto);
            return grnRepo.updateGrnFull(grn, connection);
        } catch (Exception e) {
            showAlert("Error updating GRN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Validate stock adjustment
    public boolean validateStockAdjustment(int currentQuantity, int adjustment, boolean isAdd) {
        if (isAdd) {
            return true;
        } else {
            return (currentQuantity - adjustment) >= 0;
        }
    }

    // Get GRNs by date range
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
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get total cost by date range
    public double getTotalCostByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            return grnRepo.getTotalCostByDateRange(fromDate, toDate);
        } catch (Exception e) {
            showAlert("Failed to calculate total cost: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }

    // Update GRN quantity (simple method)
    public boolean updateGrnQuantity(int id, int newQuantity) {
        try {
            System.out.println("GrnService: Updating quantity for ID " + id + " to " + newQuantity);
            boolean result = grnRepo.updateGrnQuantity(id, newQuantity);
            System.out.println("GrnService: Update result = " + result);
            return result;
        } catch (Exception e) {
            System.out.println("GrnService: Error updating quantity: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error updating GRN quantity: " + e.getMessage());
            return false;
        }
    }

    // Get GRNs by item name (partial match)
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
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get GRNs by exact item name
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
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get all distinct item names
    public List<String> getAllDistinctItemNames() {
        try {
            return grnRepo.getDistinctItemNames();
        } catch (Exception e) {
            showAlert("Failed to get distinct item names: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Get GRN by barcode
    public GrnDTO getGrnByBarcode(String barcode) {
        try {
            Grn grn = grnRepo.getGrnByBarcode(barcode);
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error finding GRN by barcode: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Update GRN with transaction support
    public boolean updateGrnWithTransaction(GrnDTO dto) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            Grn grn = mapToEntity(dto);
            boolean success = grnRepo.updateGrnFull(grn, connection);

            if (success) {
                connection.commit();
                return true;
            } else {
                connection.rollback();
                return false;
            }
        } catch (Exception e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            showAlert("Error updating GRN with transaction: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Check if item exists in GRN
    public boolean itemExists(String itemName) {
        try {
            Grn grn = grnRepo.getGrnByItemName(itemName);
            return grn != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get item quantity by name
    public int getItemQuantity(String itemName) {
        try {
            Grn grn = grnRepo.getGrnByItemName(itemName);
            return grn != null ? grn.getQuantity() : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Update item quantity by name
    public boolean updateItemQuantityByName(String itemName, int newQuantity) {
        try {
            Grn grn = grnRepo.getGrnByItemName(itemName);
            if (grn != null) {
                grn.setQuantity(newQuantity);
                return grnRepo.updateGrn(grn);
            }
            return false;
        } catch (Exception e) {
            showAlert("Error updating item quantity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Get GRN by item name or code
    public GrnDTO getGrnByNameOrCode(String searchTerm) {
        try {
            Grn grn = grnRepo.getGrnByItemCode(searchTerm);
            if (grn == null) {
                grn = grnRepo.getGrnByItemName(searchTerm);
            }
            return grn != null ? mapToDTO(grn) : null;
        } catch (Exception e) {
            showAlert("Error searching GRN: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Helper method: Map DTO to Entity
    private Grn mapToEntity(GrnDTO dto) {
        if (dto == null) {
            return null;
        }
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
                dto.getBarcode(),
                dto.getExpireDate()
        );
    }

    // Helper method: Map Entity to DTO
    private GrnDTO mapToDTO(Grn grn) {
        if (grn == null) {
            return null;
        }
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
                grn.getGrnDate(),
                grn.getBarcode(),
                grn.getExpireDate()
        );
    }

    // Show alert method
    private void showAlert(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    // Show info alert
    private void showInfoAlert(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    // Get total outcome by date range
    public double getTotalOutcomeByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            return grnRepo.getTotalOutcomeByDateRange(fromDate, toDate);
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    // Get outcome by item
    public List<IncomeOutcomeDTO> getOutcomeByItem(LocalDate fromDate, LocalDate toDate) {
        try {
            return grnRepo.getOutcomeByItem(fromDate, toDate);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }


}