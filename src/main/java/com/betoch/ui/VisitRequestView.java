package com.betoch.ui;

import com.betoch.exception.DatabaseException;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.VisitRequest;
import com.betoch.model.VisitRequestStatus;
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
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Tenant visit-request form and request history. */
public final class VisitRequestView {
    private final VisitService service;
    private final long tenantId;
    private final Runnable onBack;
    private final BorderPane root = new BorderPane();
    private final TextField propertyId = new TextField();
    private final DatePicker preferredDate = new DatePicker();
    private final TextArea message = new TextArea();
    private final TableView<VisitRequest> table = new TableView<>();
    private final Label status = new Label();

    public VisitRequestView(VisitService service, long tenantId) {
        this(service, tenantId, null, null);
    }

    public VisitRequestView(
            VisitService service,
            long tenantId,
            Long selectedPropertyId) {
        this(service, tenantId, selectedPropertyId, null);
    }

    public VisitRequestView(
            VisitService service,
            long tenantId,
            Long selectedPropertyId,
            Runnable onBack) {

        this.service = Objects.requireNonNull(service, "VisitService is required.");
        this.tenantId = tenantId;
        this.onBack = onBack;

        if (selectedPropertyId != null) {
            propertyId.setText(String.valueOf(selectedPropertyId));
        }
        preferredDate.setValue(LocalDate.now());
        message.setPromptText("Optional message");
        message.setPrefRowCount(3);
        Button request = new Button("Request visit");
        request.setOnAction(event -> requestVisit());

        VBox form = new VBox(8,
                new Label("Property ID"), propertyId,
                new Label("Preferred date"), preferredDate,
                new Label("Message"), message,
                request);
        form.setPadding(new Insets(12));
        form.setPrefWidth(260);

        column("Request", 80, VisitRequest::getRequestId);
        column("Property", 80, VisitRequest::getPropertyId);
        column("Date", 110, VisitRequest::getPreferredDate);
        column("Status", 100, VisitRequest::getStatus);
        column("Message", 240, VisitRequest::getMessage);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        if (onBack != null) {
            Button back = new Button("Back to Dashboard");

            back.setOnAction(event -> onBack.run());

            HBox navigation = new HBox(8, back);
            navigation.setPadding(new Insets(10));

            root.setTop(navigation);
        }

        root.setLeft(form);
        root.setCenter(table);
        root.setBottom(new HBox(8, status));
        loadRequests();
    }

    public Node getView() {
        return root;
    }

    private void requestVisit() {
        final long property;
        try {
            property = Long.parseLong(propertyId.getText().trim());
            if (property <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Property ID must be a positive number.");
            return;
        }
        LocalDate date = preferredDate.getValue();
        String text = message.getText();

        Task<VisitRequest> task = new Task<>() {
            @Override
            protected VisitRequest call() {
                return service.requestVisit(tenantId, property, date, text);
            }
        };
        task.setOnSucceeded(event -> {
            status.setText("Visit request created.");
            propertyId.clear();
            message.clear();
            loadRequests();
        });
        task.setOnFailed(event -> showError(task.getException()));
        Thread thread = new Thread(task, "create-visit-request");
        thread.setDaemon(true);
        thread.start();
    }

    private void loadRequests() {
        Task<List<VisitRequest>> task = new Task<>() {
            @Override
            protected List<VisitRequest> call() {
                return service.getTenantRequests(tenantId);
            }
        };
        task.setOnSucceeded(event -> table.setItems(FXCollections.observableArrayList(task.getValue())));
        task.setOnFailed(event -> showError(task.getException()));
        Thread thread = new Thread(task, "load-tenant-visits");
        thread.setDaemon(true);
        thread.start();
    }

    private <T> void column(String title, double width, java.util.function.Function<VisitRequest, T> value) {
        TableColumn<VisitRequest, T> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private void showError(Throwable error) {
        String message = error instanceof InvalidInputException || error instanceof DatabaseException
                ? error.getMessage()
                : "Could not complete the visit request operation.";
        showError(message);
    }

    private void showError(String message) {
        Platform.runLater(
                () -> new Alert(Alert.AlertType.ERROR, message == null ? "Unknown error." : message).showAndWait());
    }
}
