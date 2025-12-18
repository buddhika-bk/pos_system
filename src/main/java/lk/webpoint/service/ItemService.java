package lk.webpoint.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import lk.webpoint.dto.ItemDTO;
import lk.webpoint.entity.Item;
import lk.webpoint.repo.CategoryRepo;
import lk.webpoint.repo.ItemRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemService {

    private final ItemRepo itemRepo = new ItemRepo();
    private final CategoryRepo categoryRepo = new CategoryRepo();

    public boolean addItem(ItemDTO dto) {
        try {
            int categoryId = categoryRepo.getCategoryIdByName(dto.getCategoryName());
            if (categoryId == -1) {
                showAlert("Category not found: " + dto.getCategoryName());
                return false;
            }

            Item item = new Item(
                    0,
                    dto.getItemCode(),
                    dto.getName(),
                    dto.getBarcode(),
                    dto.getLabelPrice(),
                    dto.getCustomerDiscount(),
                    dto.getWholeDiscount(),
                    dto.getWholePrice(),
                    dto.getNetPrice(),
                    categoryId,
                    dto.getUnit(),
                    dto.getBatchno()
            );

            boolean saved = itemRepo.saveItem(item);

            if (!saved) {
                showAlert("Failed to save item.");
            }

            return saved;

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error: " + e.getMessage());
            return false;
        }
    }

    private void showAlert(String msg) {
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, msg).show());
    }

    public List<ItemDTO> getAllItems() {
        try {
            List<Item> items = itemRepo.findAll();
            List<ItemDTO> dtos = new ArrayList<>();

            for (Item item : items) {
                String categoryName;
                try {
                    categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());
                } catch (SQLException e) {
                    categoryName = "Unknown (ID: " + item.getCategoryId() + ")";
                }

                ItemDTO dto = new ItemDTO(
                        item.getId(),
                        item.getItemCode(),
                        item.getName(),
                        item.getBarcode(),
                        item.getLabelPrice(),
                        item.getCustomerDiscount(),
                        item.getWholeDiscount(),
                        item.getWholePrice(),
                        item.getNetPrice(),
                        categoryName,
                        item.getUnit(),
                        item.getBatchno()
                );

                dtos.add(dto);
            }
            return dtos;
        } catch (Exception e) {
            System.err.println("Failed to load items: " + e.getMessage());
            e.printStackTrace();
            showAlert("Failed to load items: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean updateItem(ItemDTO dto) {
        try {
            int categoryId = categoryRepo.getCategoryIdByName(dto.getCategoryName());
            if (categoryId == -1) {
                showAlert("Category not found: " + dto.getCategoryName());
                return false;
            }

            Item item = new Item(
                    dto.getId(),
                    dto.getItemCode(),
                    dto.getName(),
                    dto.getBarcode(),
                    dto.getLabelPrice(),
                    dto.getCustomerDiscount(),
                    dto.getWholeDiscount(),
                    dto.getWholePrice(),
                    dto.getNetPrice(),
                    categoryId,
                    dto.getUnit(),
                    dto.getBatchno()
            );

            return itemRepo.updateItem(item);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error updating item: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteItemById(int id) {
        try {
            return itemRepo.deleteItem(id);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error deleting item: " + e.getMessage());
            return false;
        }
    }

    public ItemDTO getItemByCode(String itemCode) throws SQLException, ClassNotFoundException {
        Item item = itemRepo.getItemByCode(itemCode);
        if (item == null) return null;

        String categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());

        return new ItemDTO(
                item.getId(),
                item.getItemCode(),
                item.getName(),
                item.getBarcode(),
                item.getLabelPrice(),
                item.getCustomerDiscount(),
                item.getWholeDiscount(),
                item.getWholePrice(),
                item.getNetPrice(),
                categoryName,
                item.getUnit(),
                item.getBatchno()
        );
    }

    public List<ItemDTO> getItemsByName(String name) {
        try {
            List<Item> items = itemRepo.findItemsByName(name);
            List<ItemDTO> dtos = new ArrayList<>();

            for (Item item : items) {
                String categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());

                ItemDTO dto = new ItemDTO(
                        item.getId(),
                        item.getItemCode(),
                        item.getName(),
                        item.getBarcode(),
                        item.getLabelPrice(),
                        item.getCustomerDiscount(),
                        item.getWholeDiscount(),
                        item.getWholePrice(),
                        item.getNetPrice(),
                        categoryName,
                        item.getUnit(),
                        item.getBatchno()
                );

                dtos.add(dto);
            }
            return dtos;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to search items: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<ItemDTO> getItemsByExactName(String name) {
        try {
            List<Item> items = itemRepo.findAll();
            List<ItemDTO> dtos = new ArrayList<>();

            for (Item item : items) {
                String categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());

                ItemDTO dto = new ItemDTO(
                        item.getId(),
                        item.getItemCode(),
                        item.getName(),
                        item.getBarcode(),
                        item.getLabelPrice(),
                        item.getCustomerDiscount(),
                        item.getWholeDiscount(),
                        item.getWholePrice(),
                        item.getNetPrice(),
                        categoryName,
                        item.getUnit(),
                        item.getBatchno()
                );

                // Exact match (case-insensitive)
                if (item.getName().equalsIgnoreCase(name)) {
                    dtos.add(dto);
                }
            }
            return dtos;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to search items: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<ItemDTO> getItemsFromGRNByName(String name) {
        try {
            List<Item> items = itemRepo.findItemsFromGRNByName(name);
            List<ItemDTO> dtos = new ArrayList<>();

            for (Item item : items) {
                String categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());

                ItemDTO dto = new ItemDTO(
                        item.getId(),
                        item.getItemCode(),
                        item.getName(),
                        item.getBarcode(),
                        item.getLabelPrice(),
                        item.getCustomerDiscount(),
                        item.getWholeDiscount(),
                        item.getWholePrice(),
                        item.getNetPrice(),
                        categoryName,
                        item.getUnit(),
                        item.getBatchno()
                );

                dtos.add(dto);
            }
            return dtos;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to search items from GRN: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public ItemDTO getItemByBarcode(String barcode) {
        try {
            Item item = itemRepo.getItemByBarcode(barcode);
            if (item == null) return null;

            String categoryName = categoryRepo.getCategoryNameById(item.getCategoryId());

            return new ItemDTO(
                    item.getId(),
                    item.getItemCode(),
                    item.getName(),
                    item.getBarcode(),
                    item.getLabelPrice(),
                    item.getCustomerDiscount(),
                    item.getWholeDiscount(),
                    item.getWholePrice(),
                    item.getNetPrice(),
                    categoryName,
                    item.getUnit(),
                    item.getBatchno()
            );
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error getting item by barcode: " + e.getMessage());
            return null;
        }
    }
}