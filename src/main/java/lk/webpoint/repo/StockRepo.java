package lk.webpoint.repo;

import lk.webpoint.entity.Stock;
import lk.webpoint.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StockRepo {

    public boolean saveStockAdjustment(Stock stock) throws SQLException, ClassNotFoundException {
        String sql = "INSERT INTO stockadjust (stockdate, itemcode, itemname, labelprice, " +
                "stockamount, addstock, outstock, purpose) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(stock.getStockDate()));
            ps.setString(2, stock.getItemCode());
            ps.setString(3, stock.getItemName());
            ps.setDouble(4, stock.getLabelPrice());
            ps.setInt(5, stock.getStockAmount());
            ps.setBoolean(6, stock.isAddStock());
            ps.setBoolean(7, stock.isOutStock());
            ps.setString(8, stock.getPurpose());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Stock> getAllStockAdjustments() throws SQLException, ClassNotFoundException {
        List<Stock> stockList = new ArrayList<>();
        String sql = "SELECT * FROM stockadjust ORDER BY stockdate DESC, stockid DESC";

        try (Connection con = DBConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Stock stock = new Stock(
                        rs.getInt("stockid"),
                        rs.getDate("stockdate") != null ? rs.getDate("stockdate").toLocalDate() : null,
                        rs.getString("itemcode"),
                        rs.getString("itemname"),
                        rs.getDouble("labelprice"),
                        rs.getInt("stockamount"),
                        rs.getBoolean("addstock"),
                        rs.getBoolean("outstock"),
                        rs.getString("purpose")
                );
                stockList.add(stock);
            }
        }
        return stockList;
    }
}