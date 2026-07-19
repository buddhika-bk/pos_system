package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.entity.BillItems;
import lk.webpoint.repo.BillItemRepo;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BillItemsService {
    private final BillItemRepo billItemRepo = new BillItemRepo();

    public boolean saveBillItem(BillItemDTO billItemDTO, String billId) {
        try {
            BillItems billItem = new BillItems(
                    billId,
                    billItemDTO.getItemCode(),
                    billItemDTO.getItemName(),
                    billItemDTO.getQuantity(),
                    billItemDTO.getUnitPrice(),
                    billItemDTO.getDiscount(),
                    billItemDTO.getOurPrice(),
                    billItemDTO.getTotalPrice()
            );

            return billItemRepo.saveBillItem(billItem);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveBillItems(List<BillItemDTO> billItemDTOs, String billId) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            for (BillItemDTO billItemDTO : billItemDTOs) {
                BillItems billItem = new BillItems(
                        billId,
                        billItemDTO.getItemCode(),
                        billItemDTO.getItemName(),
                        billItemDTO.getQuantity(),
                        billItemDTO.getUnitPrice(),
                        billItemDTO.getDiscount(),
                        billItemDTO.getOurPrice(),
                        billItemDTO.getTotalPrice()
                );

                if (!billItemRepo.saveBillItem(billItem, connection)) {
                    connection.rollback();
                    return false;
                }
            }

            connection.commit();
            return true;
        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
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

    public List<BillItems> getBillItemsByBillId(String billId) {
        try {
            return billItemRepo.getBillItemsByBillId(billId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public boolean deleteBillItem(int itemId) {
        try {
            return billItemRepo.deleteBillItem(itemId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBillItemQuantity(String billId, String itemCode, int newQuantity) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            // Get current bill item
            BillItems billItem = billItemRepo.getBillItemByBillIdAndItemCode(billId, itemCode, connection);

            if (billItem == null) {
                connection.rollback();
                return false;
            }

            // Update quantity
            billItem.setQuantity(newQuantity);
            billItem.setTotalPrice(billItem.getUnitPrice() * newQuantity);

            // Update in database
            if (!billItemRepo.updateBillItem(billItem, connection)) {
                connection.rollback();
                return false;
            }

            connection.commit();
            return true;
        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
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

    public List<BillItemDTO> getBillItemDTOsByBillId(String billId) {
        List<BillItems> billItems = getBillItemsByBillId(billId);
        List<BillItemDTO> dtos = new ArrayList<>();

        int itemNo = 1;
        for (BillItems item : billItems) {
            BillItemDTO dto = new BillItemDTO(
                    itemNo++,
                    item.getItemName(),
                    item.getItemCode(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getDiscount(),
                    item.getOurPrice(),
                    item.getTotalPrice()
            );
            dtos.add(dto);
        }

        return dtos;
    }

    public double getTotalBillAmount(String billId) {
        try {
            return billItemRepo.getTotalBillAmount(billId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public int getTotalItemQuantity(String billId) {
        try {
            return billItemRepo.getTotalItemQuantity(billId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean updateBillItemAfterReturn(String billId, String itemCode, int returnedQuantity) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            // Get current bill item
            BillItems billItem = billItemRepo.getBillItemByBillIdAndItemCode(billId, itemCode, connection);

            if (billItem == null) {
                connection.rollback();
                return false;
            }

            // Calculate new quantity
            int newQuantity = billItem.getQuantity() - returnedQuantity;

            if (newQuantity < 0) {
                connection.rollback();
                return false; // Cannot have negative quantity
            }

            // Update quantity and total price
            billItem.setQuantity(newQuantity);
            billItem.setTotalPrice(billItem.getUnitPrice() * newQuantity);

            // Update in database
            if (!billItemRepo.updateBillItem(billItem, connection)) {
                connection.rollback();
                return false;
            }

            connection.commit();
            return true;
        } catch (SQLException | ClassNotFoundException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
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

    // NEW METHOD: Check if bill exists
    public boolean billExists(String billId) {
        try {
            return billItemRepo.billExists(billId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // NEW METHOD: Get all bill IDs
    public List<String> getAllBillIds() {
        try {
            return billItemRepo.getAllBillIds();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // NEW METHOD: Get bill item by ID
    public BillItemDTO getBillItemById(int itemId) {
        try {
            BillItems billItem = billItemRepo.getBillItemById(itemId);
            if (billItem != null) {
                return new BillItemDTO(
                        0, // itemNo will be set by caller
                        billItem.getItemName(),
                        billItem.getItemCode(),
                        billItem.getQuantity(),
                        billItem.getUnitPrice(),
                        billItem.getDiscount(),
                        billItem.getOurPrice(),
                        billItem.getTotalPrice()
                );
            }
            return null;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}