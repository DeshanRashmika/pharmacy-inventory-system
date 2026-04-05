package edu.icet.ecom.repository.impl;
import edu.icet.ecom.Dto.ReportRowDto;
import edu.icet.ecom.db.DbConnection;
import edu.icet.ecom.repository.ReportRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportRepositoryImpl implements ReportRepository {

    @Override
    public List<ReportRowDto> getSalesReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT s.sale_date, s.bill_number, m.name AS medicine, m.category, " +
                "sd.quantity_sold AS qty_sold, sd.unit_price AS unit_price, " +
                "(sd.quantity_sold * sd.unit_price) AS revenue, " +
                "(sd.quantity_sold * sd.unit_price * 0.70) AS cost, " +
                "(sd.quantity_sold * sd.unit_price * 0.30) AS profit " +
                "FROM sales s " +
                "JOIN sale_details sd ON s.sale_id = sd.sale_id " +
                "JOIN medicines m ON sd.medicine_id = m.medicine_id " +
                "WHERE (? IS NULL OR s.sale_date >= ?) AND (? IS NULL OR s.sale_date <= ?) " +
                "ORDER BY s.sale_date DESC, s.sale_id DESC";

        return queryRows(sql, from, to, QueryType.SALES);
    }

    @Override
    public List<ReportRowDto> getStockReport() throws SQLException {
        String sql = "SELECT CURRENT_DATE() AS report_date, CONCAT('STK-', m.medicine_id) AS bill_no, m.name AS medicine, m.category, " +
                "m.quantity AS qty_sold, m.unit_price, (m.quantity * m.unit_price) AS revenue, (m.quantity * m.unit_price * 0.70) AS cost, " +
                "(m.quantity * m.unit_price * 0.30) AS profit " +
                "FROM medicines m ORDER BY m.quantity ASC, m.name";

        return queryRows(sql, null, null, QueryType.STOCK);
    }

    @Override
    public List<ReportRowDto> getExpiryReport(LocalDate untilDate) throws SQLException {
        String sql = "SELECT m.expiry_date AS report_date, CONCAT('EXP-', m.medicine_id) AS bill_no, m.name AS medicine, m.category, " +
                "m.quantity AS qty_sold, m.unit_price, (m.quantity * m.unit_price) AS revenue, (m.quantity * m.unit_price * 0.70) AS cost, " +
                "(m.quantity * m.unit_price * 0.30) AS profit " +
                "FROM medicines m WHERE m.expiry_date IS NOT NULL AND m.expiry_date <= ? ORDER BY m.expiry_date ASC";

        return queryRows(sql, null, untilDate, QueryType.EXPIRY);
    }

    @Override
    public List<ReportRowDto> getPurchaseReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT po.order_date AS report_date, po.po_number AS bill_no, COALESCE(s.supplier_name, 'Unknown Supplier') AS medicine, " +
                "'Purchase' AS category, 1 AS qty_sold, po.amount AS unit_price, po.amount AS revenue, po.amount AS cost, 0 AS profit " +
                "FROM purchase_orders po LEFT JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                "WHERE (? IS NULL OR po.order_date >= ?) AND (? IS NULL OR po.order_date <= ?) " +
                "ORDER BY po.order_date DESC, po.po_number DESC";

        return queryRows(sql, from, to, QueryType.PURCHASE);
    }

    @Override
    public List<ReportRowDto> getProfitReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT s.sale_date, s.bill_number, m.name AS medicine, m.category, " +
                "sd.quantity_sold AS qty_sold, sd.unit_price AS unit_price, " +
                "(sd.quantity_sold * sd.unit_price) AS revenue, " +
                "(sd.quantity_sold * sd.unit_price * 0.70) AS cost, " +
                "(sd.quantity_sold * sd.unit_price * 0.30) AS profit " +
                "FROM sales s " +
                "JOIN sale_details sd ON s.sale_id = sd.sale_id " +
                "JOIN medicines m ON sd.medicine_id = m.medicine_id " +
                "WHERE (? IS NULL OR s.sale_date >= ?) AND (? IS NULL OR s.sale_date <= ?) " +
                "AND (sd.quantity_sold * sd.unit_price * 0.30) > 0 " +
                "ORDER BY s.sale_date DESC, s.sale_id DESC";

        return queryRows(sql, from, to, QueryType.PROFIT);
    }

    private enum QueryType { SALES, STOCK, EXPIRY, PURCHASE, PROFIT }

    private List<ReportRowDto> queryRows(String sql, LocalDate from, LocalDate to, QueryType queryType) throws SQLException {
        try (Connection connection = DbConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindDates(statement, from, to, queryType);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<ReportRowDto> rows = new ArrayList<>();
                while (resultSet.next()) {
                    rows.add(mapRow(resultSet, queryType));
                }
                return rows;
            }
        }
    }

    private void bindDates(PreparedStatement statement, LocalDate from, LocalDate to, QueryType queryType) throws SQLException {
        switch (queryType) {
            case SALES:
            case PURCHASE:
            case PROFIT:
                Date fromDate = from == null ? null : Date.valueOf(from);
                Date toDate = to == null ? null : Date.valueOf(to);
                statement.setDate(1, fromDate);
                statement.setDate(2, fromDate);
                statement.setDate(3, toDate);
                statement.setDate(4, toDate);
                break;

            case EXPIRY:
                LocalDate value = to == null ? LocalDate.now().plusDays(30) : to;
                statement.setDate(1, Date.valueOf(value));
                break;

            case STOCK:
                break;
        }
    }

    private ReportRowDto mapRow(ResultSet resultSet, QueryType queryType) throws SQLException {
        LocalDate date;
        switch (queryType) {
            case STOCK:
            case EXPIRY:
            case PURCHASE:
                date = resultSet.getDate("report_date").toLocalDate();
                break;
            default:
                date = resultSet.getDate("sale_date").toLocalDate();
                break;
        }
        String billNumber;
        switch (queryType) {
            case STOCK:
            case EXPIRY:
            case PURCHASE:
                billNumber = resultSet.getString("bill_no");
                break;
            default:
                billNumber = resultSet.getString("bill_number");
                break;
        }
        return new ReportRowDto(
                date,
                billNumber,
                resultSet.getString("medicine"),
                resultSet.getString("category"),
                resultSet.getInt("qty_sold"),
                resultSet.getDouble("unit_price"),
                resultSet.getDouble("revenue"),
                resultSet.getDouble("cost"),
                resultSet.getDouble("profit")
        );
    }
}
