package lk.webpoint.service;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import lk.webpoint.dto.ExpireItemDTO;
import lk.webpoint.repo.ExpireItemRepo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ExpireItemService {
    private final ExpireItemRepo expireItemRepo = new ExpireItemRepo();

    public ObservableList<ExpireItemDTO> getExpireItems() {
        ObservableList<ExpireItemDTO> expireItems = FXCollections.observableArrayList();

        try {
            System.out.println("Fetching expire items from repository...");
            List<ExpireItemDTO> items = expireItemRepo.getExpireItems();
            System.out.println("Repository returned " + items.size() + " items");
            expireItems.addAll(items);

            // If no items found, try alternative query
            if (items.isEmpty()) {
                System.out.println("Trying alternative query...");
                items = expireItemRepo.getExpireItemsAlternative();
                System.out.println("Alternative query returned " + items.size() + " items");
                expireItems.clear();
                expireItems.addAll(items);
            }
        } catch (Exception e) {
            System.err.println("Error loading expire items: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error loading expire items: " + e.getMessage());
        }

        return expireItems;
    }

    public ObservableList<ExpireItemDTO> getExpireItemsByDateRange(LocalDate fromDate, LocalDate toDate) {
        ObservableList<ExpireItemDTO> expireItems = FXCollections.observableArrayList();

        try {
            List<ExpireItemDTO> items = expireItemRepo.getExpireItemsByDateRange(fromDate, toDate);
            expireItems.addAll(items);
        } catch (Exception e) {
            showAlert("Error loading expire items by date range: " + e.getMessage());
            e.printStackTrace();
        }

        return expireItems;
    }

    public int getExpiringItemsCount() {
        try {
            return expireItemRepo.getExpiringItemsCount();
        } catch (Exception e) {
            System.err.println("Error getting expiring items count: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public String getExpiryStatus(LocalDate expireDate) {
        if (expireDate == null) {
            return "NO EXPIRY";
        }

        LocalDate today = LocalDate.now();

        if (expireDate.isBefore(today)) {
            return "EXPIRED";
        } else if (expireDate.isEqual(today) ||
                (expireDate.isAfter(today) && expireDate.isBefore(today.plusDays(6)))) {
            return "NEAR EXPIRE";
        } else {
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(today, expireDate);
            return "EXPIRES IN " + daysBetween + " DAYS";
        }
    }

    public boolean isExpiringWithinDays(LocalDate expireDate, int days) {
        if (expireDate == null) {
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(days);

        return !expireDate.isBefore(today) && !expireDate.isAfter(targetDate);
    }

    public boolean isAlreadyExpired(LocalDate expireDate) {
        if (expireDate == null) {
            return false;
        }

        LocalDate today = LocalDate.now();
        return expireDate.isBefore(today);
    }

    private void showAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}