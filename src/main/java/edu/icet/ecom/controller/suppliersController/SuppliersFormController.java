package edu.icet.ecom.controller.suppliersController;

import edu.icet.ecom.Dto.PurchaseOrderDto;
import edu.icet.ecom.Dto.SupplierDto;
import edu.icet.ecom.service.SupplierService;
import edu.icet.ecom.service.impl.SupplierServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;

import java.time.LocalDate;
import java.util.Optional;

public class SuppliersFormController {

    private final SupplierService supplierService = new SupplierServiceImpl();

    private final ObservableList<SupplierRow> allSuppliers = FXCollections.observableArrayList();
    private final FilteredList<SupplierRow> filteredSuppliers = new FilteredList<>(allSuppliers, supplier -> true);

    private final ObservableList<PurchaseOrderRow> allOrders = FXCollections.observableArrayList();
    private final FilteredList<PurchaseOrderRow> filteredOrders = new FilteredList<>(allOrders, order -> true);

    @FXML
    private TableColumn<SupplierRow, String> colContact;
    @FXML
    private TableColumn<SupplierRow, String> colEmail;
    @FXML
    private TableColumn<SupplierRow, String> colPhone;
    @FXML
    private TableColumn<PurchaseOrderRow, Double> colPoAmount;
    @FXML
    private TableColumn<PurchaseOrderRow, LocalDate> colPoDate;
    @FXML
    private TableColumn<PurchaseOrderRow, String> colPoNum;
    @FXML
    private TableColumn<PurchaseOrderRow, String> colPoStatus;
    @FXML
    private TableColumn<PurchaseOrderRow, String> colPoSupp;
    @FXML
    private TableColumn<SupplierRow, String> colSuppActions;
    @FXML
    private TableColumn<SupplierRow, Integer> colSuppId;
    @FXML
    private TableColumn<SupplierRow, String> colSuppName;
    @FXML
    private TableColumn<SupplierRow, String> colSuppStatus;
    @FXML
    private Label lblActiveSuppliers;
    @FXML
    private Label lblMonthlySpend;
    @FXML
    private Label lblPendingOrders;
    @FXML
    private Label lblTotalSuppliers;
    @FXML
    private TableView<PurchaseOrderRow> ordersTable;
    @FXML
    private ComboBox<String> poStatusFilter;
    @FXML
    private TextField supplierSearch;
    @FXML
    private TableView<SupplierRow> suppliersTable;

    @FXML
    public void initialize() {
        configureTables();
        configureFilter();
        loadFromDatabase();
        refreshStats();
    }

    @FXML
    void handleAddSupplier(ActionEvent event) {
        try {
            int nextId = supplierService.getNextSupplierId();
            SupplierDto supplier = new SupplierDto(
                    nextId,
                    "Supplier " + nextId,
                    "Contact " + nextId,
                    "07" + String.format("%08d", nextId),
                    "supplier" + nextId + "@mail.com",
                    "Address not set",
                    "Active",
                    LocalDate.now()
            );

            if (supplierService.addSupplier(supplier)) {
                loadSuppliers();
                refreshStats();
            }
        } catch (Exception ex) {
            showError("Failed to add supplier.");
        }
    }

    @FXML
    void handleNavDashboard(ActionEvent event) {
        suppliersTable.requestFocus();
    }

    @FXML
    void handleNavInventory(ActionEvent event) {
        suppliersTable.requestFocus();
    }

    @FXML
    void handleNavReports(ActionEvent event) {
        ordersTable.requestFocus();
    }

    @FXML
    void handleNavSales(ActionEvent event) {
        ordersTable.requestFocus();
    }

    @FXML
    void handleNavSuppliers(ActionEvent event) {
        suppliersTable.requestFocus();
    }

    @FXML
    void handleNewOrder(ActionEvent event) {
        SupplierRow selectedSupplier = suppliersTable.getSelectionModel().getSelectedItem();
        if (selectedSupplier == null) {
            showError("Select a supplier before creating an order.");
            return;
        }

        String poNumber = "PO-" + System.currentTimeMillis();
        double amount = 5000 + (allOrders.size() * 750.0);

        PurchaseOrderDto order = new PurchaseOrderDto(
                poNumber,
                selectedSupplier.getSupplierId(),
                selectedSupplier.getSupplierName(),
                LocalDate.now(),
                amount,
                "Pending"
        );

        if (supplierService.addPurchaseOrder(order)) {
            loadOrders();
            applyPoFilter();
            refreshStats();
        } else {
            showError("Failed to create purchase order.");
        }
    }

    @FXML
    void handlePoFilter(ActionEvent event) {
        applyPoFilter();
    }

    @FXML
    void handleSupplierSearch(KeyEvent event) {
        String query = supplierSearch.getText() == null ? "" : supplierSearch.getText().trim().toLowerCase();
        filteredSuppliers.setPredicate(supplier -> query.isEmpty()
                || supplier.getSupplierName().toLowerCase().contains(query)
                || supplier.getContactPerson().toLowerCase().contains(query)
                || supplier.getPhone().toLowerCase().contains(query)
                || supplier.getEmail().toLowerCase().contains(query)
                || String.valueOf(supplier.getSupplierId()).contains(query));
    }

    private void configureTables() {
        colSuppId.setCellValueFactory(new PropertyValueFactory<>("supplierId"));
        colSuppName.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colSuppStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colPoNum.setCellValueFactory(new PropertyValueFactory<>("poNumber"));
        colPoSupp.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        colPoDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colPoAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colPoStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        suppliersTable.setItems(filteredSuppliers);
        ordersTable.setItems(filteredOrders);

        colSuppActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnUpdate = new Button("✎");
            private final Button btnDelete = new Button("🗑");
            private final javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(6, btnUpdate, btnDelete);

            {
                actions.setAlignment(Pos.CENTER);
                btnUpdate.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4;");
                btnDelete.setStyle("-fx-font-size: 11px; -fx-padding: 2 6 2 6; -fx-background-radius: 4; -fx-text-fill: #e53935;");

                btnUpdate.setOnAction(event -> {
                    SupplierRow supplier = getTableView().getItems().get(getIndex());
                    updateSupplierRow(supplier);
                });

                btnDelete.setOnAction(event -> {
                    SupplierRow supplier = getTableView().getItems().get(getIndex());
                    deleteSupplierRow(supplier);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
                setText(null);
            }
        });
    }

    private void configureFilter() {
        poStatusFilter.setItems(FXCollections.observableArrayList("All", "Pending", "Received", "Cancelled"));
        poStatusFilter.setValue("All");
    }

    private void loadFromDatabase() {
        loadSuppliers();
        loadOrders();
        applyPoFilter();
        handleSupplierSearch(null);
    }

    private void loadSuppliers() {
        allSuppliers.clear();
        for (SupplierDto supplier : supplierService.getAllSuppliers()) {
            allSuppliers.add(new SupplierRow(
                    supplier.getSupplierId(),
                    supplier.getSupplierName(),
                    supplier.getContactPerson(),
                    supplier.getPhone(),
                    supplier.getEmail(),
                    supplier.getStatus()
            ));
        }
    }

    private void loadOrders() {
        allOrders.clear();
        for (PurchaseOrderDto order : supplierService.getAllPurchaseOrders()) {
            allOrders.add(new PurchaseOrderRow(
                    order.getPoNumber(),
                    order.getSupplierName(),
                    order.getOrderDate(),
                    order.getAmount(),
                    order.getStatus()
            ));
        }
    }

    private void applyPoFilter() {
        String selected = poStatusFilter.getValue();
        filteredOrders.setPredicate(order -> "All".equals(selected) || order.getStatus().equalsIgnoreCase(selected));
    }

    private void refreshStats() {
        int totalSuppliers = allSuppliers.size();
        int activeSuppliers = (int) allSuppliers.stream().filter(supplier -> "Active".equalsIgnoreCase(supplier.getStatus())).count();
        int pendingOrders = (int) allOrders.stream().filter(order -> "Pending".equalsIgnoreCase(order.getStatus())).count();
        double monthlySpend = allOrders.stream().mapToDouble(PurchaseOrderRow::getAmount).sum();

        lblTotalSuppliers.setText(String.valueOf(totalSuppliers));
        lblActiveSuppliers.setText(String.valueOf(activeSuppliers));
        lblPendingOrders.setText(String.valueOf(pendingOrders));
        lblMonthlySpend.setText(String.format("%,.0f", monthlySpend));
    }

    private void updateSupplierRow(SupplierRow supplier) {
        TextInputDialog nameDialog = new TextInputDialog(supplier.getSupplierName());
        nameDialog.setTitle("Update Supplier");
        nameDialog.setHeaderText("Edit supplier " + supplier.getSupplierId());
        nameDialog.setContentText("Supplier name:");

        Optional<String> nameResult = nameDialog.showAndWait();
        if (nameResult.isEmpty()) {
            return;
        }

        TextInputDialog phoneDialog = new TextInputDialog(supplier.getPhone());
        phoneDialog.setTitle("Update Supplier");
        phoneDialog.setHeaderText("Update phone");
        phoneDialog.setContentText("Phone:");

        Optional<String> phoneResult = phoneDialog.showAndWait();
        if (phoneResult.isEmpty()) {
            return;
        }

        SupplierDto update = new SupplierDto(
                supplier.getSupplierId(),
                nameResult.get().trim(),
                supplier.getContactPerson(),
                phoneResult.get().trim(),
                supplier.getEmail(),
                "Address not set",
                supplier.getStatus(),
                LocalDate.now()
        );

        if (supplierService.updateSupplier(update)) {
            loadSuppliers();
            handleSupplierSearch(null);
            refreshStats();
        } else {
            showError("Supplier update failed.");
        }
    }

    private void deleteSupplierRow(SupplierRow supplier) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete supplier " + supplier.getSupplierName() + "?",
                ButtonType.YES,
                ButtonType.NO);
        confirm.setTitle("Delete Supplier");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.YES) {
            return;
        }

        if (supplierService.deleteSupplier(supplier.getSupplierId())) {
            loadSuppliers();
            handleSupplierSearch(null);
            refreshStats();
        } else {
            showError("Supplier delete failed.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static class SupplierRow {
        private final int supplierId;
        private final String supplierName;
        private final String contactPerson;
        private final String phone;
        private final String email;
        private final String status;

        public SupplierRow(int supplierId, String supplierName, String contactPerson, String phone, String email, String status) {
            this.supplierId = supplierId;
            this.supplierName = supplierName;
            this.contactPerson = contactPerson;
            this.phone = phone;
            this.email = email;
            this.status = status;
        }

        public int getSupplierId() { return supplierId; }
        public String getSupplierName() { return supplierName; }
        public String getContactPerson() { return contactPerson; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getStatus() { return status; }
    }

    public static class PurchaseOrderRow {
        private final String poNumber;
        private final String supplier;
        private final LocalDate orderDate;
        private final double amount;
        private final String status;

        public PurchaseOrderRow(String poNumber, String supplier, LocalDate orderDate, double amount, String status) {
            this.poNumber = poNumber;
            this.supplier = supplier;
            this.orderDate = orderDate;
            this.amount = amount;
            this.status = status;
        }

        public String getPoNumber() { return poNumber; }
        public String getSupplier() { return supplier; }
        public LocalDate getOrderDate() { return orderDate; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
    }
}
