package com.betoch.ui;

import com.betoch.exception.DatabaseException;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.*;
import com.betoch.service.SearchService;
import com.betoch.service.VisitService;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Tenant search screen: filters on the left, results with price badges in the middle. */
public final class SearchView {
    private final SearchService service;
    private final VisitService visitService;
    private final long tenantId;
    private final Consumer<Long> onRequestVisit;
    private final Runnable onBack;
    private final BorderPane root = new BorderPane();
    private final TextField budget = new TextField();
    private final TextField distance = new TextField();
    private final ComboBox<Object> area = new ComboBox<>();
    private final ComboBox<Object> type = new ComboBox<>();
    private final ComboBox<Object> landmark = new ComboBox<>();
    private final TableView<SearchResult> table = new TableView<>();
    private final Label status = new Label();
    private final Label detail = new Label();
    private final Map<Long, String> areaNames = new HashMap<>();
    private static final String ANY = "Any";

    public SearchView(SearchService service) {
            this(service, null, 0, id -> {}, null);
        }

        public SearchView(
                SearchService service,
                VisitService visitService,
                long tenantId,
                Consumer<Long> onRequestVisit) {
            this(service, visitService, tenantId, onRequestVisit, null);
        }

        public SearchView(
                SearchService service,
                VisitService visitService,
                long tenantId,
                Consumer<Long> onRequestVisit,
                Runnable onBack) {

            this.service = Objects.requireNonNull(service);
            this.visitService = visitService;
            this.tenantId = tenantId;
            this.onRequestVisit = Objects.requireNonNull(onRequestVisit);
            this.onBack = onBack;

        Button search = new Button("Search");
        search.setOnAction(e -> search());
        search.setDefaultButton(true);
        Button clear = new Button("Clear filters");
        clear.setOnAction(e -> clear());

        VBox filters = new VBox(6,
                new Label("Maximum rent (ETB)"), budget,
                new Label("Neighbourhood"), area,
                new Label("House type"), type,
                new Label("Near landmark"), landmark,
                new Label("Maximum distance (km)"), distance,
                search, clear);
        filters.setPadding(new Insets(0, 16, 0, 0));
        filters.setPrefWidth(230);
        for (ComboBox<Object> box : List.of(area, type, landmark)) box.setMaxWidth(Double.MAX_VALUE);
        search.setMaxWidth(Double.MAX_VALUE);
        clear.setMaxWidth(Double.MAX_VALUE);

        column("Listing", 190, r -> r.property().getTitle());
        column("Neighbourhood", 120, r -> areaNames.get(r.property().getNeighborhoodId()));
        column("Type", 105, r -> r.property().getHouseTypeLabel());
        column("Rent (ETB)", 90, r -> r.property().getMonthlyRent());
        TableColumn<SearchResult, Double> km = column("Distance", 75, SearchResult::distanceKm);
        km.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? "" : String.format("%.1f km", value));
            }
        });
        TableColumn<SearchResult, PriceCategory> badge = column("Price", 125, SearchResult::badge);
        badge.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(PriceCategory value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? "" : value.toString());
                setStyle(empty || value == null ? "" : switch (value) {
                    case BELOW_MARKET -> "-fx-background-color: #d7f0dc; -fx-text-fill: #14532d;";
                    case FAIR_PRICE -> "-fx-background-color: #dbe8fb; -fx-text-fill: #1e3a8a;";
                    case ABOVE_AVERAGE -> "-fx-background-color: #fde6c4; -fx-text-fill: #7c3a00;";
                    case NOT_ENOUGH_DATA -> "-fx-background-color: #e8e8e8; -fx-text-fill: #444444;";
                });
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> {
            if (r == null) { detail.setText(""); return; }
            String average = r.areaAverage() == null ? "" :
                    String.format("%nArea average: %,.0f ETB (estimate from listings in Betoch)", r.areaAverage());
            Property p = r.property();
            detail.setText(p.getBedrooms() + " bedroom(s). " + p.getUnitDetail() + average);
        });
        detail.setWrapText(true);

        if (onBack != null) {
            Button back = new Button("Back to Dashboard");
            back.setOnAction(event -> onBack.run());

            HBox navigation = new HBox(back);
            navigation.setPadding(new Insets(10));

            root.setTop(navigation);
        }
        root.setLeft(filters);
        root.setCenter(table);
        Button requestVisit = new Button("Request Visit");
            requestVisit.setDisable(true);
            requestVisit.setVisible(visitService != null);
            requestVisit.setManaged(visitService != null);

            table.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldValue, selected) -> requestVisit.setDisable(selected == null)
            );

            requestVisit.setOnAction(event -> {
                SearchResult selected = table.getSelectionModel().getSelectedItem();
                if (selected != null && visitService != null) {
                    onRequestVisit.accept(selected.property().getPropertyId());
                }
            });

            root.setBottom(new VBox(8, status, detail, requestVisit));
                load();
    }

    public Node getView() { return root; }

    private void load() {
        try {
            area.getItems().add(ANY);
            for (Neighborhood n : service.neighborhoods()) {
                areaNames.put(n.id(), n.name());
                area.getItems().add(n);
            }
            type.getItems().add(ANY);
            type.getItems().addAll((Object[]) HouseType.values());
            landmark.getItems().add(ANY);
            landmark.getItems().addAll(service.landmarks());
            clear();
        } catch (DatabaseException e) {
            showError(e.getMessage());
        }
    }

    private void clear() {
        budget.clear();
        distance.clear();
        area.setValue(ANY);
        type.setValue(ANY);
        landmark.setValue(ANY);
        search();
    }

    private void search() {
        try {
            BigDecimal maxBudget = number(budget, "Budget");
            BigDecimal maxKm = number(distance, "Distance");
            SearchCriteria criteria = new SearchCriteria(maxBudget,
                    area.getValue() instanceof Neighborhood n ? n.id() : null,
                    type.getValue() instanceof HouseType t ? t : null,
                    landmark.getValue() instanceof Landmark l ? l : null,
                    maxKm == null ? null : maxKm.doubleValue());
            table.setItems(FXCollections.observableArrayList(service.search(criteria)));
            table.sort();
            status.setText(table.getItems().isEmpty()
                    ? "No homes match. Try a higher budget or a longer distance."
                    : table.getItems().size() + " available home(s)");
        } catch (InvalidInputException | DatabaseException e) {
            showError(e.getMessage());
        }
    }

    private <T> TableColumn<SearchResult, T> column(String title, double width, Function<SearchResult, T> value) {
        TableColumn<SearchResult, T> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        table.getColumns().add(col);
        return col;
    }

    private static BigDecimal number(TextField field, String name) {
        String text = field.getText().trim().replace(",", "");
        if (text.isEmpty()) return null;
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(name + " must be a number.");
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
