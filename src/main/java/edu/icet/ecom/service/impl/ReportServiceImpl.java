package edu.icet.ecom.service.impl;

import edu.icet.ecom.Dto.ReportRowDto;
import edu.icet.ecom.Dto.ReportSummaryDto;
import edu.icet.ecom.repository.ReportRepository;
import edu.icet.ecom.repository.impl.ReportRepositoryImpl;
import edu.icet.ecom.service.ReportService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository = new ReportRepositoryImpl();

    @Override
    public List<ReportRowDto> getSalesReport(LocalDate from, LocalDate to) {
        try {
            return reportRepository.getSalesReport(from, to);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<ReportRowDto> getStockReport() {
        try {
            return reportRepository.getStockReport();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<ReportRowDto> getExpiryReport(LocalDate untilDate) {
        try {
            return reportRepository.getExpiryReport(untilDate);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<ReportRowDto> getPurchaseReport(LocalDate from, LocalDate to) {
        try {
            return reportRepository.getPurchaseReport(from, to);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public List<ReportRowDto> getProfitReport(LocalDate from, LocalDate to) {
        try {
            return reportRepository.getProfitReport(from, to);
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public ReportSummaryDto getReportSummary(LocalDate from, LocalDate to) {
        List<ReportRowDto> rows = getSalesReport(from, to);
        double revenue = rows.stream().mapToDouble(ReportRowDto::getRevenue).sum();
        double cost = rows.stream().mapToDouble(ReportRowDto::getCost).sum();
        double profit = rows.stream().mapToDouble(ReportRowDto::getProfit).sum();
        return new ReportSummaryDto(revenue, cost, profit, rows.size());
    }
}
