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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NewSalePopupController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final MedicineService medicineService = new MedicineServiceImpl();
    private final SalesService salesService = new SalesServiceImpl();
    private final ObservableList<MedicinesDto> medicineCache = FXCollections.observableArrayList();
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    private Runnable onSaleSaved;
    private int currentSaleId;

    @FXML
    private Label lblBillNo;

    @FXML
    private TextField patientName;

    @FXML
    private TextField prescriptionNo;

    @FXML
    private TextField medicineSearchPos;

    @FXML
    private TableView<CartItem> cartTable;

    @FXML
    private TableColumn<CartItem, String> colCartName;

    @FXML
    private TableColumn<CartItem, Integer> colCartQty;

    @FXML
    private TableColumn<CartItem, Double> colCartPrice;

    @FXML
    private TableColumn<CartItem, Double> colCartTotal;

    @FXML
    private TableColumn<CartItem, String> colCartRemove;

    @FXML
    private TextField discountField;

    @FXML
    private Label lblSubtotal;

    @FXML
    private Label lblGrandTotal;

    @FXML
    private Label lblStatus;

    @FXML
    private RadioButton rbCash;

    @FXML
    private RadioButton rbCard;

    @FXML
    private RadioButton rbInsurance;

    @FXML
    public void initialize() {
        configureCartTable();
        loadMedicineCache();
        startNewSale();
    }

    public void setOnSaleSaved(Runnable onSaleSaved) {
        this.onSaleSaved = onSaleSaved;
    }

    @FXML
    void handleAddToCart(ActionEvent event) {
        MedicinesDto medicine = findMedicine(medicineSearchPos.getText());
        if (medicine == null) {
            lblStatus.setText("Medicine not found. Enter valid ID or name.");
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
        lblStatus.setText("Added: " + medicine.getName());
    }

    @FXML
    void handleClearBill(ActionEvent event) {
        cartItems.clear();
        patientName.clear();
        prescriptionNo.clear();
        discountField.setText("0");
        recalculateTotals();
        lblStatus.setText("Bill cleared.");
    }

    @FXML
    void handleConfirmSale(ActionEvent event) {
        if (cartItems.isEmpty()) {
            lblStatus.setText("Cannot confirm. Cart is empty.");
            return;
        }

        double subtotal = cartItems.stream().mapToDouble(CartItem::getLineTotal).sum();
        double discount = parseDiscountPercent();
        double grandTotal = subtotal - ((subtotal * discount) / 100.0);

        List<SaleDetalisDto> details = new ArrayList<>();
        int itemCount = 0;
        for (CartItem item : cartItems) {
            details.add(new SaleDetalisDto(0, currentSaleId, item.getMedicineId(), item.getQuantity(), item.getUnitPrice(), item.getLineTotal()));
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
            lblStatus.setText("Failed to save sale. Check database.");
            return;
        }

        if (onSaleSaved != null) {
            onSaleSaved.run();
        }

        closePopup();
    }

    @FXML
    void handleDiscount(KeyEvent event) {
        recalculateTotals();
    }

    @FXML
    void handleMedicineSearchPos(KeyEvent event) {
        MedicinesDto medicine = findMedicine(medicineSearchPos.getText());
        if (medicine != null) {
            lblStatus.setText("Match: " + medicine.getName());
        }
    }

    @FXML
    void handlePrintBill(ActionEvent event) {
        lblStatus.setText("Print queued for " + billNumberFor(currentSaleId));
    }

    @FXML
    void handleClose(ActionEvent event) {
        closePopup();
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
            lblStatus.setText("Could not preload medicines.");
        }
    }

    private void startNewSale() {
        currentSaleId = salesService.getNextSaleId();
        lblBillNo.setText("Bill #: " + billNumberFor(currentSaleId));
        discountField.setText("0");
        rbCash.setSelected(true);
        recalculateTotals();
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

    private void closePopup() {
        Stage stage = (Stage) lblBillNo.getScene().getWindow();
        stage.close();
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

