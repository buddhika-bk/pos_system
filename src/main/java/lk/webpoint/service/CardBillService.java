package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.dto.CardbillDTO;
import lk.webpoint.entity.CardBillItem;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.repo.CardBillItemRepo;
import lk.webpoint.repo.CardRepo;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CardBillService {
    private final CardRepo cardbillRepo;
    private final CardBillItemRepo cardBillItemRepo;

    public CardBillService(CardRepo cardbillRepo, CardBillItemRepo cardBillItemRepo) {
        this.cardbillRepo = cardbillRepo;
        this.cardBillItemRepo = cardBillItemRepo;
    }

    public boolean saveCardBill(CardbillDTO cardbillDTO) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            // Convert DTO to entity
            Cardbill cardbill = new Cardbill(
                    cardbillDTO.getBillDate(),
                    cardbillDTO.getItemQuantity(),
                    cardbillDTO.getTotalPrice(),
                    cardbillDTO.getNetPrice(),
                    cardbillDTO.getPaymentMethod()
            );

            // Save card bill - using the correct method name
            boolean billSaved = cardbillRepo.save(cardbill, connection);
            if (!billSaved) {
                connection.rollback();
                return false;
            }

            // Save card bill items using CardBillItem entity
            List<CardBillItem> cardBillItems = cardbillDTO.getBillItems().stream()
                    .map(item -> new CardBillItem(
                            cardbill.getBillId(),
                            item.getItemCode(),
                            item.getItemName(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            item.getDiscount(),
                            item.getOurPrice(),
                            item.getTotalPrice()
                    ))
                    .collect(Collectors.toList());

            boolean itemsSaved = cardBillItemRepo.saveAll(cardBillItems, connection);
            if (!itemsSaved) {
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
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

//    // Return entities instead of DTOs
//    public List<Cardbill> getAllCardBills() {
//        try {
//            return cardbillRepo.findAll();
//        } catch (SQLException | ClassNotFoundException e) {
//            e.printStackTrace();
//            return List.of();
//        }
//    }

    // Keep the DTO version if needed elsewhere
    public List<CardbillDTO> getAllCardBillsAsDTO() {
        try {
            List<Cardbill> cardBills = cardbillRepo.findAll();
            List<CardbillDTO> result = new ArrayList<>();

            for (Cardbill cardbill : cardBills) {
                try {
                    List<CardBillItem> items = cardBillItemRepo.findByBillId(cardbill.getBillId());
                    List<BillItemDTO> billItemDTOs = items.stream()
                            .map(item -> new BillItemDTO(
                                    0,
                                    item.getItemName(),
                                    item.getItemCode(),
                                    item.getQuantity(),
                                    item.getUnitPrice(),
                                    item.getDiscount(),
                                    item.getOurPrice(),
                                    item.getTotalPrice()
                            ))
                            .collect(Collectors.toList());

                    CardbillDTO cardbillDTO = new CardbillDTO(
                            cardbill.getBillDate(),
                            cardbill.getItemQuantity(),
                            cardbill.getTotalPrice(),
                            cardbill.getNetPrice(),
                            cardbill.getPaymentMethod(),
                            billItemDTOs
                    );
                    cardbillDTO.setBillId(cardbill.getBillId());
                    result.add(cardbillDTO);

                } catch (SQLException | ClassNotFoundException e) {
                    // Log the error but continue processing other bills
                    System.err.println("Error loading items for bill ID: " + cardbill.getBillId() + " - " + e.getMessage());
                    e.printStackTrace();

                    // Add the bill without items
                    CardbillDTO cardbillDTO = new CardbillDTO(
                            cardbill.getBillDate(),
                            cardbill.getItemQuantity(),
                            cardbill.getTotalPrice(),
                            cardbill.getNetPrice(),
                            cardbill.getPaymentMethod(),
                            new ArrayList<>()
                    );
                    cardbillDTO.setBillId(cardbill.getBillId());
                    result.add(cardbillDTO);
                }
            }
            return result;

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // Add this method to your CardBillService class
    public List<Cardbill> getAllCardBills() {
        try {
            return cardbillRepo.findAll();
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}