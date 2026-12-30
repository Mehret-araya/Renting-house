package com.betoch.ui;

import com.betoch.dao.*;
import com.betoch.exception.*;
import com.betoch.model.*;
import com.betoch.service.*;
import java.math.BigDecimal;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class SearchController {
    private static final String ANY = "Any";

    @FXML private TextField budgetField, distanceField;
    @FXML private ComboBox<String> neighborhoodBox, typeBox, landmarkBox;
    @FXML private TableView<SearchResult> table;
    @FXML private TableColumn<SearchResult, String> titleCol, areaCol, typeCol;
    @FXML private TableColumn<SearchResult, BigDecimal> rentCol;
    @FXML private TableColumn<SearchResult, Double> distanceCol;
    @FXML private TableColumn<SearchResult, PriceCategory> badgeCol;
    @FXML private Label statusLabel, detailLabel;

    private SearchService service;

    @FXML
    private void initialize() {
        column(titleCol, r -> r.property().getTitle());
        column(areaCol, r -> r.property().getNeighborhood());
        column(typeCol, r -> r.property().getHouseTypeLabel());
        column(rentCol, r -> r.property().getMonthlyRent());
        column(distanceCol, SearchResult::distanceKm);
        column(badgeCol, SearchResult::badge);

        distanceCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double km, boolean empty) {
                super.updateItem(km, empty);
                setText(empty || km == null ? "" : String.format("%.1f km", km));
            }
        });
        badgeCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(PriceCategory badge, boolean empty) {
                super.updateItem(badge, empty);
                getStyleClass().removeIf(s -> s.startsWith("badge-"));
                setText(empty || badge == null ? "" : badge.toString());
                if (!empty && badge != null) getStyleClass().add("badge-" + badge.name().toLowerCase());
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> {
            if (r == null) { detailLabel.setText(""); return; }
            String average = r.areaAverage() == null ? "" :
                    String.format(". Area average: %,.0f ETB (estimate from listings in Betoch)", r.areaAverage());
            detailLabel.setText(r.property().getDisplayDetails() + average);
        });

        SearchDAO dao = new JdbcSearchDAO();
        service = new SearchService(dao, new PriceAnalysisService(dao, new AverageBasedEvaluator()));

        typeBox.getItems().add(ANY);
        for (HouseType t : HouseType.values()) typeBox.getItems().add(t.name());
        neighborhoodBox.getItems().add(ANY);
        landmarkBox.getItems().add(ANY);
        try {
            neighborhoodBox.getItems().addAll(service.neighborhoods());
            service.landmarks().forEach(l -> landmarkBox.getItems().add(l.name()));
        } catch (DatabaseException e) {
            showError(e.getMessage());
        }
        onClear();
    }

    @FXML
    private void onSearch() {
        try {
            String area = selected(neighborhoodBox), type = selected(typeBox), place = selected(landmarkBox);
            BigDecimal budget = number(budgetField, "Budget");
            BigDecimal distance = number(distanceField, "Distance");
            Landmark landmark = place == null ? null : service.landmarks().stream()
                    .filter(l -> l.name().equals(place)).findFirst().orElse(null);
            SearchCriteria criteria = new SearchCriteria(budget, area,
                    type == null ? null : HouseType.valueOf(type), landmark,
                    distance == null ? null : distance.doubleValue());
            table.setItems(FXCollections.observableArrayList(service.search(criteria)));
            table.sort();
            statusLabel.setText(table.getItems().isEmpty()
                    ? "No homes match. Try a higher budget or a longer distance."
                    : table.getItems().size() + " available home(s)");
        } catch (InvalidInputException | DatabaseException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onClear() {
        budgetField.clear();
        distanceField.clear();
        neighborhoodBox.setValue(ANY);
        typeBox.setValue(ANY);
        landmarkBox.setValue(ANY);
        onSearch();
    }

    private static <T> void column(TableColumn<SearchResult, T> col, Function<SearchResult, T> value) {
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
    }

    private static String selected(ComboBox<String> box) {
        return ANY.equals(box.getValue()) ? null : box.getValue();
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
