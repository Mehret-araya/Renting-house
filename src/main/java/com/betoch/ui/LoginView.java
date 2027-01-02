package com.betoch.ui;

import com.betoch.model.User;
import com.betoch.model.UserRole;
import com.betoch.service.AuthService;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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

    // Login fields
    private final TextField email = new TextField();
    private final PasswordField password = new PasswordField();

    // Registration fields
    private final TextField fullName = new TextField();
    private final TextField registerEmail = new TextField();
    private final TextField phone = new TextField();
    private final PasswordField registerPassword = new PasswordField();
    private final ComboBox<UserRole> role = new ComboBox<>();

    public LoginView(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = Objects.requireNonNull(authService);
        this.onLoginSuccess = Objects.requireNonNull(onLoginSuccess);

        root.setPadding(new Insets(24));
        root.setMaxWidth(400);

        buildLoginView();
    }

    private void buildLoginView() {
        email.setPromptText("Email address");
        password.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setOnAction(event -> login());

        Button createAccountButton = new Button("Create Account");
        createAccountButton.setOnAction(event -> buildRegistrationView());

        root.getChildren().setAll(
                new Label("Welcome to Betoch"),
                new Label("Email"), email,
                new Label("Password"), password,
                loginButton,
                createAccountButton
        );
    }

    private void buildRegistrationView() {
        fullName.setPromptText("Full name");
        registerEmail.setPromptText("Email address");
        phone.setPromptText("Phone number");
        registerPassword.setPromptText("Password");

        role.getItems().setAll(UserRole.TENANT, UserRole.LANDLORD);
        role.setValue(UserRole.TENANT);

        Button registerButton = new Button("Create Account");
        registerButton.setOnAction(event -> register());

        Button backButton = new Button("Back to Login");
        backButton.setOnAction(event -> buildLoginView());

        root.getChildren().setAll(
                new Label("Create Your Betoch Account"),
                new Label("Full Name"), fullName,
                new Label("Email"), registerEmail,
                new Label("Phone"), phone,
                new Label("Password"), registerPassword,
                new Label("Account Type"), role,
                registerButton,
                backButton
        );
    }

    public Node getView() {
        return root;
    }

    private void login() {
        try {
            User user = authService.login(
                    email.getText(),
                    password.getText()
            );

            onLoginSuccess.accept(user);

        } catch (RuntimeException e) {
            showError("Login failed", e.getMessage());
        }
    }

    private void register() {
        try {
            User user = authService.register(
                    fullName.getText(),
                    registerEmail.getText(),
                    phone.getText(),
                    registerPassword.getText(),
                    role.getValue()
            );

            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Account created successfully!"
            ).showAndWait();

            onLoginSuccess.accept(user);

        } catch (RuntimeException e) {
            showError("Registration failed", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}