package edu.icet.ecom.repository.impl;
import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.db.DbConnection;
import edu.icet.ecom.repository.MediceineRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MedicineRepositoryImpl implements MediceineRepository {


    @Override
    public void addMedicineDetails(int medicineId, String name, String brand, String category, Date expireDate, int quantity, double unitPrice) throws SQLException {
        Connection conection = DbConnection.getInstance().getConnection();
        String sql = "INSERT INTO medicines (medicine_id, name, brand, category, expiry_date, quantity, unit_price) VALUES (?, ?, ?, ?, ?, ?, ?)";
        var preparedStatement = conection.prepareStatement(sql);
        preparedStatement.setInt(1, medicineId);
        preparedStatement.setString(2, name);
        preparedStatement.setString(3, brand);
        preparedStatement.setString(4, category);
        preparedStatement.setDate(5, expireDate);
        preparedStatement.setInt(6, quantity);
        preparedStatement.setDouble(7, unitPrice);
        preparedStatement.executeUpdate();

    }


    @Override
    public boolean deleteMedicineDetails(int medicine_id) {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        try (Connection connection = DbConnection.getInstance().getConnection();
             var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, medicine_id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void updateMedicineDetails(int medicineId, String name, String brand, String category, Date expireDate, int quantity, double unitPrice) {
        String sql = "UPDATE medicines SET name = ?, brand = ?, category = ?, expiry_date = ?, quantity = ?, unit_price = ? WHERE medicine_id = ?";
        try (Connection connection = DbConnection.getInstance().getConnection();
             var preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, brand);
            preparedStatement.setString(3, category);
            preparedStatement.setDate(4, expireDate);
            preparedStatement.setInt(5, quantity);
            preparedStatement.setDouble(6, unitPrice);
            preparedStatement.setInt(7, medicineId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public MedicinesDto searchMedicine(String medicine_id, String category) {
        return null;
    }

    @Override
    public ResultSet getAllMedicines() throws Exception {
        Connection connection = DbConnection.getInstance().getConnection();
        String sql = "SELECT * FROM medicines";
        var preparedStatement = connection.prepareStatement(sql);
        return preparedStatement.executeQuery();
    }
}
