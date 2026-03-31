package edu.icet.ecom.service.impl;

import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.repository.MediceineRepository;
import edu.icet.ecom.repository.impl.MedicineRepositoryImpl;
import edu.icet.ecom.service.MedicineService;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MedicineServiceImpl implements MedicineService {
    private final MediceineRepository mediceineRepository = new MedicineRepositoryImpl();

    @Override
    public boolean addMedicine(MedicinesDto medicinesDto) throws SQLException {
        mediceineRepository.addMedicineDetails(
                medicinesDto.getMedicineId(),
                medicinesDto.getName(),
                medicinesDto.getBrand(),
                medicinesDto.getCategory(),
                medicinesDto.getExpiryDate(),
                medicinesDto.getQuantity(),
                medicinesDto.getUnitPrice()
        );
        return true;
    }

    @Override
    public boolean updateMedicine(MedicinesDto medicinesDto) {
        mediceineRepository.updateMedicineDetails(
                medicinesDto.getMedicineId(),
                medicinesDto.getName(),
                medicinesDto.getBrand(),
                medicinesDto.getCategory(),
                medicinesDto.getExpiryDate(),
                medicinesDto.getQuantity(),
                medicinesDto.getUnitPrice()
        );
        return true;
    }

    @Override
    public boolean deleteMedicine(int medicineId) {
        return mediceineRepository.deleteMedicineDetails(medicineId);
    }

    @Override
    public MedicinesDto getMedicineById(int medicineId, String category) {
        return mediceineRepository.searchMedicine(String.valueOf(medicineId), category);
    }

    @Override
    public ResultSet getAllMedicines() {
        try {
            return mediceineRepository.getAllMedicines();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
