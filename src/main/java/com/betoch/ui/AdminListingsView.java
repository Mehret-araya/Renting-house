package com.betoch.ui;

import com.betoch.model.ListingSummary;
import com.betoch.service.AdminService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

import java.util.function.Function;

/** Admin screen: view all houses and remove invalid ones. */
public class AdminListingsView {
    private final AdminService service;
    private final TableView<ListingSummary> table = new TableView<>();
    private final BorderPane root = new BorderPane();

    public AdminListingsView(AdminService service) {
        this.service = service;

        addColumn("Title", ListingSummary::title);
        addColumn("Landlord", ListingSummary::landlordName);
        addColumn("Neighbourhood", ListingSummary::neighborhood);
        addColumn("Type", ListingSummary::houseType);
        addColumn("Rent (ETB)", l -> l.monthlyRent().toPlainString());
        addColumn("Status", ListingSummary::status);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button remove = new Button("Remove listing");
        remove.setOnAction(e -> removeSelected());
        BorderPane.setMargin(remove, new Insets(10, 0, 0, 0));

        root.setPadding(new Insets(20));
        root.setTop(new Label("Property listings"));
        root.setCenter(table);
        root.setBottom(remove);
        refresh();
    }

    public Node getView() {
        return root;
    }

    private void addColumn(String title, Function<ListingSummary, String> value) {
        TableColumn<ListingSummary, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(service.listListings()));
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void removeSelected() {
        ListingSummary listing = table.getSelectionModel().getSelectedItem();
        if (listing == null) {
            showError("Select a listing first.");
            return;
        }
        if (listing.status().equals("REMOVED")) {
            showError("This listing is already removed.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Remove " + listing.title() + "?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            service.removeListing(listing.propertyId());
            refresh();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}