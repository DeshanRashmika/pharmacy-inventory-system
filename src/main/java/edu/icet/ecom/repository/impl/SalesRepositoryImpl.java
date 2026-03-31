package edu.icet.ecom.repository.impl;

import edu.icet.ecom.Dto.SaleDetalisDto;
import edu.icet.ecom.Dto.SalesDto;
import edu.icet.ecom.db.DbConnection;
import edu.icet.ecom.repository.SalesRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SalesRepositoryImpl implements SalesRepository {

    @Override
    public int getNextSaleId() throws SQLException {
        try (Connection connection = DbConnection.getInstance().getConnection()) {
            ensureSalesSchema(connection);

            String sql = "SELECT COALESCE(MAX(sale_id), 0) + 1 AS next_id FROM sales";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("next_id");
                }
                return 1;
            }
        }
    }

    @Override
    public boolean createSale(SalesDto salesDto, List<SaleDetalisDto> details) throws SQLException {
        String saleSql = "INSERT INTO sales (sale_id, bill_number, patient_name, sale_date, sale_time, item_count, total_amount, payment_method, user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String legacySaleSql = "INSERT INTO sales (sale_id, sale_date, total_amount, user_id) VALUES (?, ?, ?, ?)";
        String detailSql = "INSERT INTO sale_details (detail_id, sale_id, medicine_id, quantity_sold, unit_price, sub_total) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DbConnection.getInstance().getConnection()) {
            ensureSalesSchema(connection);
            boolean previousAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);
                validateAndDeductStock(connection, details);
                try {
                    insertSaleRow(connection, saleSql, salesDto);
                } catch (SQLException ex) {
                    if (!isUnknownColumn(ex)) {
                        throw ex;
                    }
                    insertLegacySaleRow(connection, legacySaleSql, salesDto);
                }

                insertSaleDetails(connection, detailSql, salesDto.getSaleId(), details);
                connection.commit();
                return true;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    @Override
    public List<SalesDto> getSalesBetween(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT sale_id, bill_number, patient_name, sale_date, sale_time, item_count, total_amount, payment_method, user_id " +
                "FROM sales WHERE (? IS NULL OR sale_date >= ?) AND (? IS NULL OR sale_date <= ?) ORDER BY sale_date DESC, sale_id DESC";

        String legacySql = "SELECT sale_id, sale_date, total_amount, user_id FROM sales " +
                "WHERE (? IS NULL OR sale_date >= ?) AND (? IS NULL OR sale_date <= ?) ORDER BY sale_date DESC, sale_id DESC";

        try (Connection connection = DbConnection.getInstance().getConnection()) {
            ensureSalesSchema(connection);

            try {
                return querySales(connection, sql, from, to, false);
            } catch (SQLException ex) {
                if (!isUnknownColumn(ex)) {
                    throw ex;
                }
                return querySales(connection, legacySql, from, to, true);
            }
        }
    }

    @Override
    public boolean updateSaleBasic(int saleId, String patientName, String paymentMethod) throws SQLException {
        String sql = "UPDATE sales SET patient_name = ?, payment_method = ? WHERE sale_id = ?";
        String legacySql = "UPDATE sales SET sale_date = sale_date WHERE sale_id = ?";

        try (Connection connection = DbConnection.getInstance().getConnection()) {
            ensureSalesSchema(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, patientName);
                statement.setString(2, paymentMethod);
                statement.setInt(3, saleId);
                return statement.executeUpdate() > 0;
            } catch (SQLException ex) {
                if (!isUnknownColumn(ex)) {
                    throw ex;
                }
                try (PreparedStatement statement = connection.prepareStatement(legacySql)) {
                    statement.setInt(1, saleId);
                    return statement.executeUpdate() > 0;
                }
            }
        }
    }

    @Override
    public boolean deleteSaleById(int saleId) throws SQLException {
        String deleteDetailsSql = "DELETE FROM sale_details WHERE sale_id = ?";
        String deleteSaleSql = "DELETE FROM sales WHERE sale_id = ?";

        try (Connection connection = DbConnection.getInstance().getConnection()) {
            ensureSalesSchema(connection);
            boolean previousAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);

                try (PreparedStatement deleteDetails = connection.prepareStatement(deleteDetailsSql)) {
                    deleteDetails.setInt(1, saleId);
                    deleteDetails.executeUpdate();
                } catch (SQLException ex) {
                    if (!isUnknownTable(ex)) {
                        throw ex;
                    }
                }

                int deletedRows;
                try (PreparedStatement deleteSale = connection.prepareStatement(deleteSaleSql)) {
                    deleteSale.setInt(1, saleId);
                    deletedRows = deleteSale.executeUpdate();
                }

                connection.commit();
                return deletedRows > 0;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private void insertSaleRow(Connection connection, String sql, SalesDto salesDto) throws SQLException {
        try (PreparedStatement saleStatement = connection.prepareStatement(sql)) {
            saleStatement.setInt(1, salesDto.getSaleId());
            saleStatement.setString(2, salesDto.getBillNumber());
            saleStatement.setString(3, salesDto.getPatientName());
            saleStatement.setDate(4, Date.valueOf(salesDto.getSaleDate()));
            saleStatement.setString(5, salesDto.getSaleTime());
            saleStatement.setInt(6, salesDto.getItemCount());
            saleStatement.setDouble(7, salesDto.getTotalAmount());
            saleStatement.setString(8, salesDto.getPaymentMethod());
            saleStatement.setInt(9, salesDto.getUserId());
            saleStatement.executeUpdate();
        }
    }

    private void insertLegacySaleRow(Connection connection, String sql, SalesDto salesDto) throws SQLException {
        try (PreparedStatement saleStatement = connection.prepareStatement(sql)) {
            saleStatement.setInt(1, salesDto.getSaleId());
            saleStatement.setDate(2, Date.valueOf(salesDto.getSaleDate()));
            saleStatement.setDouble(3, salesDto.getTotalAmount());
            saleStatement.setInt(4, salesDto.getUserId());
            saleStatement.executeUpdate();
        }
    }

    private void insertSaleDetails(Connection connection, String sql, int saleId, List<SaleDetalisDto> details) throws SQLException {
        if (details == null || details.isEmpty()) {
            return;
        }

        int detailId = getNextDetailId(connection);
        try (PreparedStatement detailStatement = connection.prepareStatement(sql)) {
            for (SaleDetalisDto detail : details) {
                detailStatement.setInt(1, detailId++);
                detailStatement.setInt(2, saleId);
                detailStatement.setInt(3, detail.getMedicineId());
                detailStatement.setInt(4, detail.getQuantitySold());
                detailStatement.setDouble(5, detail.getUnitPrice());
                detailStatement.setDouble(6, detail.getSubTotal());
                detailStatement.addBatch();
            }
            detailStatement.executeBatch();
        }
    }

    private List<SalesDto> querySales(Connection connection, String sql, LocalDate from, LocalDate to, boolean legacyMode) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Date fromDate = from == null ? null : Date.valueOf(from);
            Date toDate = to == null ? null : Date.valueOf(to);

            statement.setDate(1, fromDate);
            statement.setDate(2, fromDate);
            statement.setDate(3, toDate);
            statement.setDate(4, toDate);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<SalesDto> sales = new ArrayList<>();
                while (resultSet.next()) {
                    if (legacyMode) {
                        int saleId = resultSet.getInt("sale_id");
                        LocalDate saleDate = resultSet.getDate("sale_date").toLocalDate();
                        double totalAmount = resultSet.getDouble("total_amount");
                        int userId = resultSet.getInt("user_id");

                        sales.add(new SalesDto(
                                saleId,
                                "B-LEGACY-" + String.format("%04d", saleId),
                                "Walk-in",
                                saleDate,
                                "00:00:00",
                                0,
                                totalAmount,
                                "Cash",
                                userId
                        ));
                    } else {
                        sales.add(new SalesDto(
                                resultSet.getInt("sale_id"),
                                resultSet.getString("bill_number"),
                                resultSet.getString("patient_name"),
                                resultSet.getDate("sale_date").toLocalDate(),
                                resultSet.getString("sale_time"),
                                resultSet.getInt("item_count"),
                                resultSet.getDouble("total_amount"),
                                resultSet.getString("payment_method"),
                                resultSet.getInt("user_id")
                        ));
                    }
                }
                return sales;
            }
        }
    }

    private int getNextDetailId(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(MAX(detail_id), 0) + 1 AS next_id FROM sale_details";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt("next_id");
            }
            return 1;
        }
    }

    private void ensureSalesSchema(Connection connection) {
        String[] ddl = new String[] {
                "CREATE TABLE IF NOT EXISTS sales (sale_id INT PRIMARY KEY, sale_date DATE NOT NULL, total_amount DECIMAL(12,2) NOT NULL DEFAULT 0, user_id INT NOT NULL)",
                "ALTER TABLE sales ADD COLUMN IF NOT EXISTS bill_number VARCHAR(40) NULL",
                "ALTER TABLE sales ADD COLUMN IF NOT EXISTS patient_name VARCHAR(150) NULL",
                "ALTER TABLE sales ADD COLUMN IF NOT EXISTS sale_time VARCHAR(20) NULL",
                "ALTER TABLE sales ADD COLUMN IF NOT EXISTS item_count INT NOT NULL DEFAULT 0",
                "ALTER TABLE sales ADD COLUMN IF NOT EXISTS payment_method VARCHAR(30) NULL",
                "CREATE TABLE IF NOT EXISTS sale_details (detail_id INT PRIMARY KEY, sale_id INT NOT NULL, medicine_id INT NOT NULL, quantity_sold INT NOT NULL, unit_price DECIMAL(10,2) NOT NULL, sub_total DECIMAL(12,2) NOT NULL)"
        };

        try (Statement statement = connection.createStatement()) {
            for (String sql : ddl) {
                statement.execute(sql);
            }
        } catch (SQLException ignored) {
            // If schema migration is blocked by permissions, repository falls back to legacy queries.
        }
    }

    private boolean isUnknownColumn(SQLException ex) {
        String message = ex.getMessage();
        return message != null && message.toLowerCase().contains("unknown column");
    }

    private boolean isUnknownTable(SQLException ex) {
        String message = ex.getMessage();
        return message != null && message.toLowerCase().contains("doesn't exist");
    }

    private void validateAndDeductStock(Connection connection, List<SaleDetalisDto> details) throws SQLException {
        if (details == null || details.isEmpty()) {
            throw new SQLException("Sale must contain at least one item.");
        }

        String checkSql = "SELECT quantity FROM medicines WHERE medicine_id = ? FOR UPDATE";
        String updateSql = "UPDATE medicines SET quantity = quantity - ? WHERE medicine_id = ?";

        for (SaleDetalisDto detail : details) {
            int availableQty;
            try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
                checkStatement.setInt(1, detail.getMedicineId());
                try (ResultSet resultSet = checkStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new SQLException("Medicine not found for ID: " + detail.getMedicineId());
                    }
                    availableQty = resultSet.getInt("quantity");
                }
            }

            if (detail.getQuantitySold() <= 0) {
                throw new SQLException("Invalid sale quantity for medicine ID: " + detail.getMedicineId());
            }

            if (availableQty < detail.getQuantitySold()) {
                throw new SQLException("Insufficient stock for medicine ID: " + detail.getMedicineId());
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, detail.getQuantitySold());
                updateStatement.setInt(2, detail.getMedicineId());
                updateStatement.executeUpdate();
            }
        }
    }
}
