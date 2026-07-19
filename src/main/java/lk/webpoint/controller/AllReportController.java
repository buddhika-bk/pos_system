package lk.webpoint.controller;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.service.*;
import lk.webpoint.repo.*;
import lk.webpoint.util.ReportUtils;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllReportController {

    public Button cashflowbtn;
    // Chart references
    @FXML private PieChart paymentChart;
    @FXML private PieChart supplyChart;
    @FXML private PieChart customerChart;

    // Time filter toggle buttons
    @FXML private ToggleButton todayToggle;
    @FXML private ToggleButton weeklyToggle;
    @FXML private ToggleButton monthlyToggle;
    @FXML private ToggleButton annuallyToggle;
    @FXML private ToggleGroup timeToggleGroup;

    // Summary labels
    @FXML private Label paymentSummaryLabel;
    @FXML private Label supplySummaryLabel;
    @FXML private Label customerSummaryLabel;
    @FXML private Label periodLabel;
    @FXML private Label dataFreshnessLabel;

    // Date pickers and buttons for detailed reports
    @FXML public DatePicker creditfdate;
    @FXML public DatePicker creditsdate;
    @FXML public Label creditamount;
    @FXML public Button creditviewbtn;
    @FXML public Button creditcheckbtn;

    @FXML public DatePicker cashfdate;
    @FXML public DatePicker cashsdate;
    @FXML public Label cashamount;
    @FXML public Button cashviewbtn;
    @FXML public Button cashcheckbtn;

    @FXML public DatePicker cardfdate;
    @FXML public DatePicker cardsdate;
    @FXML public Label cardamount;
    @FXML public Button cardviewbtn;
    @FXML public Button cardcheckbtn;

    @FXML public DatePicker grnfdate;
    @FXML public DatePicker grnsdate;
    @FXML public Label grnamount;
    @FXML public Button grnviewbtn;
    @FXML public Button grncheckbtn;

    @FXML private Button refreshBtn;

    // Services
    private final ReportUtils reportUtils = new ReportUtils();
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

    private String currentDuration = "Monthly";

    @FXML
    public void initialize() {
        setupTimeFilter();
        setDefaultDates();
        loadInitialData();
        applyAnimations();
    }

    private void setupTimeFilter() {
        timeToggleGroup = new ToggleGroup();
        todayToggle.setToggleGroup(timeToggleGroup);
        weeklyToggle.setToggleGroup(timeToggleGroup);
        monthlyToggle.setToggleGroup(timeToggleGroup);
        annuallyToggle.setToggleGroup(timeToggleGroup);
        monthlyToggle.setSelected(true);

        // Add listeners
        todayToggle.setOnAction(this::onTimeFilterChanged);
        weeklyToggle.setOnAction(this::onTimeFilterChanged);
        monthlyToggle.setOnAction(this::onTimeFilterChanged);
        annuallyToggle.setOnAction(this::onTimeFilterChanged);
    }

    private void setDefaultDates() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        creditfdate.setValue(firstDayOfMonth);
        creditsdate.setValue(today);
        cashfdate.setValue(firstDayOfMonth);
        cashsdate.setValue(today);
        cardfdate.setValue(firstDayOfMonth);
        cardsdate.setValue(today);
        grnfdate.setValue(firstDayOfMonth);
        grnsdate.setValue(today);
    }

    private void loadInitialData() {
        refreshAllCharts();
        updateDataFreshness();
    }

    private void applyAnimations() {
        FadeTransition fade = new FadeTransition(Duration.millis(300), paymentChart);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        FadeTransition fade2 = new FadeTransition(Duration.millis(300), supplyChart);
        fade2.setFromValue(0);
        fade2.setToValue(1);
        fade2.setDelay(Duration.millis(100));
        fade2.play();

        FadeTransition fade3 = new FadeTransition(Duration.millis(300), customerChart);
        fade3.setFromValue(0);
        fade3.setToValue(1);
        fade3.setDelay(Duration.millis(200));
        fade3.play();
    }

    private void onTimeFilterChanged(ActionEvent event) {
        ToggleButton selected = (ToggleButton) event.getSource();
        currentDuration = selected.getText();
        periodLabel.setText(currentDuration + " View");
        refreshAllCharts();
    }

    @FXML
    private void refreshAllAction(ActionEvent event) {
        refreshAllCharts();
        updateDataFreshness();
        showAlert("Success", "Data Refreshed", "All reports have been updated.");
    }

    private void refreshAllCharts() {
        refreshPaymentChart();
        refreshSupplyChart();
        refreshCustomerChart();
    }

    private void refreshPaymentChart() {
        try {
            Map<String, Double> paymentData = reportUtils.getChartDataForPaymentMethods(currentDuration);
            Map<String, Integer> paymentCounts = reportUtils.getPaymentMethodCounts(currentDuration);

            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            double total = 0;

            // Define colors for payment methods
            Map<String, String> colorMap = new HashMap<>();
            colorMap.put("Cash", "#3b82f6");     // Blue
            colorMap.put("Card", "#8b5cf6");     // Purple
            colorMap.put("Credit", "#ef4444");   // Red
            colorMap.put("Online", "#10b981");   // Green
            colorMap.put("Cheque", "#f59e0b");   // Amber
            colorMap.put("Other", "#94a3b8");    // Gray

            // Build summary text with counts
            StringBuilder summary = new StringBuilder();
            summary.append("Payment Methods: ");

            boolean first = true;
            for (Map.Entry<String, Integer> entry : paymentCounts.entrySet()) {
                if (entry.getValue() > 0) {
                    if (!first) summary.append(" | ");
                    summary.append(entry.getKey()).append(": ").append(entry.getValue());
                    first = false;
                }
            }

            paymentSummaryLabel.setText(summary.toString());

            // Create pie chart data
            for (Map.Entry<String, Double> entry : paymentData.entrySet()) {
                if (entry.getValue() > 0) {
                    String method = entry.getKey();
                    double amount = entry.getValue();
                    int count = paymentCounts.getOrDefault(method, 0);

                    // Create label with amount and count
                    String label = String.format("%s\nRs. %,.0f (%d transactions)",
                            method, amount, count);

                    PieChart.Data data = new PieChart.Data(label, amount);
                    pieChartData.add(data);
                    total += amount;
                }
            }

            if (pieChartData.isEmpty()) {
                pieChartData.add(new PieChart.Data("No Data\nAvailable", 1));
                paymentSummaryLabel.setText("No payment data available");
            } else {
                paymentChart.setData(pieChartData);

                // Apply colors
                int i = 0;
                for (PieChart.Data data : paymentChart.getData()) {
                    String method = data.getName().split("\n")[0];
                    String color = colorMap.getOrDefault(method, getDefaultColor(i));
                    data.getNode().setStyle("-fx-pie-color: " + color + ";");
                    i++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            paymentSummaryLabel.setText("Error loading payment data");
        }
    }

    private void refreshSupplyChart() {
        try {
            Map<String, Double> supplyData = reportUtils.getSupplyManagementData(currentDuration);
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            double paid = supplyData.getOrDefault("Paid", 0.0);
            double credit = supplyData.getOrDefault("Credit", 0.0);

            if (paid > 0 || credit > 0) {
                PieChart.Data paidData = new PieChart.Data(
                        String.format("Paid\nRs. %,.0f", paid), paid);
                PieChart.Data creditData = new PieChart.Data(
                        String.format("Credit\nRs. %,.0f", credit), credit);

                pieChartData.add(paidData);
                pieChartData.add(creditData);
                supplyChart.setData(pieChartData);
                supplySummaryLabel.setText(String.format("Paid: Rs. %,.0f | Credit: Rs. %,.0f", paid, credit));

                // Apply colors
                if (supplyChart.getData().size() >= 2) {
                    supplyChart.getData().get(0).getNode().setStyle("-fx-pie-color: #2ecc71;"); // Green
                    supplyChart.getData().get(1).getNode().setStyle("-fx-pie-color: #e74c3c;"); // Red
                }
            } else {
                pieChartData.add(new PieChart.Data("No Data\nAvailable", 1));
                supplySummaryLabel.setText("No supply data");
            }

        } catch (Exception e) {
            e.printStackTrace();
            supplySummaryLabel.setText("Error loading data");
        }
    }

    private void refreshCustomerChart() {
        try {
            // Use the simpler method that directly gets customer credit data
            Map<String, Double> customerData = reportUtils.getCustomerCreditData();
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

            double completedTotal = customerData.getOrDefault("Completed", 0.0);
            double pendingTotal = customerData.getOrDefault("Pending", 0.0);
            double completedCount = customerData.getOrDefault("CompletedCount", 0.0);
            double pendingCount = customerData.getOrDefault("PendingCount", 0.0);

            if (completedTotal > 0 || pendingTotal > 0) {
                PieChart.Data completedData = new PieChart.Data(
                        String.format("Completed\nRs. %,.0f", completedTotal),
                        completedTotal);
                PieChart.Data pendingData = new PieChart.Data(
                        String.format("Pending\nRs. %,.0f", pendingTotal),
                        pendingTotal);

                pieChartData.add(completedData);
                pieChartData.add(pendingData);
                customerChart.setData(pieChartData);

                // Update summary label with counts
                customerSummaryLabel.setText(String.format(
                        "Completed: Rs. %,.0f (%d customers) | Pending: Rs. %,.0f (%d customers)",
                        completedTotal, (int)completedCount, pendingTotal, (int)pendingCount));

                // Apply colors
                if (customerChart.getData().size() >= 2) {
                    customerChart.getData().get(0).getNode().setStyle("-fx-pie-color: #2ecc71;"); // Green for completed
                    customerChart.getData().get(1).getNode().setStyle("-fx-pie-color: #e74c3c;"); // Red for pending
                }
            } else {
                pieChartData.add(new PieChart.Data("No Data\nAvailable", 1));
                customerSummaryLabel.setText("No customer credit data available");
            }

        } catch (Exception e) {
            e.printStackTrace();
            customerSummaryLabel.setText("Error loading customer data");
        }
    }

    private String getDefaultColor(int index) {
        String[] colors = {"#3498db", "#2ecc71", "#e74c3c", "#9b59b6", "#f39c12", "#1abc9c"};
        return colors[index % colors.length];
    }

    private void updateDataFreshness() {
        String freshness = reportUtils.getDataFreshnessInfo();
        dataFreshnessLabel.setText(freshness);
    }

    // Existing detailed report methods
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
            creditamount.setText(String.format("Rs. %,.2f", total));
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
            cashamount.setText(String.format("Rs. %,.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate cash total: " + e.getMessage());
        }
    }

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
            cardamount.setText(String.format("Rs. %,.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate card total: " + e.getMessage());
        }
    }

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
            grnamount.setText(String.format("Rs. %,.2f", total));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Calculation Failed", "Failed to calculate GRN total: " + e.getMessage());
        }
    }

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

    private double getCardTotalNetPriceByDateRange(LocalDate fromDate, LocalDate toDate) {
        try {
            List<Cardbill> allCardBills = cardBillService.getAllCardBills();

            return allCardBills.stream()
                    .filter(bill -> !bill.getBillDate().isBefore(fromDate) && !bill.getBillDate().isAfter(toDate))
                    .mapToDouble(Cardbill::getNetPrice)
                    .sum();
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void loadNewWindow(String fxmlPath, String title) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Loading Window");
            alert.setHeaderText("Failed to open " + title);
            alert.setContentText("File not found: " + fxmlPath + "\n\nError: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void cashflow(ActionEvent actionEvent) {
        try {
            System.out.println("Opening Cash Flow window...");

            // Load FXML with error handling
            URL fxmlUrl = getClass().getResource("/view/CashFlow.fxml");
            if (fxmlUrl == null) {
                System.err.println("ERROR: FXML file not found at /view/CashFlow.fxml");

                // Try to find it
                fxmlUrl = getClass().getClassLoader().getResource("view/CashFlow.fxml");
                if (fxmlUrl == null) {
                    throw new IOException("Cannot find CashFlow.fxml in classpath");
                }
            }

            System.out.println("Loading FXML from: " + fxmlUrl);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            // Add an error listener to catch FXML loading errors
            loader.setControllerFactory(param -> {
                try {
                    return param.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }
            });

            Parent root = loader.load();

            // Get the controller to verify it loaded
            CashFlowController controller = loader.getController();
            System.out.println("Controller loaded: " + controller);

            // Create and show stage
            Stage stage = new Stage();
            stage.setTitle("Cash Flow Management");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

            System.out.println("Cash Flow window opened successfully");

        } catch (IOException e) {
            System.err.println("ERROR loading CashFlow.fxml:");
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("File Error");
            alert.setHeaderText("Cannot open Cash Flow");
            alert.setContentText("Error: " + e.getMessage() +
                    "\n\nPlease check:\n" +
                    "1. CashFlow.fxml exists in src/main/resources/view/\n" +
                    "2. The FXML file has correct controller reference\n" +
                    "3. The controller class exists and is compiled");
            alert.showAndWait();

        } catch (Exception e) {
            System.err.println("Unexpected error opening Cash Flow:");
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unexpected Error");
            alert.setHeaderText("Failed to open Cash Flow");
            alert.setContentText("Unexpected error: " + e.getClass().getName() +
                    "\nMessage: " + e.getMessage());
            alert.showAndWait();
        }
    }
}