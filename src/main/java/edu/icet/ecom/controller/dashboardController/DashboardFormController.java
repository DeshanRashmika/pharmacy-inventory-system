package edu.icet.ecom.controller.dashboardController;

import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.service.MedicineService;
import edu.icet.ecom.service.impl.MedicineServiceImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class DashboardFormController {

    private static final String VIEW_BASE_PATH = "/view/";
    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int EXPIRY_ALERT_DAYS = 30;
    private static final String NAV_ACTIVE_CLASS = "nav-active";

    private final MedicineService medicineService = new MedicineServiceImpl();
    private final ObservableList<MedicinesDto> medicines = FXCollections.observableArrayList();

    @FXML
    private StackPane contentArea;

    @FXML
    private TableColumn<MedicinesDto, Integer> colId;

    @FXML
    private TableColumn<MedicinesDto, String> colName;

    @FXML
    private TableColumn<MedicinesDto, String> colCategory;

    @FXML
    private TableColumn<MedicinesDto, java.sql.Date> colExpiry;

    @FXML
    private TableColumn<MedicinesDto, Double> colPrice;

    @FXML
    private TableColumn<MedicinesDto, Integer> colQty;

    @FXML
    private TableColumn<MedicinesDto, String> colActions;

    @FXML
    private Label lblExpiring;

    @FXML
    private Label lblLowStock;

    @FXML
    private Label lblTotalMedicines;

    @FXML
    private TableView<MedicinesDto> tblMedicines;

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnInventory;

    @FXML
    private Button btnSuppliers;

    @FXML
    private Button btnSales;

    @FXML
    private Button btnReports;

    @FXML
    public void initialize() {
        configureTable();
        loadMedicines();
        updateSummaryCards();
        showDashboardTable(true);
        setActiveNav(btnDashboard);
    }

    @FXML
    void btnAddMedicineOnAction(ActionEvent event) {
        openAddMedicineDialog();
    }

    @FXML
    void btnSearchOnAction(ActionEvent event) {
        // Search box handler can be implemented when a dedicated search field id is available.
    }

    @FXML
    public void btnInventoryOnAction(ActionEvent event) {
        setActiveNav(btnInventory);
        loadPage("inventory.fxml");
    }

    @FXML
    void btnDashboardOnAction(ActionEvent event) {
        setActiveNav(btnDashboard);
        contentArea.getChildren().clear();
        showDashboardTable(true);
        loadMedicines();
        updateSummaryCards();
    }

    @FXML
    public void btnSuppliersOnAction(ActionEvent event) {
        setActiveNav(btnSuppliers);
        loadPage("suppliers.fxml");
    }

    @FXML
    public void btnSalesOnAction(ActionEvent event) {
        setActiveNav(btnSales);
        loadPage("sales.fxml");
    }

    @FXML
    public void btnReportsOnAction(ActionEvent event) {
        setActiveNav(btnReports);
        loadPage("Reports.fxml");
    }

    private void configureTable() {
        colId.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getMedicineId()));
        colName.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getName()));
        colCategory.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getCategory()));
        colExpiry.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getExpiryDate()));
        colQty.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getQuantity()));
        colPrice.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getUnitPrice()));
        colActions.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>("Actions"));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnUpdate = new Button("✎");
            private final Button btnDelete = new Button("🗑");
            private final HBox actions = new HBox(6, btnUpdate, btnDelete);

            {
                actions.setAlignment(Pos.CENTER);
                btnUpdate.getStyleClass().add("mini-action");
                btnDelete.getStyleClass().add("mini-action-danger");

                btnUpdate.setOnAction(event -> {
                    MedicinesDto medicine = getTableView().getItems().get(getIndex());
                    updateMedicineFromDashboard(medicine);
                });

                btnDelete.setOnAction(event -> {
                    MedicinesDto medicine = getTableView().getItems().get(getIndex());
                    deleteMedicineFromDashboard(medicine);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
                setText(null);
            }
        });

        tblMedicines.setItems(medicines);
    }

    private void loadMedicines() {
        medicines.clear();

        ResultSet resultSet = medicineService.getAllMedicines();
        if (resultSet == null) {
            return;
        }

        try (resultSet) {
            while (resultSet.next()) {
                medicines.add(mapRowToMedicine(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Failed to load medicines: " + e.getMessage());
        }
    }

    private MedicinesDto mapRowToMedicine(ResultSet resultSet) throws SQLException {
        return new MedicinesDto(
                resultSet.getInt("medicine_id"),
                resultSet.getString("name"),
                resultSet.getString("brand"),
                resultSet.getString("category"),
                resultSet.getDate("expiry_date"),
                resultSet.getInt("quantity"),
                resultSet.getDouble("unit_price")
        );
    }

    private void updateSummaryCards() {
        int total = medicines.size();
        int lowStockCount = (int) medicines.stream().filter(medicine -> medicine.getQuantity() <= LOW_STOCK_THRESHOLD).count();
        LocalDate alertDate = LocalDate.now().plusDays(EXPIRY_ALERT_DAYS);
        int expiringSoonCount = (int) medicines.stream()
                .filter(medicine -> medicine.getExpiryDate() != null)
                .filter(medicine -> !medicine.getExpiryDate().toLocalDate().isAfter(alertDate))
                .count();

        lblTotalMedicines.setText(String.valueOf(total));
        lblLowStock.setText(String.valueOf(lowStockCount));
        lblExpiring.setText(String.valueOf(expiringSoonCount));
    }

    private void loadPage(String fxmlFile) {
        URL resource = resolveViewResource(fxmlFile);
        if (resource == null) {
            System.err.println("View not found: " + fxmlFile);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent page = loader.load();
            contentArea.getChildren().setAll(page);
            showDashboardTable(false);
        } catch (Exception e) {
            System.err.println("Failed to load view " + fxmlFile + " from " + resource);
            e.printStackTrace();
        }
    }

    private void openAddMedicineDialog() {
        URL resource = resolveViewResource("addMedicine.fxml");
        if (resource == null) {
            System.err.println("View not found: addMedicine.fxml");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Add Medicine");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadMedicines();
            updateSummaryCards();
        } catch (Exception e) {
            System.err.println("Failed to open add medicine view from " + resource);
            e.printStackTrace();
        }
    }

    private void showDashboardTable(boolean show) {
        tblMedicines.setVisible(show);
        tblMedicines.setManaged(show);
    }

    private void setActiveNav(Button activeButton) {
        Button[] navButtons = {btnDashboard, btnInventory, btnSuppliers, btnSales, btnReports};
        for (Button button : navButtons) {
            button.getStyleClass().remove(NAV_ACTIVE_CLASS);
            if (button == activeButton) {
                button.getStyleClass().add(NAV_ACTIVE_CLASS);
            }
        }
    }

    private URL resolveViewResource(String fxmlFile) {
        // Prefer source resources in IDE/dev runs so edits are picked immediately.
        Path sourceView = Path.of("src", "main", "resources", "view", fxmlFile);
        if (Files.exists(sourceView)) {
            try {
                return sourceView.toUri().toURL();
            } catch (Exception ignored) {
                // Fall back to classpath resolution below.
            }
        }

        return getClass().getResource(VIEW_BASE_PATH + fxmlFile);
    }

    private void updateMedicineFromDashboard(MedicinesDto medicine) {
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
            if (ok) {
                loadMedicines();
                updateSummaryCards();
            }
        } catch (NumberFormatException ex) {
            System.err.println("Invalid qty/price format while updating medicine.");
        }
    }

    private void deleteMedicineFromDashboard(MedicinesDto medicine) {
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
            loadMedicines();
            updateSummaryCards();
        }
    }
}
