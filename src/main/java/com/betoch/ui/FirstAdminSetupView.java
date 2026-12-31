package com.betoch.ui;

import com.betoch.model.User;
import java.util.function.Consumer;
import com.betoch.service.AuthService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * One-time first-admin setup form; the admin password is entered by the user,
 * never hardcoded.
 */
public final class FirstAdminSetupView {
    private final AuthService authService;
    private final VBox root = new VBox(10);
    private final TextField name = new TextField();
    private final TextField email = new TextField();
    private final TextField phone = new TextField();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirmPassword = new PasswordField();
    private final Button createButton = new Button("Create administrator");

    public FirstAdminSetupView(
            AuthService authService,
            Consumer<User> onSetupSuccess) {

        this.authService = Objects.requireNonNull(authService);
        this.onSetupSuccess = Objects.requireNonNull(onSetupSuccess);

        root.setPadding(new Insets(24));
        root.setMaxWidth(440);

        root.getChildren().addAll(
                new Label("Initial administrator setup"),
                new Label("This form is available only while the users table is empty."),
                labeled("Full name", name),
                labeled("Email", email),
                labeled("Phone", phone),
                labeled("Password", password),
                labeled("Confirm password", confirmPassword),
                createButton);

        createButton.setDisable(!authService.isFirstAdminSetupRequired());
        createButton.setOnAction(event -> createAdmin());
    }

    public Node getView() {
        return root;
    }

    private VBox labeled(String label, Node field) {
        return new VBox(4, new Label(label), field);
    }

    private final Consumer<User> onSetupSuccess;

    private void createAdmin() {
        if (!password.getText().equals(confirmPassword.getText())) {
            show(Alert.AlertType.ERROR, "The passwords do not match.");
            return;
        }
        try {
            User admin = authService.setupFirstAdmin(
                    name.getText(),
                    email.getText(),
                    phone.getText(),
                    password.getText());

            createButton.setDisable(true);
            onSetupSuccess.accept(admin);
            createButton.setDisable(true);
            show(Alert.AlertType.INFORMATION, "The administrator account was created.");
        } catch (RuntimeException e) {
            show(Alert.AlertType.ERROR, e.getMessage() == null ? "Could not create administrator." : e.getMessage());
        }
    }

    private void show(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
