package edu.icet.ecom.repository;

import edu.icet.ecom.Dto.MedicinesDto;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

public interface MediceineRepository {
        void addMedicineDetails(int medicineId, String name, String brand , String category, Date expireDate,int quantity,double unitPrice) throws SQLException;
        boolean deleteMedicineDetails(int medicine_id);
        void updateMedicineDetails(int medicineId, String name, String brand , String category, Date expireDate,int quantity,double unitPrice);
        MedicinesDto searchMedicine(String medicine_id, String category);
        ResultSet getAllMedicines() throws Exception;
}
