package edu.icet.ecom.controller.reposrtsController;

import edu.icet.ecom.Dto.ReportRowDto;
import edu.icet.ecom.service.ReportService;
import edu.icet.ecom.service.impl.ReportServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportsFormController {

    private enum ReportTab {SALES, STOCK, EXPIRY, PURCHASE, PROFIT}

    private static final String PERIOD_7_DAYS = "Last 7 days";
    private static final String PERIOD_30_DAYS = "Last 30 days";
    private static final String PERIOD_90_DAYS = "Last 90 days";
    private static final String DECIMAL_FORMAT = "%,.2f";

    private final ReportService reportService = new ReportServiceImpl();
    private final ObservableList<ReportRow> allRows = FXCollections.observableArrayList();
    private final FilteredList<ReportRow> filteredRows = new FilteredList<>(allRows, item -> true);
    private ReportTab activeTab = ReportTab.SALES;

    @FXML
    private Button btnTabExpiry;
    @FXML
    private Button btnTabProfit;
    @FXML
    private Button btnTabPurchase;
    @FXML
    private Button btnTabSales;
    @FXML
    private Button btnTabStock;
    @FXML
    private BarChart<String, Number> chartCategory;
    @FXML
    private LineChart<String, Number> chartRevenue;
    @FXML
    private ComboBox<String> cmbRevenuePeriod;
    @FXML
    private TableColumn<ReportRow, String> colRptBillNo;
    @FXML
    private TableColumn<ReportRow, String> colRptCategory;
    @FXML
    private TableColumn<ReportRow, Double> colRptCost;
    @FXML
    private TableColumn<ReportRow, LocalDate> colRptDate;
    @FXML
    private TableColumn<ReportRow, String> colRptMedicine;
    @FXML
    private TableColumn<ReportRow, Double> colRptProfit;
    @FXML
    private TableColumn<ReportRow, Integer> colRptQtySold;
    @FXML
    private TableColumn<ReportRow, Double> colRptRevenue;
    @FXML
    private TableColumn<ReportRow, Double> colRptUnitPrice;
    @FXML
    private DatePicker dpDateFrom;
    @FXML
    private DatePicker dpDateTo;
    @FXML
    private Label lblGrossProfit;
    @FXML
    private Label lblProfitMargin;
    @FXML
    private Label lblRevenueTrend;
    @FXML
    private Label lblRptPagingInfo;
    @FXML
    private Label lblTableProfTotal;
    @FXML
    private Label lblTableRevTotal;
    @FXML
    private Label lblTotalPurchases;
    @FXML
    private Label lblTotalRevenue;
    @FXML
    private Label lblTotalSales;
    @FXML
    private Pagination reportPagination;
    @FXML
    private TableView<ReportRow> tblReport;
    @FXML
    private TextField txtReportSearch;

    @FXML
    public void initialize() {
        configureTable();
        configurePeriod();
        loadReportData();
        applyFilters();
    }

    @FXML
    void btnApplyDateOnAction(ActionEvent event) {
        loadReportData();
        applyFilters();
    }

    @FXML
    void btnExportExcelOnAction(ActionEvent event) {
        exportCsv();
    }

    @FXML
    void btnExportPdfOnAction(ActionEvent event) {
        exportSummaryText();
    }

    @FXML
    void btnQuickExpiryOnAction(MouseEvent event) {
        setActiveTab(ReportTab.EXPIRY);
    }

    @FXML
    void btnQuickLowStockOnAction(MouseEvent event) {
        setActiveTab(ReportTab.STOCK);
    }

    @FXML
    void btnQuickProfitOnAction(MouseEvent event) {
        setActiveTab(ReportTab.PROFIT);
    }

    @FXML
    void btnQuickSalesOnAction(MouseEvent event) {
        setActiveTab(ReportTab.SALES);
    }

    @FXML
    void btnQuickStockOnAction(MouseEvent event) {
        setActiveTab(ReportTab.STOCK);
    }

    @FXML
    void btnQuickSupplierOnAction(MouseEvent event) {
        setActiveTab(ReportTab.PURCHASE);
    }

    @FXML
    void btnTabExpiryOnAction(ActionEvent event) {
        setActiveTab(ReportTab.EXPIRY);
    }

    @FXML
    void btnTabProfitOnAction(ActionEvent event) {
        setActiveTab(ReportTab.PROFIT);
    }

    @FXML
    void btnTabPurchaseOnAction(ActionEvent event) {
        setActiveTab(ReportTab.PURCHASE);
    }

    @FXML
    void btnTabSalesOnAction(ActionEvent event) {
        setActiveTab(ReportTab.SALES);
    }

    @FXML
    void btnTabStockOnAction(ActionEvent event) {
        setActiveTab(ReportTab.STOCK);
    }

    @FXML
    void cmbRevenuePeriodOnAction(ActionEvent event) {
        updateCharts();
    }

    @FXML
    void txtReportSearchOnKeyReleased(KeyEvent event) {
        applyFilters();
    }

    private void configureTable() {
        colRptDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colRptBillNo.setCellValueFactory(new PropertyValueFactory<>("billNumber"));
        colRptMedicine.setCellValueFactory(new PropertyValueFactory<>("medicine"));
        colRptCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colRptQtySold.setCellValueFactory(new PropertyValueFactory<>("qtySold"));
        colRptUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colRptRevenue.setCellValueFactory(new PropertyValueFactory<>("revenue"));
        colRptCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colRptProfit.setCellValueFactory(new PropertyValueFactory<>("profit"));

        tblReport.setItems(filteredRows);
        reportPagination.setPageCount(1);
    }

    private void configurePeriod() {
        cmbRevenuePeriod.setItems(FXCollections.observableArrayList(PERIOD_7_DAYS, PERIOD_30_DAYS, PERIOD_90_DAYS));
        cmbRevenuePeriod.setValue(PERIOD_30_DAYS);
    }

    private void loadReportData() {
        allRows.clear();
        LocalDate from = dpDateFrom.getValue();
        LocalDate to = dpDateTo.getValue();

        try {
            for (ReportRowDto row : loadRowsForActiveTab(from, to)) {
                allRows.add(toReportRow(row));
            }
        } catch (Exception ignored) {
            lblRptPagingInfo.setText("Failed to load report data.");
        }
    }

    private java.util.List<ReportRowDto> loadRowsForActiveTab(LocalDate from, LocalDate to) {
        switch (activeTab) {
            case SALES:
                return reportService.getSalesReport(from, to);
            case PURCHASE:
                return reportService.getPurchaseReport(from, to);
            case PROFIT:
                return reportService.getProfitReport(from, to);
            default:
                return new java.util.ArrayList<>();
        }
    }

    private ReportRow toReportRow(ReportRowDto row) {
        return new ReportRow(
                row.getDate(),
                row.getBillNumber(),
                row.getMedicine(),
                row.getCategory(),
                row.getQtySold(),
                row.getUnitPrice(),
                row.getRevenue(),
                row.getCost(),
                row.getProfit(),
                LocalDate.now().plusMonths(6)
        );
    }

    private void setActiveTab(ReportTab tab) {
        activeTab = tab;
        loadReportData();
        applyFilters();
    }

    private void applyFilters() {
        String query = txtReportSearch.getText() == null ? "" : txtReportSearch.getText().trim().toLowerCase();
        LocalDate from = dpDateFrom.getValue();
        LocalDate to = dpDateTo.getValue();

        filteredRows.setPredicate(row -> {
            boolean matchesQuery = query.isEmpty()
                    || row.getMedicine().toLowerCase().contains(query)
                    || row.getCategory().toLowerCase().contains(query)
                    || row.getBillNumber().toLowerCase().contains(query);

            boolean matchesDateFrom = from == null || !row.getDate().isBefore(from);
            boolean matchesDateTo = to == null || !row.getDate().isAfter(to);

            return matchesQuery && matchesDateFrom && matchesDateTo;
        });

        updateSummary();
        updateCharts();
    }

    private void updateSummary() {
        double totalRevenue = filteredRows.stream().mapToDouble(ReportRow::getRevenue).sum();
        double totalCost = filteredRows.stream().mapToDouble(ReportRow::getCost).sum();
        double totalProfit = filteredRows.stream().mapToDouble(ReportRow::getProfit).sum();

        lblTotalRevenue.setText(String.format(DECIMAL_FORMAT, totalRevenue));
        lblTotalSales.setText(String.valueOf(filteredRows.size()));
        lblTotalPurchases.setText(String.format(DECIMAL_FORMAT, totalCost));
        lblGrossProfit.setText(String.format(DECIMAL_FORMAT, totalProfit));
        lblProfitMargin.setText(totalRevenue == 0 ? "0.00% margin" : String.format("%.2f%% margin", (totalProfit / totalRevenue) * 100));
        lblRevenueTrend.setText(cmbRevenuePeriod.getValue() + " trend");
        lblTableRevTotal.setText(String.format("Rs " + DECIMAL_FORMAT, totalRevenue));
        lblTableProfTotal.setText(String.format("Rs " + DECIMAL_FORMAT, totalProfit));
        lblRptPagingInfo.setText("Showing " + filteredRows.size() + " records");
    }

    private void updateCharts() {
        chartCategory.getData().clear();
        chartRevenue.getData().clear();

        Map<String, Double> categoryRevenue = new LinkedHashMap<>();
        for (ReportRow row : filteredRows) {
            categoryRevenue.merge(row.getCategory(), row.getRevenue(), Double::sum);
        }

        XYChart.Series<String, Number> categorySeries = new XYChart.Series<>();
        categorySeries.setName("Revenue by Category");
        categoryRevenue.forEach((category, revenue) -> categorySeries.getData().add(new XYChart.Data<>(category, revenue)));
        chartCategory.getData().add(categorySeries);

        int days;
        switch (cmbRevenuePeriod.getValue()) {
            case PERIOD_7_DAYS:
                days = 7;
                break;
            case PERIOD_90_DAYS:
                days = 90;
                break;
            default:
                days = 30;
                break;
        }
        LocalDate startDate = LocalDate.now().minusDays((long) days - 1L);

        Map<YearMonth, Double> monthRevenue = new LinkedHashMap<>();
        for (ReportRow row : filteredRows) {
            if (!row.getDate().isBefore(startDate)) {
                monthRevenue.merge(YearMonth.from(row.getDate()), row.getRevenue(), Double::sum);
            }
        }

        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue");
        monthRevenue.forEach((month, revenue) -> revenueSeries.getData().add(new XYChart.Data<>(month.toString(), revenue)));
        chartRevenue.getData().add(revenueSeries);
    }

    private void exportCsv() {
        try {
            Path path = Path.of("report-export.csv");
            StringBuilder csv = new StringBuilder("Date,BillNo,Medicine,Category,Qty,UnitPrice,Revenue,Cost,Profit\n");
            for (ReportRow row : filteredRows) {
                csv.append(row.getDate()).append(',')
                        .append(row.getBillNumber()).append(',')
                        .append(row.getMedicine()).append(',')
                        .append(row.getCategory()).append(',')
                        .append(row.getQtySold()).append(',')
                        .append(row.getUnitPrice()).append(',')
                        .append(row.getRevenue()).append(',')
                        .append(row.getCost()).append(',')
                        .append(row.getProfit()).append('\n');
            }
            Files.writeString(path, csv.toString());
            lblRptPagingInfo.setText("CSV exported: " + path.toAbsolutePath());
        } catch (Exception e) {
            lblRptPagingInfo.setText("Failed to export CSV.");
        }
    }

    private void exportSummaryText() {
        try {
            Path path = Path.of("report-summary.txt");
            String content = "Revenue: " + lblTotalRevenue.getText() + System.lineSeparator()
                    + "Sales: " + lblTotalSales.getText() + System.lineSeparator()
                    + "Purchases: " + lblTotalPurchases.getText() + System.lineSeparator()
                    + "Profit: " + lblGrossProfit.getText();
            Files.writeString(path, content);
            lblRptPagingInfo.setText("Summary exported: " + path.toAbsolutePath());
        } catch (Exception e) {
            lblRptPagingInfo.setText("Failed to export summary.");
        }
    }
    public static class ReportRow {
        private final LocalDate date;
        private final String billNumber;
        private final String medicine;
        private final String category;
        private final int qtySold;
        private final double unitPrice;
        private final double revenue;
        private final double cost;
        private final double profit;
        private final LocalDate expiryDate;

        public ReportRow(LocalDate date, String billNumber, String medicine, String category, int qtySold, double unitPrice, double revenue, double cost, double profit, LocalDate expiryDate) {
            this.date = date;
            this.billNumber = billNumber;
            this.medicine = medicine;
            this.category = category;
            this.qtySold = qtySold;
            this.unitPrice = unitPrice;
            this.revenue = revenue;
            this.cost = cost;
            this.profit = profit;
            this.expiryDate = expiryDate;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getBillNumber() {
            return billNumber;
        }

        public String getMedicine() {
            return medicine;
        }

        public String getCategory() {
            return category;
        }

        public int getQtySold() {
            return qtySold;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public double getRevenue() {
            return revenue;
        }

        public double getCost() {
            return cost;
        }

        public double getProfit() {
            return profit;
        }

        public LocalDate getExpiryDate() {
            return expiryDate;
        }
    }
}
