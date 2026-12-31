package com.betoch.ui;

import com.betoch.model.AreaReport;
import com.betoch.service.ReportService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Function;

/** Reports screen: a summary of each neighbourhood. */
public class ReportsView {
    private final ReportService service;
    private final TableView<AreaReport> table = new TableView<>();
    private final Label totals = new Label();
    private final BorderPane root = new BorderPane();

    public ReportsView(ReportService service) {
        this.service = service;

        addColumn("Neighbourhood", AreaReport::neighborhood);
        addColumn("Available houses", r -> String.valueOf(r.availableCount()));
        addColumn("Average rent (ETB)", r -> r.averageRent().toPlainString());
        addColumn("Pending requests", r -> String.valueOf(r.pendingRequests()));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());
        BorderPane.setMargin(refreshButton, new Insets(10, 0, 0, 0));

        VBox header = new VBox(5, new Label("Neighbourhood report"), totals);
        header.setPadding(new Insets(0, 0, 10, 0));

        root.setPadding(new Insets(20));
        root.setTop(header);
        root.setCenter(table);
        root.setBottom(refreshButton);
        refresh();
    }

    public Node getView() {
        return root;
    }

    private void addColumn(String title, Function<AreaReport, String> value) {
        TableColumn<AreaReport, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }

    private void refresh() {
        try {
            List<AreaReport> reports = service.areaReports();
            table.setItems(FXCollections.observableArrayList(reports));
            int available = reports.stream().mapToInt(AreaReport::availableCount).sum();
            int pending = reports.stream().mapToInt(AreaReport::pendingRequests).sum();
            totals.setText("Available houses: " + available + "    Pending visit requests: " + pending);
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
