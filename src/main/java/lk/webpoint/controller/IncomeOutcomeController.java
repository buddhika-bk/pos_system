package lk.webpoint.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import lk.webpoint.dto.IncomeOutcomeDTO;
import lk.webpoint.service.GrnService;
import lk.webpoint.service.BillMasterService;
import lk.webpoint.service.BillItemsService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class IncomeOutcomeController implements Initializable {

    @FXML private TabPane mainTabPane;
    @FXML private Tab dailyTab;
    @FXML private Tab weeklyTab;
    @FXML private Tab monthlyTab;
    @FXML private Tab yearlyTab;

    // Income Section Components
    @FXML private Label dailyIncomeLabel;
    @FXML private Label weeklyIncomeLabel;
    @FXML private Label monthlyIncomeLabel;
    @FXML private Label yearlyIncomeLabel;

    @FXML private Label dailyCashLabel;
    @FXML private Label dailyCardLabel;
    @FXML private Label dailyCreditLabel;
    @FXML private Label dailyBankLabel;
    @FXML private Label dailyOtherLabel;

    @FXML private Label weeklyCashLabel;
    @FXML private Label weeklyCardLabel;
    @FXML private Label weeklyCreditLabel;
    @FXML private Label weeklyBankLabel;
    @FXML private Label weeklyOtherLabel;

    @FXML private Label monthlyCashLabel;
    @FXML private Label monthlyCardLabel;
    @FXML private Label monthlyCreditLabel;
    @FXML private Label monthlyBankLabel;
    @FXML private Label monthlyOtherLabel;

    @FXML private Label yearlyCashLabel;
    @FXML private Label yearlyCardLabel;
    @FXML private Label yearlyCreditLabel;
    @FXML private Label yearlyBankLabel;
    @FXML private Label yearlyOtherLabel;

    // Outcome Section Components
    @FXML private Label dailyOutcomeLabel;
    @FXML private Label weeklyOutcomeLabel;
    @FXML private Label monthlyOutcomeLabel;
    @FXML private Label yearlyOutcomeLabel;

    // Profit Section Components
    @FXML private Label dailyProfitLabel;
    @FXML private Label weeklyProfitLabel;
    @FXML private Label monthlyProfitLabel;
    @FXML private Label yearlyProfitLabel;

    // Summary Labels
    @FXML private Label totalIncomeLabel;
    @FXML private Label totalOutcomeLabel;
    @FXML private Label totalProfitLabel;

    // Payment Method Breakdown Table
    @FXML private TableView<PaymentMethodDTO> paymentTable;
    @FXML private TableColumn<PaymentMethodDTO, String> paymentMethodCol;
    @FXML private TableColumn<PaymentMethodDTO, Double> paymentAmountCol;
    @FXML private TableColumn<PaymentMethodDTO, String> paymentPeriodCol;

    // Date Pickers for custom range
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private Button filterButton;
    @FXML private Button refreshButton;

    private final BillMasterService billMasterService = new BillMasterService();
    private final GrnService grnService = new GrnService();
    private final BillItemsService billItemsService = new BillItemsService();

    // Cache for data to avoid repeated DB calls
    private List<IncomeOutcomeDTO> cachedIncomeData = new ArrayList<>();
    private List<IncomeOutcomeDTO> cachedOutcomeData = new ArrayList<>();
    private double cachedTotalIncome = 0;
    private double cachedTotalOutcome = 0;

    // Period type enum
    private enum PeriodType {
        DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializePaymentTable();
        setupDatePickers();
        setupTabSelectionListener();
        loadAllData();
    }

    private void initializePaymentTable() {
        paymentMethodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        paymentAmountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        paymentPeriodCol.setCellValueFactory(new PropertyValueFactory<>("period"));

        paymentMethodCol.setStyle("-fx-alignment: CENTER;");
        paymentAmountCol.setStyle("-fx-alignment: CENTER-RIGHT;");
        paymentPeriodCol.setStyle("-fx-alignment: CENTER;");

        paymentMethodCol.setPrefWidth(150);
        paymentAmountCol.setPrefWidth(200);
        paymentPeriodCol.setPrefWidth(200);
    }

    private void setupDatePickers() {
        fromDatePicker.setValue(LocalDate.now().minusDays(30));
        toDatePicker.setValue(LocalDate.now());

        filterButton.setOnAction(e -> loadCustomRangeData());
        refreshButton.setOnAction(e -> loadAllData());
    }

    private void setupTabSelectionListener() {
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null) {
                updateUIForTab(newTab);
            }
        });
    }

    private void updateUIForTab(Tab tab) {
        if (tab == dailyTab) {
            updateDailyData();
        } else if (tab == weeklyTab) {
            updateWeeklyData();
        } else if (tab == monthlyTab) {
            updateMonthlyData();
        } else if (tab == yearlyTab) {
            updateYearlyData();
        }
    }

    private void loadAllData() {
        Platform.runLater(() -> {
            try {
                // Load income data from bill_master
                loadIncomeData();

                // Load outcome data from grn
                loadOutcomeData();

                // Update all periods
                updateDailyData();
                updateWeeklyData();
                updateMonthlyData();
                updateYearlyData();

                // Update summary
                updateSummary();

                // Update payment breakdown table
                updatePaymentTable();

                // Set initial tab
                mainTabPane.getSelectionModel().select(0);

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error loading data: " + e.getMessage());
            }
        });
    }

    private void loadIncomeData() {
        try {
            var billMasters = billMasterService.getAllBillMasters();
            cachedIncomeData = new ArrayList<>();

            for (var master : billMasters) {
                IncomeOutcomeDTO dto = new IncomeOutcomeDTO();
                dto.setAmount(master.getNetPrice());
                dto.setDate(master.getBillDate());
                dto.setPaymentMethod(master.getPaymentMethod());
                dto.setBillId(master.getBillId());
                cachedIncomeData.add(dto);
            }

            cachedTotalIncome = cachedIncomeData.stream()
                    .mapToDouble(IncomeOutcomeDTO::getAmount)
                    .sum();

        } catch (Exception e) {
            e.printStackTrace();
            cachedIncomeData = new ArrayList<>();
            cachedTotalIncome = 0;
        }
    }

    private void loadOutcomeData() {
        try {
            var grns = grnService.getAllGrns();
            cachedOutcomeData = new ArrayList<>();

            for (var grn : grns) {
                IncomeOutcomeDTO dto = new IncomeOutcomeDTO();
                dto.setAmount(grn.getTotalCost());
                dto.setDate(grn.getGrnDate());
                dto.setItemName(grn.getItemName());
                cachedOutcomeData.add(dto);
            }

            cachedTotalOutcome = cachedOutcomeData.stream()
                    .mapToDouble(IncomeOutcomeDTO::getAmount)
                    .sum();

        } catch (Exception e) {
            e.printStackTrace();
            cachedOutcomeData = new ArrayList<>();
            cachedTotalOutcome = 0;
        }
    }

    private void updateDailyData() {
        LocalDate today = LocalDate.now();
        double dailyIncome = getIncomeForDate(today);
        double dailyOutcome = getOutcomeForDate(today);
        double dailyProfit = dailyIncome - dailyOutcome;

        // Update income section
        dailyIncomeLabel.setText(formatCurrency(dailyIncome));
        dailyOutcomeLabel.setText(formatCurrency(dailyOutcome));
        dailyProfitLabel.setText(formatCurrency(dailyProfit));

        // Update color based on profit
        setProfitLabelColor(dailyProfitLabel, dailyProfit);

        // Update payment method breakdown for daily
        updatePaymentBreakdownForPeriod(PeriodType.DAILY, today);
    }

    private void updateWeeklyData() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(7);

        double weeklyIncome = getIncomeForDateRange(weekStart, today);
        double weeklyOutcome = getOutcomeForDateRange(weekStart, today);
        double weeklyProfit = weeklyIncome - weeklyOutcome;

        weeklyIncomeLabel.setText(formatCurrency(weeklyIncome));
        weeklyOutcomeLabel.setText(formatCurrency(weeklyOutcome));
        weeklyProfitLabel.setText(formatCurrency(weeklyProfit));

        setProfitLabelColor(weeklyProfitLabel, weeklyProfit);

        updatePaymentBreakdownForPeriod(PeriodType.WEEKLY, weekStart, today);
    }

    private void updateMonthlyData() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        double monthlyIncome = getIncomeForDateRange(monthStart, today);
        double monthlyOutcome = getOutcomeForDateRange(monthStart, today);
        double monthlyProfit = monthlyIncome - monthlyOutcome;

        monthlyIncomeLabel.setText(formatCurrency(monthlyIncome));
        monthlyOutcomeLabel.setText(formatCurrency(monthlyOutcome));
        monthlyProfitLabel.setText(formatCurrency(monthlyProfit));

        setProfitLabelColor(monthlyProfitLabel, monthlyProfit);

        updatePaymentBreakdownForPeriod(PeriodType.MONTHLY, monthStart, today);
    }

    private void updateYearlyData() {
        LocalDate today = LocalDate.now();
        LocalDate yearStart = today.withDayOfYear(1);

        double yearlyIncome = getIncomeForDateRange(yearStart, today);
        double yearlyOutcome = getOutcomeForDateRange(yearStart, today);
        double yearlyProfit = yearlyIncome - yearlyOutcome;

        yearlyIncomeLabel.setText(formatCurrency(yearlyIncome));
        yearlyOutcomeLabel.setText(formatCurrency(yearlyOutcome));
        yearlyProfitLabel.setText(formatCurrency(yearlyProfit));

        setProfitLabelColor(yearlyProfitLabel, yearlyProfit);

        updatePaymentBreakdownForPeriod(PeriodType.YEARLY, yearStart, today);
    }

    private void updateSummary() {
        totalIncomeLabel.setText(formatCurrency(cachedTotalIncome));
        totalOutcomeLabel.setText(formatCurrency(cachedTotalOutcome));
        double totalProfit = cachedTotalIncome - cachedTotalOutcome;
        totalProfitLabel.setText(formatCurrency(totalProfit));
        setProfitLabelColor(totalProfitLabel, totalProfit);
    }

    private void updatePaymentTable() {
        if (paymentTable == null) return;

        ObservableList<PaymentMethodDTO> data = FXCollections.observableArrayList();

        // Aggregate by payment method
        Map<String, Double> paymentMap = cachedIncomeData.stream()
                .collect(Collectors.groupingBy(
                        IncomeOutcomeDTO::getPaymentMethod,
                        Collectors.summingDouble(IncomeOutcomeDTO::getAmount)
                ));

        for (Map.Entry<String, Double> entry : paymentMap.entrySet()) {
            PaymentMethodDTO dto = new PaymentMethodDTO(
                    entry.getKey(),
                    entry.getValue(),
                    "All Time"
            );
            data.add(dto);
        }

        // Add summary row
        PaymentMethodDTO totalRow = new PaymentMethodDTO(
                "TOTAL",
                paymentMap.values().stream().mapToDouble(Double::doubleValue).sum(),
                "All Time"
        );
        data.add(totalRow);

        paymentTable.setItems(data);
    }

    private void updatePaymentBreakdownForPeriod(PeriodType periodType, LocalDate date) {
        updatePaymentBreakdownForPeriod(periodType, date, date);
    }

    private void updatePaymentBreakdownForPeriod(PeriodType periodType, LocalDate startDate, LocalDate endDate) {
        List<IncomeOutcomeDTO> periodData = cachedIncomeData.stream()
                .filter(d -> !d.getDate().isBefore(startDate) && !d.getDate().isAfter(endDate))
                .collect(Collectors.toList());

        Map<String, Double> paymentMap = periodData.stream()
                .collect(Collectors.groupingBy(
                        IncomeOutcomeDTO::getPaymentMethod,
                        Collectors.summingDouble(IncomeOutcomeDTO::getAmount)
                ));

        String periodLabel = getPeriodLabel(periodType, startDate, endDate);

        // Update the UI labels based on period type
        switch (periodType) {
            case DAILY:
                updatePaymentLabels(dailyCashLabel, dailyCardLabel, dailyCreditLabel,
                        dailyBankLabel, dailyOtherLabel, paymentMap);
                break;
            case WEEKLY:
                updatePaymentLabels(weeklyCashLabel, weeklyCardLabel, weeklyCreditLabel,
                        weeklyBankLabel, weeklyOtherLabel, paymentMap);
                break;
            case MONTHLY:
                updatePaymentLabels(monthlyCashLabel, monthlyCardLabel, monthlyCreditLabel,
                        monthlyBankLabel, monthlyOtherLabel, paymentMap);
                break;
            case YEARLY:
                updatePaymentLabels(yearlyCashLabel, yearlyCardLabel, yearlyCreditLabel,
                        yearlyBankLabel, yearlyOtherLabel, paymentMap);
                break;
        }

        // Update the payment table for the period
        updatePaymentTableForPeriod(paymentMap, periodLabel);
    }

    private void updatePaymentLabels(Label cashLabel, Label cardLabel, Label creditLabel,
                                     Label bankLabel, Label otherLabel, Map<String, Double> paymentMap) {
        cashLabel.setText(formatCurrency(paymentMap.getOrDefault("Cash", 0.0)));
        cardLabel.setText(formatCurrency(paymentMap.getOrDefault("Card Payment", 0.0)));
        creditLabel.setText(formatCurrency(paymentMap.getOrDefault("Credit Payment", 0.0)));
        bankLabel.setText(formatCurrency(paymentMap.getOrDefault("Bank Transfer", 0.0)));
        otherLabel.setText(formatCurrency(paymentMap.getOrDefault("Other", 0.0)));
    }

    private void updatePaymentTableForPeriod(Map<String, Double> paymentMap, String periodLabel) {
        ObservableList<PaymentMethodDTO> data = FXCollections.observableArrayList();

        for (Map.Entry<String, Double> entry : paymentMap.entrySet()) {
            PaymentMethodDTO dto = new PaymentMethodDTO(
                    entry.getKey(),
                    entry.getValue(),
                    periodLabel
            );
            data.add(dto);
        }

        // Add total row
        double total = paymentMap.values().stream().mapToDouble(Double::doubleValue).sum();
        PaymentMethodDTO totalRow = new PaymentMethodDTO("TOTAL", total, periodLabel);
        data.add(totalRow);

        // If the table is visible, update it
        if (paymentTable != null && paymentTable.isVisible()) {
            paymentTable.setItems(data);
        }
    }

    private double getIncomeForDate(LocalDate date) {
        return cachedIncomeData.stream()
                .filter(d -> d.getDate().equals(date))
                .mapToDouble(IncomeOutcomeDTO::getAmount)
                .sum();
    }

    private double getIncomeForDateRange(LocalDate start, LocalDate end) {
        return cachedIncomeData.stream()
                .filter(d -> !d.getDate().isBefore(start) && !d.getDate().isAfter(end))
                .mapToDouble(IncomeOutcomeDTO::getAmount)
                .sum();
    }

    private double getOutcomeForDate(LocalDate date) {
        return cachedOutcomeData.stream()
                .filter(d -> d.getDate().equals(date))
                .mapToDouble(IncomeOutcomeDTO::getAmount)
                .sum();
    }

    private double getOutcomeForDateRange(LocalDate start, LocalDate end) {
        return cachedOutcomeData.stream()
                .filter(d -> !d.getDate().isBefore(start) && !d.getDate().isAfter(end))
                .mapToDouble(IncomeOutcomeDTO::getAmount)
                .sum();
    }

    private void loadCustomRangeData() {
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate == null || toDate == null) {
            showAlert("Please select both from and to dates.");
            return;
        }

        if (fromDate.isAfter(toDate)) {
            showAlert("From date cannot be after To date.");
            return;
        }

        double customIncome = getIncomeForDateRange(fromDate, toDate);
        double customOutcome = getOutcomeForDateRange(fromDate, toDate);
        double customProfit = customIncome - customOutcome;

        // Show in a dialog or update a custom section
        showCustomRangeResult(fromDate, toDate, customIncome, customOutcome, customProfit);

        // Update payment breakdown for custom range
        updatePaymentBreakdownForPeriod(PeriodType.CUSTOM, fromDate, toDate);
    }

    private void showCustomRangeResult(LocalDate from, LocalDate to,
                                       double income, double outcome, double profit) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Custom Range Report");
        alert.setHeaderText("Income & Outcome Report");
        alert.setResizable(true);

        String content = String.format(
                "Period: %s to %s\n\n" +
                        "Total Income: %s\n" +
                        "Total Outcome: %s\n" +
                        "Net Profit: %s\n",
                from.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                to.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                formatCurrency(income),
                formatCurrency(outcome),
                formatCurrency(profit)
        );

        alert.setContentText(content);
        alert.showAndWait();
    }

    private String getPeriodLabel(PeriodType periodType, LocalDate start, LocalDate end) {
        switch (periodType) {
            case DAILY:
                return start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            case WEEKLY:
                return start.format(DateTimeFormatter.ofPattern("dd/MM")) +
                        " - " + end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            case MONTHLY:
                return start.format(DateTimeFormatter.ofPattern("MMM yyyy"));
            case YEARLY:
                return start.format(DateTimeFormatter.ofPattern("yyyy"));
            case CUSTOM:
                return start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                        " - " + end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            default:
                return "All Time";
        }
    }

    private String formatCurrency(double amount) {
        return String.format("Rs. %.2f", amount);
    }

    private void setProfitLabelColor(Label label, double profit) {
        if (profit >= 0) {
            label.setTextFill(Color.GREEN);
        } else {
            label.setTextFill(Color.RED);
        }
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

    // Inner class for Payment Method Table
    public static class PaymentMethodDTO {
        private String paymentMethod;
        private double amount;
        private String period;

        public PaymentMethodDTO(String paymentMethod, double amount, String period) {
            this.paymentMethod = paymentMethod;
            this.amount = amount;
            this.period = period;
        }

        public String getPaymentMethod() { return paymentMethod; }
        public double getAmount() { return amount; }
        public String getPeriod() { return period; }

        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public void setAmount(double amount) { this.amount = amount; }
        public void setPeriod(String period) { this.period = period; }
    }
}