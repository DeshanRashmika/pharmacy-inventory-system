package edu.icet.ecom.service;

import edu.icet.ecom.Dto.MedicinesDto;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface MedicineService {
    boolean addMedicine(MedicinesDto medicinesDto) throws SQLException;
    boolean updateMedicine(MedicinesDto medicinesDto);
    boolean deleteMedicine(int medicineId);
    MedicinesDto getMedicineById(int medicineId ,String category);
    ResultSet getAllMedicines();
}
