package lk.webpoint.service;

import lk.webpoint.entity.CardBillItem;
import lk.webpoint.repo.CardBillItemRepo;

import java.sql.SQLException;
import java.util.List;

public class CardBillItemService {
    private final CardBillItemRepo cardBillItemRepo;

    public CardBillItemService(CardBillItemRepo cardBillItemRepo) {
        this.cardBillItemRepo = cardBillItemRepo;
    }

    public List<CardBillItem> getItemsByCardBillId(int cardBillId) {
        try {
            return cardBillItemRepo.findByBillId(cardBillId);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}