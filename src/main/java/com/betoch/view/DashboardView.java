package com.betoch.view;

import com.betoch.dao.JdbcSearchDAO;
import com.betoch.service.AverageBasedEvaluator;
import com.betoch.service.PriceAnalysisService;
import com.betoch.service.SearchService;
import com.betoch.ui.SearchView;
import com.betoch.util.DatabaseConnection;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardView {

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

        // Temporary entry point until login screens exist (tenants only).
        Button findHome = new Button("Find a home");
        findHome.setOnAction(event -> openSearch(root));

        VBox content = new VBox(15, title, subtitle, findHome);
        content.setAlignment(Pos.TOP_LEFT);

        root.setCenter(content);

        return root;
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
