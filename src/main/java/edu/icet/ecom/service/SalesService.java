package edu.icet.ecom.service;

import edu.icet.ecom.Dto.SaleDetalisDto;
import edu.icet.ecom.Dto.SalesDto;

import java.time.LocalDate;
import java.util.List;

public interface SalesService {
    int getNextSaleId();
    boolean createSale(SalesDto salesDto, List<SaleDetalisDto> details);
    List<SalesDto> getSalesBetween(LocalDate from, LocalDate to);
    boolean updateSaleBasic(int saleId, String patientName, String paymentMethod);
    boolean deleteSaleById(int saleId);
}
