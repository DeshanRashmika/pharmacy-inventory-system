package edu.icet.ecom.service;

import edu.icet.ecom.Dto.ReportRowDto;
import edu.icet.ecom.Dto.ReportSummaryDto;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<ReportRowDto> getSalesReport(LocalDate from, LocalDate to);
    List<ReportRowDto> getStockReport();
    List<ReportRowDto> getExpiryReport(LocalDate untilDate);
    List<ReportRowDto> getPurchaseReport(LocalDate from, LocalDate to);
    List<ReportRowDto> getProfitReport(LocalDate from, LocalDate to);
    ReportSummaryDto getReportSummary(LocalDate from, LocalDate to);
}
