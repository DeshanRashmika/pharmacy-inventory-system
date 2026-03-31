package edu.icet.ecom.service.impl;

import edu.icet.ecom.Dto.SaleDetalisDto;
import edu.icet.ecom.Dto.SalesDto;
import edu.icet.ecom.repository.SalesRepository;
import edu.icet.ecom.repository.impl.SalesRepositoryImpl;
import edu.icet.ecom.service.SalesService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class SalesServiceImpl implements SalesService {

    private final SalesRepository salesRepository = new SalesRepositoryImpl();

    @Override
    public int getNextSaleId() {
        try {
            return salesRepository.getNextSaleId();
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    @Override
    public boolean createSale(SalesDto salesDto, List<SaleDetalisDto> details) {
        try {
            return salesRepository.createSale(salesDto, details);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<SalesDto> getSalesBetween(LocalDate from, LocalDate to) {
        try {
            return salesRepository.getSalesBetween(from, to);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public boolean updateSaleBasic(int saleId, String patientName, String paymentMethod) {
        try {
            return salesRepository.updateSaleBasic(saleId, patientName, paymentMethod);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteSaleById(int saleId) {
        try {
            return salesRepository.deleteSaleById(saleId);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
