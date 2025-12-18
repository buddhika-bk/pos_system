package lk.webpoint;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

import java.io.InputStream;
import java.util.HashMap;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
            AppInitializer.main(args);
        }

//    public static void main(String[] args) {
//        try {
//            // Load .jrxml from resources/reports
//            InputStream input = Main.class.getResourceAsStream("/reports/test.jrxml");
//
//            // Compile report
//            JasperReport jasperReport = JasperCompileManager.compileReport(input);
//
//            // Empty parameters
//            HashMap<String, Object> parameters = new HashMap<>();
//
//            // Empty data source (for static reports)
//            JRDataSource emptyDataSource = new JREmptyDataSource();
//
//            // Fill the report
//            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, emptyDataSource);
//
//            // Show the report
//            JasperViewer viewer = new JasperViewer(jasperPrint, false);
//            viewer.setVisible(true);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
    }
