package com.library;

import com.library.repository.LibraryRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    public LoginController() {
    }

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void login() {
        if (usernameField.getText().trim().isEmpty() || passwordField.getText().isEmpty()) {
            messageLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            LibraryRepository repository =
                    stage.getUserData() instanceof LibraryRepository currentRepository
                            ? currentRepository
                            : null;
            if (repository == null) {
                throw new IllegalStateException("The library database is unavailable.");
            }
            loader.setControllerFactory(type ->
                    type == DashboardController.class
                            ? new DashboardController(repository)
                            : createController(type));
            Scene scene = new Scene(loader.load(), 1200, 760);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Library Management System - Dashboard");
        } catch (Exception exception) {
            new Alert(Alert.AlertType.ERROR, "The dashboard could not be opened.").showAndWait();
        }
    }

    @FXML
    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        messageLabel.setText("");
    }

    private Object createController(Class<?> controllerType) {
        try {
            return controllerType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Could not create controller: " + controllerType.getName(),
                    exception);
        }
    }
}
