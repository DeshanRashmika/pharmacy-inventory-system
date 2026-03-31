package edu.icet.ecom.controller.dashboardController;

import edu.icet.ecom.Dto.MedicinesDto;
import edu.icet.ecom.service.MedicineService;
import edu.icet.ecom.service.impl.MedicineServiceImpl;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class addMedicineFormController {
    private final MedicineService medicineService = new MedicineServiceImpl();

    @FXML
    private TextField txtMedicineId;

    @FXML
    private TextField txtMedicineName;

    @FXML
    private ComboBox<String> cmbCategory;

    @FXML
    private TextField txtUnitPrice;

    @FXML
    private TextField txtExpireDate;

    @FXML
    private TextField txtQty;

    @FXML
    private TextArea txtDescription;

    @FXML
    private Label lblValidation;

    @FXML
    public void initialize() {
        cmbCategory.setItems(FXCollections.observableArrayList(defaultCategories()));
        txtMedicineId.setText(String.valueOf(generateNextMedicineId()));
    }

    @FXML
    public void btnSaveOnAction(ActionEvent event) {
        if (!validateForm()) {
            return;
        }

        try {
            MedicinesDto medicine = buildMedicineFromForm();
            boolean isAdded = medicineService.addMedicine(medicine);

            if (isAdded) {
                showSuccess("Medicine saved successfully.");
                closeStage();
            } else {
                showError("Failed to save medicine.");
            }
        } catch (Exception e) {
            showError("Failed to save medicine: " + e.getMessage());
        }
    }

    @FXML
    public void btnClearOnAction(ActionEvent event) {
        txtMedicineName.clear();
        txtUnitPrice.clear();
        txtExpireDate.clear();
        txtQty.clear();
        txtDescription.clear();
        cmbCategory.setValue(null);
        lblValidation.setText("");
    }

    @FXML
    public void btnCancelOnAction(ActionEvent event) {
        closeStage();
    }

    @FXML
    public void btnCloseOnAction(ActionEvent event) {
        closeStage();
    }

    private MedicinesDto buildMedicineFromForm() {
        int medicineId = Integer.parseInt(txtMedicineId.getText().trim());
        String medicineName = txtMedicineName.getText().trim();
        String category = cmbCategory.getValue();
        double unitPrice = Double.parseDouble(txtUnitPrice.getText().trim());
        LocalDate expiry = parseExpiryDate(txtExpireDate.getText().trim());
        int quantity = Integer.parseInt(txtQty.getText().trim());

        return new MedicinesDto(medicineId, medicineName, "N/A", category, Date.valueOf(expiry), quantity, unitPrice);
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (txtMedicineName.getText() == null || txtMedicineName.getText().trim().isEmpty()) {
            errors.append("- Medicine name is required.\n");
        }

        if (cmbCategory.getValue() == null || cmbCategory.getValue().trim().isEmpty()) {
            errors.append("- Category is required.\n");
        }

        if (!isDouble(txtUnitPrice.getText())) {
            errors.append("- Unit price must be a valid number.\n");
        }

        if (!isInteger(txtQty.getText())) {
            errors.append("- Quantity must be a whole number.\n");
        }

        if (!isValidDate(txtExpireDate.getText())) {
            errors.append("- Expire date must be valid (yyyy-MM-dd or yyyy.MM.dd).\n");
        } else {
            LocalDate expiry = parseExpiryDate(txtExpireDate.getText().trim());
            if (expiry.isBefore(LocalDate.now())) {
                errors.append("- Expire date cannot be in the past.\n");
            }
        }

        if (errors.length() > 0) {
            showError(errors.toString().trim());
            return false;
        }

        lblValidation.setText("");
        return true;
    }

    private int generateNextMedicineId() {
        ResultSet resultSet = medicineService.getAllMedicines();
        int maxId = 0;

        if (resultSet == null) {
            return 1;
        }

        try (resultSet) {
            while (resultSet.next()) {
                maxId = Math.max(maxId, resultSet.getInt("medicine_id"));
            }
        } catch (Exception e) {
            return 1;
        }

        return maxId + 1;
    }

    private List<String> defaultCategories() {
        return List.of("Tablet", "Capsule", "Syrup", "Injection", "Cream", "Drops", "Other");
    }

    private boolean isDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        try {
            Integer.parseInt(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isValidDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        try {
            parseExpiryDate(value.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private LocalDate parseExpiryDate(String value) {
        String normalized = value.replace('.', '-');
        return LocalDate.parse(normalized, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    private void showError(String message) {
        lblValidation.setStyle("-fx-font-size: 12px; -fx-text-fill: #e53935;");
        lblValidation.setText(message);
    }

    private void showSuccess(String message) {
        lblValidation.setStyle("-fx-font-size: 12px; -fx-text-fill: #28a745;");
        lblValidation.setText(message);
    }

    private void closeStage() {
        Stage stage = (Stage) txtMedicineName.getScene().getWindow();
        stage.close();
    }
}