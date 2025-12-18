package lk.webpoint.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.service.CashbillService;
import lk.webpoint.service.CreditbillService;
import lk.webpoint.service.CardBillService;
import lk.webpoint.service.GrnService;
import lk.webpoint.repo.CashbillRepoImpl;
import lk.webpoint.repo.CashBillItemRepoImpl;
import lk.webpoint.repo.CreditbillRepoImpl;
import lk.webpoint.repo.CreditBillItemRepoImpl;
import lk.webpoint.repo.CardRepoImpl;
import lk.webpoint.repo.CardBillItemRepoImpl;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class AllReportController {
    public DatePicker creditfdate;
    public DatePicker creditsdate;
    public Label creditamount;
    public Button creditviewbtn;
    public Button creditcheckbtn;
    public DatePicker cashfdate;
    public DatePicker cashsdate;
    public Label cashamount;
    public Button cashviewbtn;
    public Button cashcheckbtn;
    public DatePicker cardfdate;
    public DatePicker cardsdate;
    public Label cardamount;
    public Button cardviewbtn;
    public Button cardcheckbtn;
    public DatePicker grnfdate;
    public DatePicker grnsdate;
    public Label grnamount;
    public Button grnviewbtn;
    public Button grncheckbtn;

    private final CreditbillService creditbillService = new CreditbillService(
            new CreditbillRepoImpl(),
            new CreditBillItemRepoImpl()
    );

    private final CashbillService cashbillService = new CashbillService(
            new CashbillRepoImpl(),
            new CashBillItemRepoImpl()
    );

    private final CardBillService cardBillService = new CardBillService(
            new CardRepoImpl(),
            new CardBillItemRepoImpl()
    );

    private final GrnService grnService = new GrnService();

    public void creditcheckaction(ActionEvent actionEvent) {
        LocalDate fromDate = creditfdate.getValue();
        LocalDate toDate = creditsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            double total = creditbillService.getTotalNetPriceByDateRange(fromDate, toDate);
            creditamount.setText(String.format("%.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate total: " + e.getMessage());
        }
    }

    public void creditviewaction(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreditReport.fxml"));
            Parent root = loader.load();

            CreditReportController controller = loader.getController();
            controller.setDateRange(creditfdate.getValue(), creditsdate.getValue());

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Credit Bill Report");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load report", e.getMessage());
        }
    }

    // Cash Check Button Action
    public void cashceckaction(ActionEvent actionEvent) {
        LocalDate fromDate = cashfdate.getValue();
        LocalDate toDate = cashsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for cash report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            double total = cashbillService.getTotalNetPriceByDateRange(fromDate, toDate);
            cashamount.setText(String.format("%.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate cash total: " + e.getMessage());
        }
    }

    // Cash View Button Action
    public void cashviewaction(ActionEvent actionEvent) {
        LocalDate fromDate = cashfdate.getValue();
        LocalDate toDate = cashsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for cash report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CashReport.fxml"));
            Parent root = loader.load();

            CashReportController controller = loader.getController();
            controller.setDateRange(fromDate, toDate);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Cash Bill Report - " + fromDate + " to " + toDate);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load cash report", e.getMessage());
        }
    }

    // Card Check Button Action
    public void cardcheckaction(ActionEvent actionEvent) {
        LocalDate fromDate = cardfdate.getValue();
        LocalDate toDate = cardsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for card report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            double total = getCardTotalNetPriceByDateRange(fromDate, toDate);
            cardamount.setText(String.format("%.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate card total: " + e.getMessage());
        }
    }

    // Card View Button Action
    public void cardviewaction(ActionEvent actionEvent) {
        LocalDate fromDate = cardfdate.getValue();
        LocalDate toDate = cardsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for card report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CardReport.fxml"));
            Parent root = loader.load();

            CardReportController controller = loader.getController();
            controller.setDateRange(fromDate, toDate);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Card Bill Report - " + fromDate + " to " + toDate);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load card report", e.getMessage());
        }
    }

    // GRN Check Button Action
    public void grncheckaction(ActionEvent actionEvent) {
        LocalDate fromDate = grnfdate.getValue();
        LocalDate toDate = grnsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for GRN report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            double total = grnService.getTotalCostByDateRange(fromDate, toDate);
            grnamount.setText(String.format("%.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate GRN total: " + e.getMessage());
        }
    }

    // GRN View Button Action
    public void grnviewaction(ActionEvent actionEvent) {
        LocalDate fromDate = grnfdate.getValue();
        LocalDate toDate = grnsdate.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Error", "Date Required", "Please select both from and to dates for GRN report");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("Error", "Invalid Date Range", "From date cannot be after To date");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GrnReport.fxml"));
            Parent root = loader.load();

            GrnReportController controller = loader.getController();
            controller.setDateRange(fromDate, toDate);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("GRN Report - " + fromDate + " to " + toDate);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load GRN report", e.getMessage());
        }
    }

    // Helper method to calculate total net price for card bills within date range
    private double getCardTotalNetPriceByDateRange(LocalDate fromDate, LocalDate toDate) {
        // Get all card bills
        List<Cardbill> allCardBills = cardBillService.getAllCardBills();

        // Filter by date range and sum net prices
        return allCardBills.stream()
                .filter(bill -> !bill.getBillDate().isBefore(fromDate) && !bill.getBillDate().isAfter(toDate))
                .mapToDouble(Cardbill::getNetPrice)
                .sum();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}