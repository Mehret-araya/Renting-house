package com.betoch.view;

import javafx.geometry.Insets;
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

        VBox content = new VBox(15, title, subtitle);
        content.setAlignment(Pos.TOP_LEFT);

        root.setCenter(content);

        return root;
    }
}