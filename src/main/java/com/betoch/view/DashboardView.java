package com.betoch.view;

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
import com.betoch.ui.AuthView;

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
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Welcome to Betoch House Rental System"
        );

        VBox content = new VBox(15, title, subtitle);
           
        if (loggedInUser == null) {
            Button login = new Button("Log in");
            login.setOnAction(event -> root.setCenter(new AuthView(root).getView(false)));
            Button signUp = new Button("Sign up");
            signUp.setOnAction(event -> root.setCenter(new AuthView(root).getView(true)));
            content.getChildren().addAll(login, signUp);
        } else {
               Button findHome = new Button("Find a home");
        findHome.setOnAction(event -> openSearch(root));
        content.getChildren().add(findHome);

            Button logout = new Button("Log out");
            logout.setOnAction(event -> root.getScene().setRoot(new DashboardView().getView()));
            content.getChildren().addAll(roleButtons(root), logout);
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
            PropertyService propertyService = new PropertyService(connections);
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
}
