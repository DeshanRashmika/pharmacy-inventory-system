package edu.icet.ecom.controller.loginController;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginFormController {

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUsername;

    @FXML
    void btnForgetPasswordOnAction(ActionEvent event) {

    }

    @FXML
    void btnLoginOnAtion(ActionEvent event) throws IOException {
        String userName = txtUsername.getText();
        String password = txtPassword.getText();

        if ("Deshan".equals(userName) && "1234".equals(password)) {
            Stage currentStage = (Stage) txtUsername.getScene().getWindow();
            currentStage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"))));
            currentStage.setTitle("Pharmacy Dashboard");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Invalid User");
        alert.setContentText("Please enter valid user name and password");
        alert.showAndWait();

        txtUsername.clear();
        txtPassword.clear();
    }

    @FXML
    void btnSignUpUiOnAtion(ActionEvent event) {

    }

}
