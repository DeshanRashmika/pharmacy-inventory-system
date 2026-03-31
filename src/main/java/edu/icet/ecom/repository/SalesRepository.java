package edu.icet.ecom.repository;

import edu.icet.ecom.Dto.SaleDetalisDto;
import edu.icet.ecom.Dto.SalesDto;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface SalesRepository {
    int getNextSaleId() throws SQLException;
    boolean createSale(SalesDto salesDto, List<SaleDetalisDto> details) throws SQLException;
    List<SalesDto> getSalesBetween(LocalDate from, LocalDate to) throws SQLException;
    boolean updateSaleBasic(int saleId, String patientName, String paymentMethod) throws SQLException;
    boolean deleteSaleById(int saleId) throws SQLException;
}
