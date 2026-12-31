
package com.betoch.view;

import com.betoch.dao.JdbcPropertyDAO;

import com.betoch.dao.JdbcAdminDAO;
import com.betoch.dao.JdbcReportDAO;
import com.betoch.service.AdminService;
import com.betoch.service.ReportService;
import com.betoch.ui.AdminUsersView;
import com.betoch.ui.AdminListingsView;
import com.betoch.ui.ReportsView;
import javafx.scene.Node;
import com.betoch.dao.JdbcSearchDAO;
import com.betoch.dao.JdbcVisitRequestDAO;
import com.betoch.model.User;
import com.betoch.model.UserRole;
import com.betoch.service.AverageBasedEvaluator;
import com.betoch.service.PriceAnalysisService;
import com.betoch.service.PropertyService;
import com.betoch.service.SearchService;
import com.betoch.service.VisitService;
import com.betoch.ui.SearchView;
import com.betoch.ui.VisitRequestView;
import com.betoch.ui.LandlordVisitView;
import com.betoch.util.DatabaseConnection;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;

public class DashboardView {
    private final User loggedInUser;

    public DashboardView() {
        this.loggedInUser = null;
    }

    public DashboardView(User loggedInUser) {
        this.loggedInUser = loggedInUser;
    }

    public BorderPane getView() {

        BorderPane root = new BorderPane();

        root.setPadding(new Insets(20));

        Label title = new Label("Betoch Dashboard");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;");

        Label subtitle = new Label(
                "Welcome to Betoch House Rental System");

        VBox content = new VBox(15, title, subtitle);
        if (loggedInUser == null) {
            // Temporary entry point until login screens exist.
            Button findHome = new Button("Find a home");
            findHome.setOnAction(event -> openSearch(root));
            content.getChildren().add(findHome);
        } else {
            content.getChildren().add(roleButtons(root));
        }
        content.setAlignment(Pos.TOP_LEFT);

        root.setCenter(content);

        return root;
    }

    private VBox roleButtons(BorderPane root) {
        VBox buttons = new VBox(10);

        if (loggedInUser.getRole() == UserRole.TENANT) {
            Button visit = new Button("Request and view property visits");
            visit.setOnAction(event -> openTenantVisits(root));
            buttons.getChildren().add(visit);
        }

        if (loggedInUser.getRole() == UserRole.LANDLORD) {
            Button visits = new Button("View and decide visit requests");
            visits.setOnAction(event -> openLandlordVisits(root));
            buttons.getChildren().add(visits);
        }

        if (loggedInUser.getRole() == UserRole.ADMIN) {
            Button users = new Button("Manage Users");
            users.setOnAction(event -> openAdminUsers(root));

            Button listings = new Button("Manage Listings");
            listings.setOnAction(event -> openAdminListings(root));

            Button reports = new Button("View Reports");
            reports.setOnAction(event -> openAdminReports(root));

            buttons.getChildren().addAll(users, listings, reports);
        }

        return buttons;
    }

    private void openTenantVisits(BorderPane root) {
        try {
            VisitService service = new VisitService(
                    new JdbcVisitRequestDAO(DatabaseConnection.providerFromEnvironment()));
            root.setCenter(new VisitRequestView(service, loggedInUser.getUserId()).getView());
        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void openLandlordVisits(BorderPane root) {
        try {
            var connections = DatabaseConnection.providerFromEnvironment();
            VisitService service = new VisitService(
                    new JdbcVisitRequestDAO(connections));
            PropertyService propertyService = new PropertyService(new JdbcPropertyDAO(connections));
            root.setCenter(new LandlordVisitView(
                    service, propertyService, loggedInUser.getUserId()).getView());
        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void openSearch(BorderPane root) {
        try {
            JdbcSearchDAO dao = new JdbcSearchDAO(DatabaseConnection.providerFromEnvironment());
            PriceAnalysisService prices = new PriceAnalysisService(dao, new AverageBasedEvaluator());
            root.setCenter(new SearchView(new SearchService(dao, prices)).getView());
        } catch (IllegalStateException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void openAdminUsers(BorderPane root) {
        try {
            var connections = DatabaseConnection.providerFromEnvironment();

            AdminService service = new AdminService(
                    new JdbcAdminDAO(connections), loggedInUser);

            showAdminScreen(root, new AdminUsersView(service).getView());

        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void openAdminListings(BorderPane root) {
        try {
            var connections = DatabaseConnection.providerFromEnvironment();

            AdminService service = new AdminService(
                    new JdbcAdminDAO(connections), loggedInUser);

            showAdminScreen(root, new AdminListingsView(service).getView());

        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void openAdminReports(BorderPane root) {
        try {
            var connections = DatabaseConnection.providerFromEnvironment();

            ReportService service = new ReportService(
                    new JdbcReportDAO(connections), loggedInUser);

            showAdminScreen(root, new ReportsView(service).getView());

        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
    private void showAdminScreen(BorderPane root, Node screen) {
    Button back = new Button("Back to Dashboard");

    back.setOnAction(event -> {
        root.setTop(null);

        Label title = new Label("Betoch Dashboard");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle =
                new Label("Welcome to Betoch House Rental System");

        VBox content = new VBox(15, title, subtitle, roleButtons(root));
        content.setAlignment(Pos.TOP_LEFT);

        root.setCenter(content);
    });

    root.setTop(back);
    root.setCenter(screen);
}
}
