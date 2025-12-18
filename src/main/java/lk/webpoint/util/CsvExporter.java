package lk.webpoint.util;

import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lk.webpoint.dto.GrnDTO;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CsvExporter {

    public static void exportGrnToCsv(TableView<GrnDTO> tableView, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save GRN Report");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        String defaultFileName = "GRN_Report_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
        fileChooser.setInitialFileName(defaultFileName);

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                exportToCsv(tableView, file);
                showSuccessAlert("CSV file saved successfully: " + file.getName());
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Failed to save CSV file: " + e.getMessage());
            }
        }
    }

    private static void exportToCsv(TableView<GrnDTO> tableView, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            // Write header
            writer.write("GRN ID,Item Code,Batch No,Item Name,Supplier,Bill Ref No,Quantity,Buying Cost,Buy Discount,Label Price,Net Price,Total Cost,GRN Date\n");

            // Write data
            for (GrnDTO grn : tableView.getItems()) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%s\n",
                        grn.getId(),
                        escapeCsv(grn.getItemCode()),
                        escapeCsv(grn.getBatchNo()),
                        escapeCsv(grn.getItemName()),
                        escapeCsv(grn.getSupplier()),
                        escapeCsv(grn.getBillRefNo()),
                        grn.getQuantity(),
                        grn.getBuyingCost(),
                        grn.getBuyDiscount(),
                        grn.getLabelPrice(),
                        grn.getNetPrice(),
                        grn.getTotalCost(),
                        grn.getGrnDate() != null ? grn.getGrnDate().toString() : ""
                ));
            }
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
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
}