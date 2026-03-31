package edu.icet.ecom.repository;

import edu.icet.ecom.Dto.ReportRowDto;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ReportRepository {
    List<ReportRowDto> getSalesReport(LocalDate from, LocalDate to) throws SQLException;
    List<ReportRowDto> getStockReport() throws SQLException;
    List<ReportRowDto> getExpiryReport(LocalDate untilDate) throws SQLException;
    List<ReportRowDto> getPurchaseReport(LocalDate from, LocalDate to) throws SQLException;
    List<ReportRowDto> getProfitReport(LocalDate from, LocalDate to) throws SQLException;
}
