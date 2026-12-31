package com.betoch.ui;

import com.betoch.model.UserSummary;
import com.betoch.service.AdminService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

/** Admin screen: view users, deactivate and reactivate them. */
public class AdminUsersView {
    private final AdminService service;
    private final TableView<UserSummary> table = new TableView<>();
    private final BorderPane root = new BorderPane();

    public AdminUsersView(AdminService service) {
        this.service = service;

        addColumn("Name", UserSummary::fullName);
        addColumn("Email", UserSummary::email);
        addColumn("Phone", UserSummary::phone);
        addColumn("Role", u -> u.role().name());
        addColumn("Status", u -> u.active() ? "Active" : "Deactivated");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button deactivate = new Button("Deactivate");
        deactivate.setOnAction(e -> change(false));
        Button reactivate = new Button("Reactivate");
        reactivate.setOnAction(e -> change(true));
        HBox buttons = new HBox(10, deactivate, reactivate);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        root.setPadding(new Insets(20));
        root.setTop(new Label("Registered users"));
        root.setCenter(table);
        root.setBottom(buttons);
        refresh();
    }

    public Node getView() {
        return root;
    }

    private void addColumn(String title, Function<UserSummary, String> value) {
        TableColumn<UserSummary, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(service.listUsers()));
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void change(boolean active) {
        UserSummary user = table.getSelectionModel().getSelectedItem();
        if (user == null) {
            showError("Select a user first.");
            return;
        }
        String action = active ? "Reactivate " : "Deactivate ";
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, action + user.fullName() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (active) {
                service.reactivateUser(user.userId());
            } else {
                service.deactivateUser(user.userId());
            }
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}