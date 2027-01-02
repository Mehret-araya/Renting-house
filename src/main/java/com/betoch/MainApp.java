
package com.betoch;

import com.betoch.dao.JdbcUserDAO;
import com.betoch.model.User;
import com.betoch.service.AuthService;
import com.betoch.ui.FirstAdminSetupView;
import com.betoch.ui.LoginView;
import com.betoch.util.DatabaseConnection;
import com.betoch.view.DashboardView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private AuthService authService;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        try {
            var connections = DatabaseConnection.providerFromEnvironment();

            JdbcUserDAO userDAO = new JdbcUserDAO(connections);
            authService = new AuthService(userDAO);

            if (authService.isFirstAdminSetupRequired()) {
                showFirstAdminSetup();
            } else {
                showLogin();
            }

        } catch (RuntimeException e) {
            showError("Application startup failed", e.getMessage());
        }
    }

    private void showFirstAdminSetup() {
        FirstAdminSetupView setupView =
        new FirstAdminSetupView(authService, this::showDashboard);

        BorderPane root = new BorderPane();
        root.setCenter(setupView.getView());

        Scene scene = new Scene(root, 1000, 650);
        stage.setTitle("Betoch - Initial Administrator Setup");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.show();
    }

    private void showLogin() {
        LoginView loginView = new LoginView(authService, this::showDashboard);

        BorderPane root = new BorderPane();
        root.setCenter(loginView.getView());

        Scene scene = new Scene(root, 1000, 650);
        stage.setTitle("Betoch - Login");
        stage.setScene(scene);
        stage.show();
    }

    private void showDashboard(User user) {
        DashboardView dashboard =
        new DashboardView(user, this::showLogin);

        Scene scene = new Scene(dashboard.getView(), 1000, 650);
        stage.setTitle("Betoch - " + user.getDashboardTitle());
        stage.setScene(scene);
        stage.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? "An unexpected error occurred." : message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
