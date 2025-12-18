package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.entity.BillItems;
import lk.webpoint.repo.BillItemRepo;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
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
}