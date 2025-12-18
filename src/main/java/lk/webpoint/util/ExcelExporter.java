package lk.webpoint.util;

import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lk.webpoint.dto.CreditbillDTO;
import lk.webpoint.entity.Cardbill;
import lk.webpoint.entity.Cashbill;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import lk.webpoint.dto.GrnDTO;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ExcelExporter {

    public static void exportGrnToExcel(TableView<GrnDTO> tableView, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save GRN Report");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name with timestamp
        String defaultFileName = "GRN_Report_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                exportToExcel(tableView, file);
                showSuccessAlert("Excel file saved successfully: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Failed to save Excel file: " + e.getMessage());
            }
        }
    }

    private static void exportToExcel(TableView<GrnDTO> tableView, File file) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("GRN Report");

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "GRN ID", "Item Code", "Batch No", "Item Name", "Supplier",
                "Bill Ref No", "Quantity", "Buying Cost", "Buy Discount",
                "Label Price", "Net Price", "Total Cost", "GRN Date"
        };

        CellStyle headerStyle = createHeaderStyle(workbook);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        CellStyle dataStyle = createDataStyle(workbook);
        var items = tableView.getItems();

        for (int i = 0; i < items.size(); i++) {
            GrnDTO grn = items.get(i);
            Row row = sheet.createRow(i + 1);

            createCell(row, 0, grn.getId(), dataStyle);
            createCell(row, 1, grn.getItemCode(), dataStyle);
            createCell(row, 2, grn.getBatchNo(), dataStyle);
            createCell(row, 3, grn.getItemName(), dataStyle);
            createCell(row, 4, grn.getSupplier(), dataStyle);
            createCell(row, 5, grn.getBillRefNo(), dataStyle);
            createCell(row, 6, grn.getQuantity(), dataStyle);
            createCell(row, 7, grn.getBuyingCost(), dataStyle);
            createCell(row, 8, grn.getBuyDiscount(), dataStyle);
            createCell(row, 9, grn.getLabelPrice(), dataStyle);
            createCell(row, 10, grn.getNetPrice(), dataStyle);
            createCell(row, 11, grn.getTotalCost(), dataStyle);
            createCell(row, 12, grn.getGrnDate() != null ? grn.getGrnDate().toString() : "", dataStyle);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static void createCell(Row row, int column, int value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static void createCell(Row row, int column, double value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static void showSuccessAlert(String message) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.INFORMATION
            );
            alert.setTitle("Success");
            alert.setHeaderText("Export Successful");
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private static void showErrorAlert(String message) {
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Error");
            alert.setHeaderText("Export Failed");
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // Add this method to ExcelExporter.java
    public static void exportCreditBillsToExcel(TableView<CreditbillDTO> tableView, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Credit Bills Report");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name with timestamp
        String defaultFileName = "Credit_Bills_Report_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                exportCreditBillsToExcel(tableView, file);
                showSuccessAlert("Excel file saved successfully: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Failed to save Excel file: " + e.getMessage());
            }
        }
    }

    private static void exportCreditBillsToExcel(TableView<CreditbillDTO> tableView, File file) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Credit Bills Report");

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "Bill ID", "Customer Name", "Bill Date", "Item Quantity",
                "Total Price", "Net Price", "Credit Balance"
        };

        CellStyle headerStyle = createHeaderStyle(workbook);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        CellStyle dataStyle = createDataStyle(workbook);
        var items = tableView.getItems();

        for (int i = 0; i < items.size(); i++) {
            CreditbillDTO creditBill = items.get(i);
            Row row = sheet.createRow(i + 1);

            createCell(row, 0, creditBill.getCreditbillId(), dataStyle);
            createCell(row, 1, creditBill.getCreditcustomerName(), dataStyle);
            createCell(row, 2, creditBill.getCreditbillDate() != null ? creditBill.getCreditbillDate().toString() : "", dataStyle);
            createCell(row, 3, creditBill.getCredititemQuantity(), dataStyle);
            createCell(row, 4, creditBill.getCredittotalPrice(), dataStyle);
            createCell(row, 5, creditBill.getCreditnetPrice(), dataStyle);

            // Calculate credit balance
            double creditBalance = creditBill.getCredittotalPrice() - creditBill.getCreditnetPrice();
            createCell(row, 6, creditBalance, dataStyle);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }

    // Add this method to ExcelExporter.java
    public static void exportCashBillsToExcel(TableView<Cashbill> tableView, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Cash Bills Report");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name with timestamp
        String defaultFileName = "Cash_Bills_Report_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                exportCashBillsToExcel(tableView, file);
                showSuccessAlert("Excel file saved successfully: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Failed to save Excel file: " + e.getMessage());
            }
        }
    }

    private static void exportCashBillsToExcel(TableView<Cashbill> tableView, File file) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Cash Bills Report");

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "Bill ID", "Bill Date", "Item Quantity",
                "Total Price", "Net Price", "Payment Method"
        };

        CellStyle headerStyle = createHeaderStyle(workbook);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        CellStyle dataStyle = createDataStyle(workbook);
        var items = tableView.getItems();

        for (int i = 0; i < items.size(); i++) {
            Cashbill cashBill = items.get(i);
            Row row = sheet.createRow(i + 1);

            createCell(row, 0, cashBill.getBillId(), dataStyle);
            createCell(row, 1, cashBill.getBillDate() != null ? cashBill.getBillDate().toString() : "", dataStyle);
            createCell(row, 2, cashBill.getItemQuantity(), dataStyle);
            createCell(row, 3, cashBill.getTotalPrice(), dataStyle);
            createCell(row, 4, cashBill.getNetPrice(), dataStyle);
            createCell(row, 5, cashBill.getPaymentMethod(), dataStyle);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }

    // Add this method to ExcelExporter.java
    public static void exportCardBillsToExcel(TableView<Cardbill> tableView, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Card Bills Report");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set default file name with timestamp
        String defaultFileName = "Card_Bills_Report_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                exportCardBillsToExcel(tableView, file);
                showSuccessAlert("Excel file saved successfully: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Failed to save Excel file: " + e.getMessage());
            }
        }
    }

    private static void exportCardBillsToExcel(TableView<Cardbill> tableView, File file) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Card Bills Report");

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "Bill ID", "Bill Date", "Item Quantity",
                "Total Price", "Net Price", "Payment Method"
        };

        CellStyle headerStyle = createHeaderStyle(workbook);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        CellStyle dataStyle = createDataStyle(workbook);
        var items = tableView.getItems();

        for (int i = 0; i < items.size(); i++) {
            Cardbill cardBill = items.get(i);
            Row row = sheet.createRow(i + 1);

            createCell(row, 0, cardBill.getBillId(), dataStyle);
            createCell(row, 1, cardBill.getBillDate() != null ? cardBill.getBillDate().toString() : "", dataStyle);
            createCell(row, 2, cardBill.getItemQuantity(), dataStyle);
            createCell(row, 3, cardBill.getTotalPrice(), dataStyle);
            createCell(row, 4, cardBill.getNetPrice(), dataStyle);
            createCell(row, 5, cardBill.getPaymentMethod(), dataStyle);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(file)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }
}