package com.betoch.ui;

import com.betoch.dao.JdbcUserDAO;
import com.betoch.model.User;
import com.betoch.model.UserRole;
import com.betoch.service.AuthService;
import com.betoch.util.DatabaseConnection;
import com.betoch.view.DashboardView;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class AuthView {
    private final BorderPane root;

    public AuthView(BorderPane root) {
        this.root = root;
    }

    public VBox getView(boolean signUp) {
        TextField name = new TextField();
        name.setPromptText("Full name");
        TextField email = new TextField();
        email.setPromptText("Email");
        TextField phone = new TextField();
        phone.setPromptText("Phone");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        ComboBox<UserRole> role = new ComboBox<>();
        role.getItems().addAll(UserRole.TENANT, UserRole.LANDLORD);
        role.setValue(UserRole.TENANT);

        Button submit = new Button(signUp ? "Create account" : "Log in");
        Button back = new Button("Back");
        Label message = new Label();
        message.setWrapText(true);

        submit.setOnAction(event -> {
            try {
                AuthService auth = new AuthService(
                        new JdbcUserDAO(DatabaseConnection.providerFromEnvironment()));
                User user = signUp
                        ? auth.register(name.getText(), email.getText(), phone.getText(),
                                password.getText(), role.getValue())
                        : auth.login(email.getText(), password.getText());
                root.getScene().setRoot(new DashboardView(user).getView());
            } catch (RuntimeException e) {
                message.setText(e.getMessage());
            }
        });
        back.setOnAction(event -> root.getScene().setRoot(new DashboardView().getView()));

        VBox form = new VBox(10);
        form.setMaxWidth(320);
        if (signUp) form.getChildren().addAll(name, email, phone, password, role);
        else form.getChildren().addAll(email, password);
        form.getChildren().addAll(submit, back, message);
        return form;
    }
}