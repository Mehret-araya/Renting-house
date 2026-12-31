
package com.betoch.ui;

import com.betoch.model.User;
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
import java.util.function.Consumer;

public final class LoginView {

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private final VBox root = new VBox(12);
    private final TextField email = new TextField();
    private final PasswordField password = new PasswordField();

    public LoginView(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = Objects.requireNonNull(authService);
        this.onLoginSuccess = Objects.requireNonNull(onLoginSuccess);

        root.setPadding(new Insets(24));
        root.setMaxWidth(400);

        email.setPromptText("Email address");
        password.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setOnAction(event -> login());

        root.getChildren().addAll(
                new Label("Welcome to Betoch"),
                new Label("Email"), email,
                new Label("Password"), password,
                loginButton
        );
    }

    public Node getView() {
        return root;
    }

    private void login() {
        try {
            User user = authService.login(email.getText(), password.getText());
            onLoginSuccess.accept(user);
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Login failed");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
