package lk.webpoint.service;

import lk.webpoint.dto.BillItemDTO;
import lk.webpoint.dto.CardDTO;
import lk.webpoint.entity.CardBillItem;
import lk.webpoint.repo.CardBillItemRepo;
import lk.webpoint.repo.CardRepo;
import lk.webpoint.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CardService {
    private final CardRepo cardRepo;
    private final CardBillItemRepo cardBillItemRepo;

    public CardService(CardRepo cardRepo, CardBillItemRepo cardBillItemRepo) {
        this.cardRepo = cardRepo;
        this.cardBillItemRepo = cardBillItemRepo;
    }

    public boolean saveCardBill(CardDTO cardDTO, List<BillItemDTO> billItems) {
        Connection connection = null;
        try {
            connection = DBConnection.getInstance().getConnection();
            connection.setAutoCommit(false);

            // Save card bill - using the correct method name
            boolean billSaved = cardRepo.saveCardBill(cardDTO, connection);
            if (!billSaved) {
                connection.rollback();
                return false;
            }

            // Save card bill items using CardBillItem entity
            List<CardBillItem> cardBillItems = billItems.stream()
                    .map(item -> new CardBillItem(
                            cardDTO.getBillId(),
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

    public List<CardDTO> getAllCardBills() {
        try {
            List<CardDTO> cardBills = cardRepo.getAllCardBills();
            for (CardDTO cardBill : cardBills) {
                List<CardBillItem> items = cardBillItemRepo.findByBillId(cardBill.getBillId());
                // You can map items to BillItemDTO if needed
            }
            return cardBills;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}