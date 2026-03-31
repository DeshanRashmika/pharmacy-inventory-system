package edu.icet.ecom.controller.salesController;

import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.Dto.SaleDetalisDto;
import edu.icet.ecom.Dto.SalesDto;
import edu.icet.ecom.service.MedicineService;
import edu.icet.ecom.service.SalesService;
import edu.icet.ecom.service.impl.MedicineServiceImpl;
import edu.icet.ecom.service.impl.SalesServiceImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SalesFormController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final MedicineService medicineService = new MedicineServiceImpl();
    private final SalesService salesService = new SalesServiceImpl();

    private final ObservableList<MedicinesDto> medicineCache = FXCollections.observableArrayList();
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final ObservableList<SalesDto> salesHistory = FXCollections.observableArrayList();

    private int currentSaleId;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private TableColumn<SalesDto, String> colBillNo;

    @FXML
    private TableColumn<CartItem, String> colCartName;

    @FXML
    private TableColumn<CartItem, Double> colCartPrice;

    @FXML
    private TableColumn<CartItem, Integer> colCartQty;

    @FXML
    private TableColumn<CartItem, String> colCartRemove;

    @FXML
    private TableColumn<CartItem, Double> colCartTotal;

    @FXML
    private TableColumn<SalesDto, Integer> colItems;

    @FXML
    private TableColumn<SalesDto, String> colPatient;

    @FXML
    private TableColumn<SalesDto, String> colPayMethod;

    @FXML
    private TableColumn<SalesDto, String> colSaleActions;

    @FXML
    private TableColumn<SalesDto, LocalDate> colSaleDate;

    @FXML
    private TableColumn<SalesDto, String> colSaleTime;

    @FXML
    private TableColumn<SalesDto, Double> colSaleTotal;

    @FXML
    private DatePicker dateFrom;

    @FXML
    private DatePicker dateTo;

    @FXML
    private TextField discountField;

    @FXML
    private Label lblAvgBill;

    @FXML
    private Label lblBillNo;

    @FXML
    private Label lblGrandTotal;

    @FXML
    private Label lblMonthRevenue;

    @FXML
    private Label lblSalesPaging;

    @FXML
    private Label lblSubtotal;

    @FXML
    private Label lblTodayRevenue;

    @FXML
    private Label lblTodayTxn;

    @FXML
    private TextField medicineSearchPos;

    @FXML
    private TextField patientName;

    @FXML
    private TextField prescriptionNo;

    @FXML
    private RadioButton rbCard;

    @FXML
    private RadioButton rbCash;

    @FXML
    private RadioButton rbInsurance;

    @FXML
    private TableView<SalesDto> salesHistoryTable;

    @FXML
    private Pagination salesPagination;

    @FXML
    public void initialize() {
        loadMedicineCache();
        configureHistoryTable();
        refreshHistory(null, null);
    }

    @FXML
    void handleAddToCart(ActionEvent event) {
        MedicinesDto medicine = findMedicine(medicineSearchPos.getText());
        if (medicine == null) {
            lblSalesPaging.setText("Medicine not found. Enter a valid ID or name.");
            return;
        }

        CartItem existing = cartItems.stream()
                .filter(item -> item.getMedicineId() == medicine.getMedicineId())
                .findFirst()
                .orElse(null);

        if (existing == null) {
            cartItems.add(new CartItem(medicine.getMedicineId(), medicine.getName(), 1, medicine.getUnitPrice()));
        } else {
            existing.setQuantity(existing.getQuantity() + 1);
            cartTable.refresh();
        }

        medicineSearchPos.clear();
        recalculateTotals();
        lblSalesPaging.setText("Added to cart: " + medicine.getName());
    }

    @FXML
    void handleClearBill(ActionEvent event) {
        cartItems.clear();
        patientName.clear();
        prescriptionNo.clear();
        discountField.setText("0");
        recalculateTotals();
        lblSalesPaging.setText("Current bill cleared.");
    }

    @FXML
    void handleConfirmSale(ActionEvent event) {
        if (cartItems.isEmpty()) {
            lblSalesPaging.setText("Cannot confirm sale. Cart is empty.");
            return;
        }

        double subtotal = cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
        double discount = parseDiscountPercent();
        double grandTotal = subtotal - ((subtotal * discount) / 100.0);

        List<SaleDetalisDto> details = new ArrayList<>();
        int itemCount = 0;
        for (CartItem item : cartItems) {
            details.add(new SaleDetalisDto(
                    0,
                    currentSaleId,
                    item.getMedicineId(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal()
            ));
            itemCount += item.getQuantity();
        }

        SalesDto sale = new SalesDto(
                currentSaleId,
                billNumberFor(currentSaleId),
                patientName.getText() == null || patientName.getText().isBlank() ? "Walk-in" : patientName.getText().trim(),
                LocalDate.now(),
                LocalTime.now().format(TIME_FORMAT),
                itemCount,
                grandTotal,
                selectedPaymentMethod(),
                1
        );

        boolean created = salesService.createSale(sale, details);
        if (!created) {
            lblSalesPaging.setText("Failed to save sale. Check database connection.");
            return;
        }

        lblSalesPaging.setText("Sale confirmed: " + sale.getBillNumber());
        startNewSale();
        refreshHistory(null, null);
    }

    @FXML
    void handleDateFilter(ActionEvent event) {
        LocalDate from = dateFrom.getValue();
        LocalDate to = dateTo.getValue();
        if (from != null && to != null && from.isAfter(to)) {
            lblSalesPaging.setText("Invalid date range. 'From' date is after 'To' date.");
            return;
        }
        refreshHistory(from, to);
    }

    @FXML
    void handleDiscount(KeyEvent event) {
        recalculateTotals();
    }

    @FXML
    void handleExport(ActionEvent event) {
        try {
            Path path = Path.of("sales-export.csv");
            StringBuilder csv = new StringBuilder("BillNumber,Patient,Date,Time,Items,Total,Payment\n");
            for (SalesDto sale : salesHistory) {
                csv.append(sale.getBillNumber()).append(',')
                        .append(sale.getPatientName()).append(',')
                        .append(sale.getSaleDate()).append(',')
                        .append(sale.getSaleTime()).append(',')
                        .append(sale.getItemCount()).append(',')
                        .append(sale.getTotalAmount()).append(',')
                        .append(sale.getPaymentMethod()).append('\n');
            }
            Files.writeString(path, csv.toString());
            lblSalesPaging.setText("Sales exported to " + path.toAbsolutePath());
        } catch (Exception e) {
            lblSalesPaging.setText("Failed to export sales.");
        }
    }

    @FXML
    void handleMedicineSearchPos(KeyEvent event) {
        String query = medicineSearchPos.getText();
        if (query == null || query.isBlank()) {
            return;
        }
        MedicinesDto medicine = findMedicine(query);
        if (medicine != null) {
            lblSalesPaging.setText("Match: " + medicine.getName() + " (Rs " + formatAmount(medicine.getUnitPrice()) + ")");
        }
    }

    @FXML
    void handleNavDashboard(ActionEvent event) {
        lblSalesPaging.setText("Use left menu in dashboard to navigate.");
    }

    @FXML
    void handleNavInventory(ActionEvent event) {
        lblSalesPaging.setText("Use left menu in dashboard to navigate.");
    }

    @FXML
    void handleNavReports(ActionEvent event) {
        lblSalesPaging.setText("Use left menu in dashboard to navigate.");
    }

    @FXML
    void handleNavSales(ActionEvent event) {
        lblSalesPaging.setText("Already on Sales & POS page.");
    }

    @FXML
    void handleNavSuppliers(ActionEvent event) {
        lblSalesPaging.setText("Use left menu in dashboard to navigate.");
    }

    @FXML
    void handleNewSale(ActionEvent event) {
        openNewSalePopup();
    }

    @FXML
    void handlePrintBill(ActionEvent event) {
        lblSalesPaging.setText("Print queued for " + billNumberFor(currentSaleId));
    }

    private void configureCartTable() {
        colCartName.setCellValueFactory(new PropertyValueFactory<>("medicineName"));
        colCartQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colCartPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colCartTotal.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getLineTotal()));

        colCartRemove.setCellFactory(col -> new TableCell<>() {
            private final Button removeButton = new Button("X");

            {
                removeButton.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    cartItems.remove(item);
                    recalculateTotals();
                });
                removeButton.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-size: 11px;");
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeButton);
                setText(null);
            }
        });

        cartTable.setItems(cartItems);
    }

    private void configureHistoryTable() {
        colBillNo.setCellValueFactory(new PropertyValueFactory<>("billNumber"));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colSaleDate.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        colSaleTime.setCellValueFactory(new PropertyValueFactory<>("saleTime"));
        colItems.setCellValueFactory(new PropertyValueFactory<>("itemCount"));
        colSaleTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colPayMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        colSaleActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnUpdate = new Button("✎");
            private final Button btnDelete = new Button("🗑");
            private final HBox actions = new HBox(6, btnUpdate, btnDelete);

            {
                actions.setAlignment(Pos.CENTER);
                btnUpdate.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4;");
                btnDelete.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4; -fx-text-fill: #e53935;");

                btnUpdate.setOnAction(event -> {
                    SalesDto sale = getTableView().getItems().get(getIndex());
                    updateSaleFromAction(sale);
                });

                btnDelete.setOnAction(event -> {
                    SalesDto sale = getTableView().getItems().get(getIndex());
                    deleteSaleFromAction(sale);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
                setText(null);
            }
        });

        salesHistoryTable.setItems(salesHistory);
        salesPagination.setPageCount(1);
    }

    private void updateSaleFromAction(SalesDto sale) {
        TextInputDialog patientDialog = new TextInputDialog(sale.getPatientName());
        patientDialog.setTitle("Update Sale");
        patientDialog.setHeaderText("Update patient for " + sale.getBillNumber());
        patientDialog.setContentText("Patient:");

        Optional<String> patientResult = patientDialog.showAndWait();
        if (patientResult.isEmpty()) {
            return;
        }

        ChoiceDialog<String> paymentDialog = new ChoiceDialog<>(sale.getPaymentMethod(), "Cash", "Card", "Insurance");
        paymentDialog.setTitle("Update Payment");
        paymentDialog.setHeaderText("Select payment method");
        paymentDialog.setContentText("Payment:");

        Optional<String> paymentResult = paymentDialog.showAndWait();
        if (paymentResult.isEmpty()) {
            return;
        }

        boolean updated = salesService.updateSaleBasic(sale.getSaleId(), patientResult.get().trim(), paymentResult.get());
        if (updated) {
            refreshHistory(dateFrom.getValue(), dateTo.getValue());
            lblSalesPaging.setText("Updated: " + sale.getBillNumber());
        } else {
            lblSalesPaging.setText("Update failed for " + sale.getBillNumber());
        }
    }

    private void deleteSaleFromAction(SalesDto sale) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete sale " + sale.getBillNumber() + "?",
                ButtonType.YES,
                ButtonType.NO);
        confirm.setTitle("Delete Sale");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) {
            return;
        }

        boolean deleted = salesService.deleteSaleById(sale.getSaleId());
        if (deleted) {
            refreshHistory(dateFrom.getValue(), dateTo.getValue());
            lblSalesPaging.setText("Deleted: " + sale.getBillNumber());
        } else {
            lblSalesPaging.setText("Delete failed for " + sale.getBillNumber());
        }
    }

    private void loadMedicineCache() {
        medicineCache.clear();
        ResultSet rs = medicineService.getAllMedicines();
        if (rs == null) {
            return;
        }

        try (rs) {
            while (rs.next()) {
                medicineCache.add(new MedicinesDto(
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getString("category"),
                        rs.getDate("expiry_date"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price")
                ));
            }
        } catch (Exception ignored) {
            lblSalesPaging.setText("Could not preload medicines.");
        }
    }

    private void startNewSale() {
        currentSaleId = salesService.getNextSaleId();
        lblBillNo.setText("Bill #: " + billNumberFor(currentSaleId));
        cartItems.clear();
        patientName.clear();
        prescriptionNo.clear();
        medicineSearchPos.clear();
        discountField.setText("0");
        if (!rbCash.isSelected() && !rbCard.isSelected() && !rbInsurance.isSelected()) {
            rbCash.setSelected(true);
        }
        recalculateTotals();
    }

    private void refreshHistory(LocalDate from, LocalDate to) {
        salesHistory.setAll(salesService.getSalesBetween(from, to));
        salesHistory.sort(Comparator.comparing(SalesDto::getSaleDate).reversed());
        updateSummaryCards();
        lblSalesPaging.setText("Showing " + salesHistory.size() + " sales record(s).");
    }

    private void updateSummaryCards() {
        LocalDate now = LocalDate.now();

        double todayRevenue = salesHistory.stream()
                .filter(sale -> now.equals(sale.getSaleDate()))
                .mapToDouble(SalesDto::getTotalAmount)
                .sum();

        long todayTxn = salesHistory.stream()
                .filter(sale -> now.equals(sale.getSaleDate()))
                .count();

        double monthRevenue = salesHistory.stream()
                .filter(sale -> sale.getSaleDate() != null
                        && sale.getSaleDate().getYear() == now.getYear()
                        && sale.getSaleDate().getMonthValue() == now.getMonthValue())
                .mapToDouble(SalesDto::getTotalAmount)
                .sum();

        double avgBill = salesHistory.stream().mapToDouble(SalesDto::getTotalAmount).average().orElse(0.0);

        lblTodayRevenue.setText(formatAmount(todayRevenue));
        lblTodayTxn.setText(String.valueOf(todayTxn));
        lblMonthRevenue.setText(formatAmount(monthRevenue));
        lblAvgBill.setText(formatAmount(avgBill));
    }

    private void recalculateTotals() {
        double subtotal = cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
        double discount = parseDiscountPercent();
        double grandTotal = subtotal - ((subtotal * discount) / 100.0);

        lblSubtotal.setText("Rs " + formatAmount(subtotal));
        lblGrandTotal.setText("Rs " + formatAmount(grandTotal));
    }

    private double parseDiscountPercent() {
        try {
            String raw = discountField.getText() == null ? "0" : discountField.getText().trim();
            double value = Double.parseDouble(raw);
            if (value < 0) {
                discountField.setText("0");
                return 0;
            }
            if (value > 100) {
                discountField.setText("100");
                return 100;
            }
            return value;
        } catch (Exception e) {
            discountField.setText("0");
            return 0;
        }
    }

    private String selectedPaymentMethod() {
        if (rbCard.isSelected()) {
            return "Card";
        }
        if (rbInsurance.isSelected()) {
            return "Insurance";
        }
        return "Cash";
    }

    private MedicinesDto findMedicine(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }

        String normalized = input.trim().toLowerCase();
        for (MedicinesDto medicine : medicineCache) {
            if (String.valueOf(medicine.getMedicineId()).equals(normalized)) {
                return medicine;
            }
            if (medicine.getName() != null && medicine.getName().toLowerCase().contains(normalized)) {
                return medicine;
            }
        }
        return null;
    }

    private String billNumberFor(int saleId) {
        return "B-" + LocalDate.now().getYear() + "-" + String.format("%04d", saleId);
    }

    private String formatAmount(double value) {
        return String.format("%,.2f", value);
    }

    private void openNewSalePopup() {
        try {
            URL resource = getClass().getResource("/view/newSalePopup.fxml");
            if (resource == null) {
                lblSalesPaging.setText("newSalePopup.fxml not found.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            NewSalePopupController controller = loader.getController();
            controller.setOnSaleSaved(() -> {
                loadMedicineCache();
                refreshHistory(dateFrom.getValue(), dateTo.getValue());
            });

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("New Sale");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            lblSalesPaging.setText("Failed to open New Sale popup.");
        }
    }

    public static class CartItem {
        private final int medicineId;
        private final String medicineName;
        private int quantity;
        private final double unitPrice;

        public CartItem(int medicineId, String medicineName, int quantity, double unitPrice) {
            this.medicineId = medicineId;
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public int getMedicineId() {
            return medicineId;
        }

        public String getMedicineName() {
            return medicineName;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public double getLineTotal() {
            return quantity * unitPrice;
        }
    }
}
