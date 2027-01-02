package com.betoch.ui;

import com.betoch.exception.DatabaseException;
import com.betoch.exception.InvalidInputException;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.VisitRequest;
import com.betoch.service.PropertyService;
import com.betoch.service.VisitService;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Objects;

/** Landlord request list with approve/reject decisions. */
public final class LandlordVisitView {
    private final VisitService service;
    private final PropertyService propertyService;
    private final long landlordId;
    private final Runnable onBack;
    private final BorderPane root = new BorderPane();
    private final TableView<VisitRequest> table = new TableView<>();
    private final Label status = new Label();
    private final TextField rentedPropertyId = new TextField();

    public LandlordVisitView(
        VisitService service,
            PropertyService propertyService,
            long landlordId) {
        this(service, propertyService, landlordId, () -> {});
    }

    public LandlordVisitView(
            VisitService service,
            PropertyService propertyService,
            long landlordId,
            Runnable onBack) {

        this.service = Objects.requireNonNull(service, "VisitService is required.");
        this.propertyService = Objects.requireNonNull(propertyService, "PropertyService is required.");
        this.landlordId = landlordId;
        this.onBack = Objects.requireNonNull(onBack, "Back action is required.");

        column("Request", 80, VisitRequest::getRequestId);
        column("Property", 80, VisitRequest::getPropertyId);
        column("Tenant", 80, VisitRequest::getTenantId);
        column("Date", 110, VisitRequest::getPreferredDate);
        column("Status", 100, VisitRequest::getStatus);
        column("Message", 240, VisitRequest::getMessage);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Button back = new Button("Back to Dashboard");
        back.setOnAction(event -> this.onBack.run());

        Button approve = new Button("Approve");
        approve.setOnAction(event -> decide(true));

        Button reject = new Button("Reject");
        reject.setOnAction(event -> decide(false));

        Button markRented = new Button("Mark property RENTED");
        markRented.setOnAction(event -> markRented());

        rentedPropertyId.setPromptText("Property ID");

        HBox actions = new HBox(
                8, back, approve, reject, rentedPropertyId, markRented);
        actions.setPadding(new Insets(8));

        root.setCenter(table);
        root.setTop(actions);
        root.setBottom(status);

        loadRequests();
    }

    public Node getView() {
        return root;
    }

    private void loadRequests() {
        Task<List<VisitRequest>> task = new Task<>() {
            @Override
            protected List<VisitRequest> call() {
                return service.getLandlordRequests(landlordId);
            }
        };
        task.setOnSucceeded(event ->
                table.setItems(FXCollections.observableArrayList(task.getValue())));
        task.setOnFailed(event -> showError(task.getException()));
        Thread thread = new Thread(task, "load-landlord-visits");
        thread.setDaemon(true);
        thread.start();
    }

    private void decide(boolean approve) {
        VisitRequest selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a visit request first.");
            return;
        }
        Task<VisitRequest> task = new Task<>() {
            @Override
            protected VisitRequest call() {
                return approve
                        ? service.approve(landlordId, selected.getRequestId())
                        : service.reject(landlordId, selected.getRequestId());
            }
        };
        task.setOnSucceeded(event -> {
            status.setText(approve ? "Request approved." : "Request rejected.");
            loadRequests();
        });
        task.setOnFailed(event -> showError(task.getException()));
        Thread thread = new Thread(task, "decide-visit-request");
        thread.setDaemon(true);
        thread.start();
    }

    private void markRented() {
        final long propertyId;
        try {
            propertyId = Long.parseLong(rentedPropertyId.getText().trim());
            if (propertyId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Property ID must be a positive number.");
            return;
        }
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                propertyService.markRented(propertyId, landlordId);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            status.setText("Property marked RENTED; pending requests were rejected.");
            rentedPropertyId.clear();
            loadRequests();
        });
        task.setOnFailed(event -> showError(task.getException()));
        Thread thread = new Thread(task, "mark-property-rented");
        thread.setDaemon(true);
        thread.start();
    }

    private <T> void column(String title, double width, java.util.function.Function<VisitRequest, T> value) {
        TableColumn<VisitRequest, T> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private void showError(Throwable error) {
        String message = error instanceof InvalidInputException
                || error instanceof UnauthorizedActionException
                || error instanceof DatabaseException
                ? error.getMessage()
                : "Could not complete the visit request operation.";
        showError(message);
    }

    private void showError(String message) {
        Platform.runLater(() ->
                new Alert(Alert.AlertType.ERROR, message == null ? "Unknown error." : message).showAndWait());
    }
}
