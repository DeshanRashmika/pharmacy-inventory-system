package edu.icet.ecom.controller.inventoryController;

import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.service.MedicineService;
import edu.icet.ecom.service.impl.MedicineServiceImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

import java.net.URL;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Optional;

public class inventoryFormController {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final MedicineService medicineService = new MedicineServiceImpl();
    private final ObservableList<MedicinesDto> allMedicines = FXCollections.observableArrayList();
    private final FilteredList<MedicinesDto> filteredMedicines = new FilteredList<>(allMedicines, medicine -> true);

    @FXML
    private TableColumn<MedicinesDto, String> colActions;

    @FXML
    private TableColumn<MedicinesDto, String> colBatch;

    @FXML
    private TableColumn<MedicinesDto, String> colCategory;

    @FXML
    private TableColumn<MedicinesDto, java.sql.Date> colExpDate;

    @FXML
    private TableColumn<MedicinesDto, String> colGeneric;

    @FXML
    private TableColumn<MedicinesDto, Integer> colMedId;

    @FXML
    private TableColumn<MedicinesDto, String> colMedName;

    @FXML
    private TableColumn<MedicinesDto, Integer> colQtyInStock;

    @FXML
    private TableColumn<MedicinesDto, Integer> colReorderLvl;

    @FXML
    private TableColumn<MedicinesDto, String> colStatus;

    @FXML
    private TableColumn<MedicinesDto, Double> colUnitPrice;

    @FXML
    private ComboBox<String> filterCategory;

    @FXML
    private ComboBox<String> filterExpiry;

    @FXML
    private ComboBox<String> filterStatus;

    @FXML
    private TableView<MedicinesDto> inventoryTable;

    @FXML
    private Label lblExpiring;

    @FXML
    private Label lblInStock;

    @FXML
    private Label lblLowStock;

    @FXML
    private Label lblPagingInfo;

    @FXML
    private Label lblRecordCount;

    @FXML
    private Label lblTotal;

    @FXML
    private ComboBox<String> rowsPerPage;

    @FXML
    private javafx.scene.control.TextField searchField;

    @FXML
    private Pagination tablePagination;

    @FXML
    private ToggleButton toggleExpired;

    @FXML
    private ToggleButton toggleLow;

    @FXML
    public void initialize() {
        configureFilters();
        configureTable();
        loadInventory();
    }

    @FXML
    void handleAddMedicine(ActionEvent event) {
        openAddMedicineDialog();
    }

    @FXML
    void handleCategoryFilter(ActionEvent event) {
        applyFilters();
    }

    @FXML
    void handleClearFilters(ActionEvent event) {
        searchField.clear();
        filterCategory.setValue("All Categories");
        filterStatus.setValue("All Status");
        filterExpiry.setValue("All");
        toggleExpired.setSelected(false);
        toggleLow.setSelected(false);
        applyFilters();
    }

    @FXML
    void handleExpiryFilter(ActionEvent event) {
        applyFilters();
    }

    @FXML
    void handleExport(ActionEvent event) {
        lblPagingInfo.setText("Export is not implemented yet.");
    }

    @FXML
    void handleImport(ActionEvent event) {
        lblPagingInfo.setText("Import is not implemented yet.");
    }

    @FXML
    void handleNavDashboard(ActionEvent event) {
        // Navigation handled by dashboard container.
    }

    @FXML
    void handleNavInventory(ActionEvent event) {
        // Already on inventory page.
    }

    @FXML
    void handleNavReports(ActionEvent event) {
        // Navigation handled by dashboard container.
    }

    @FXML
    void handleNavSales(ActionEvent event) {
        // Navigation handled by dashboard container.
    }

    @FXML
    void handleNavSuppliers(ActionEvent event) {
        // Navigation handled by dashboard container.
    }

    @FXML
    void handleSearch(KeyEvent event) {
        applyFilters();
    }

    @FXML
    void handleStatusFilter(ActionEvent event) {
        applyFilters();
    }

    @FXML
    void handleToggleExpired(ActionEvent event) {
        applyFilters();
    }

    @FXML
    void handleToggleLowStock(ActionEvent event) {
        applyFilters();
    }

    private void configureFilters() {
        filterCategory.setItems(FXCollections.observableArrayList("All Categories", "Tablet", "Capsule", "Syrup", "Injection", "Cream", "Drops", "Other"));
        filterCategory.setValue("All Categories");

        filterStatus.setItems(FXCollections.observableArrayList("All Status", "In Stock", "Low Stock", "Expired"));
        filterStatus.setValue("All Status");

        filterExpiry.setItems(FXCollections.observableArrayList("All", "Expiring in 30 days", "Expired"));
        filterExpiry.setValue("All");

        rowsPerPage.setItems(FXCollections.observableArrayList("25 rows"));
        rowsPerPage.setValue("25 rows");

        tablePagination.setPageCount(1);
        tablePagination.setCurrentPageIndex(0);
    }

    private void configureTable() {
        colMedId.setCellValueFactory(new PropertyValueFactory<>("medicineId"));
        colMedName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colGeneric.setCellValueFactory(new PropertyValueFactory<>("brand"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colBatch.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>("-") );
        colExpDate.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colQtyInStock.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colReorderLvl.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(LOW_STOCK_THRESHOLD));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colStatus.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getStockStatus(cell.getValue())));
        colActions.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>("View"));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnUpdate = new Button("✎");
            private final Button btnDelete = new Button("🗑");
            private final javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(6, btnUpdate, btnDelete);

            {
                actions.setAlignment(Pos.CENTER);
                btnUpdate.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4;");
                btnDelete.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4; -fx-text-fill: #e53935;");

                btnUpdate.setOnAction(event -> {
                    MedicinesDto medicine = getTableView().getItems().get(getIndex());
                    updateMedicineRow(medicine);
                });

                btnDelete.setOnAction(event -> {
                    MedicinesDto medicine = getTableView().getItems().get(getIndex());
                    deleteMedicineRow(medicine);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
                setText(null);
            }
        });

        inventoryTable.setItems(filteredMedicines);
    }

    private void loadInventory() {
        allMedicines.clear();

        ResultSet resultSet = medicineService.getAllMedicines();
        if (resultSet == null) {
            refreshSummary();
            return;
        }

        try (resultSet) {
            while (resultSet.next()) {
                allMedicines.add(new MedicinesDto(
                        resultSet.getInt("medicine_id"),
                        resultSet.getString("name"),
                        resultSet.getString("brand"),
                        resultSet.getString("category"),
                        resultSet.getDate("expiry_date"),
                        resultSet.getInt("quantity"),
                        resultSet.getDouble("unit_price")
                ));
            }
        } catch (Exception e) {
            lblPagingInfo.setText("Failed to load inventory.");
        }

        applyFilters();
    }

    private void applyFilters() {
        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String selectedCategory = filterCategory.getValue();
        String selectedStatus = filterStatus.getValue();
        String expiryFilter = filterExpiry.getValue();
        boolean onlyLowStock = toggleLow.isSelected();
        boolean onlyExpired = toggleExpired.isSelected();

        LocalDate today = LocalDate.now();
        LocalDate next30Days = today.plusDays(30);

        filteredMedicines.setPredicate(medicine -> {
            boolean matchesSearch = search.isEmpty()
                    || String.valueOf(medicine.getMedicineId()).contains(search)
                    || safe(medicine.getName()).contains(search)
                    || safe(medicine.getBrand()).contains(search);

            boolean matchesCategory = "All Categories".equals(selectedCategory)
                    || safe(medicine.getCategory()).equalsIgnoreCase(selectedCategory);

            String status = getStockStatus(medicine);
            boolean matchesStatus = "All Status".equals(selectedStatus) || status.equalsIgnoreCase(selectedStatus);

            boolean matchesExpiry = true;
            if ("Expiring in 30 days".equals(expiryFilter)) {
                matchesExpiry = medicine.getExpiryDate() != null
                        && !medicine.getExpiryDate().toLocalDate().isBefore(today)
                        && !medicine.getExpiryDate().toLocalDate().isAfter(next30Days);
            } else if ("Expired".equals(expiryFilter)) {
                matchesExpiry = medicine.getExpiryDate() != null
                        && medicine.getExpiryDate().toLocalDate().isBefore(today);
            }

            boolean matchesLowToggle = !onlyLowStock || medicine.getQuantity() <= LOW_STOCK_THRESHOLD;
            boolean matchesExpiredToggle = !onlyExpired || (medicine.getExpiryDate() != null
                    && medicine.getExpiryDate().toLocalDate().isBefore(today));

            return matchesSearch && matchesCategory && matchesStatus && matchesExpiry && matchesLowToggle && matchesExpiredToggle;
        });

        refreshSummary();
    }

    private void refreshSummary() {
        int total = allMedicines.size();
        int inStock = (int) allMedicines.stream().filter(m -> m.getQuantity() > LOW_STOCK_THRESHOLD).count();
        int lowStock = (int) allMedicines.stream().filter(m -> m.getQuantity() <= LOW_STOCK_THRESHOLD).count();
        LocalDate alertDate = LocalDate.now().plusDays(30);
        int expiring = (int) allMedicines.stream()
                .filter(m -> m.getExpiryDate() != null)
                .filter(m -> !m.getExpiryDate().toLocalDate().isAfter(alertDate))
                .count();

        lblTotal.setText(String.valueOf(total));
        lblInStock.setText(String.valueOf(inStock));
        lblLowStock.setText(String.valueOf(lowStock));
        lblExpiring.setText(String.valueOf(expiring));
        lblRecordCount.setText("(" + filteredMedicines.size() + " records)");
        lblPagingInfo.setText("Showing " + filteredMedicines.size() + " of " + total + " results");
    }

    private String getStockStatus(MedicinesDto medicine) {
        if (medicine.getExpiryDate() != null && medicine.getExpiryDate().toLocalDate().isBefore(LocalDate.now())) {
            return "Expired";
        }
        if (medicine.getQuantity() <= LOW_STOCK_THRESHOLD) {
            return "Low Stock";
        }
        return "In Stock";
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private void openAddMedicineDialog() {
        URL resource = getClass().getResource("/view/addMedicine.fxml");
        if (resource == null) {
            lblPagingInfo.setText("addMedicine.fxml not found.");
            return;
        }

        try {
            Parent root = FXMLLoader.load(resource);
            Stage stage = new Stage();
            stage.setTitle("Add Medicine");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            loadInventory();
        } catch (Exception e) {
            lblPagingInfo.setText("Failed to open add medicine form.");
        }
    }

    private void updateMedicineRow(MedicinesDto medicine) {
        TextInputDialog nameDialog = new TextInputDialog(medicine.getName());
        nameDialog.setTitle("Update Medicine");
        nameDialog.setHeaderText("Edit medicine " + medicine.getMedicineId());
        nameDialog.setContentText("Name:");

        Optional<String> nameResult = nameDialog.showAndWait();
        if (nameResult.isEmpty()) {
            return;
        }

        TextInputDialog qtyDialog = new TextInputDialog(String.valueOf(medicine.getQuantity()));
        qtyDialog.setTitle("Update Medicine");
        qtyDialog.setHeaderText("Update quantity");
        qtyDialog.setContentText("Quantity:");

        Optional<String> qtyResult = qtyDialog.showAndWait();
        if (qtyResult.isEmpty()) {
            return;
        }

        TextInputDialog priceDialog = new TextInputDialog(String.valueOf(medicine.getUnitPrice()));
        priceDialog.setTitle("Update Medicine");
        priceDialog.setHeaderText("Update unit price");
        priceDialog.setContentText("Unit Price:");

        Optional<String> priceResult = priceDialog.showAndWait();
        if (priceResult.isEmpty()) {
            return;
        }

        try {
            int qty = Integer.parseInt(qtyResult.get().trim());
            double price = Double.parseDouble(priceResult.get().trim());

            MedicinesDto updated = new MedicinesDto(
                    medicine.getMedicineId(),
                    nameResult.get().trim(),
                    medicine.getBrand(),
                    medicine.getCategory(),
                    medicine.getExpiryDate(),
                    qty,
                    price
            );

            boolean ok = medicineService.updateMedicine(updated);
            if (!ok) {
                lblPagingInfo.setText("Update failed.");
                return;
            }

            loadInventory();
            lblPagingInfo.setText("Updated medicine " + medicine.getMedicineId());
        } catch (NumberFormatException ex) {
            lblPagingInfo.setText("Invalid number format for qty/price.");
        }
    }

    private void deleteMedicineRow(MedicinesDto medicine) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete medicine " + medicine.getName() + "?",
                ButtonType.YES,
                ButtonType.NO);
        confirm.setTitle("Delete Medicine");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) {
            return;
        }

        boolean ok = medicineService.deleteMedicine(medicine.getMedicineId());
        if (ok) {
            loadInventory();
            lblPagingInfo.setText("Deleted medicine " + medicine.getMedicineId());
        } else {
            lblPagingInfo.setText("Delete failed.");
        }
    }
}
