
package com.betoch.ui;

import com.betoch.dao.NeighborhoodDAO;
import com.betoch.model.*;
import com.betoch.service.PropertyService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

public class LandlordPropertyView {

    private final PropertyService propertyService;
    private final NeighborhoodDAO neighborhoodDAO;
    private final Landlord landlord;
    private final Runnable onBack;

    private final VBox view = new VBox(12);

    private final TextField titleField = new TextField();
    private final TextArea descriptionField = new TextArea();
    private final TextField rentField = new TextField();
    private final TextField bedroomsField = new TextField();
    private final TextField latitudeField = new TextField();
    private final TextField longitudeField = new TextField();
    private final TextField unitDetailField = new TextField();

    private final ComboBox<Neighborhood> neighborhoodBox =
            new ComboBox<>();

    private final ComboBox<HouseType> houseTypeBox =
            new ComboBox<>();

    private final TextField floorField = new TextField();
    private final CheckBox elevatorBox =
            new CheckBox("Has elevator");

    private final TextField gardenSizeField = new TextField();
    private final CheckBox parkingBox =
            new CheckBox("Has parking");

    private final TextField blockField = new TextField();
    private final CheckBox furnishedBox =
            new CheckBox("Furnished");

    private final VBox typeFields = new VBox(8);

    private final TableView<Property> propertyTable =
            new TableView<>();
    private Property selectedProperty;

    public LandlordPropertyView(
                PropertyService propertyService,
                NeighborhoodDAO neighborhoodDAO,
                Landlord landlord,
                Runnable onBack) {

        this.propertyService = propertyService;
        this.neighborhoodDAO = neighborhoodDAO;
        this.landlord = landlord;
        this.onBack = onBack;

        buildView();
        loadNeighborhoods();
        refreshProperties();
        }

    public Parent getView() {
        return view;
    }

    private void buildView() {

        view.setPadding(Insets.EMPTY);

        Label heading = new Label("Manage My Properties");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> onBack.run());

        HBox top = new HBox(15, backButton, heading);

        descriptionField.setPromptText("Describe the property");
        descriptionField.setPrefRowCount(3);

        titleField.setPromptText("Property title");
        rentField.setPromptText("Monthly rent");
        bedroomsField.setPromptText("Number of bedrooms");
        latitudeField.setPromptText("Latitude");
        longitudeField.setPromptText("Longitude");
        unitDetailField.setPromptText("Unit details (optional)");

        houseTypeBox.setItems(
                FXCollections.observableArrayList(HouseType.values())
        );
        houseTypeBox.setPromptText("Select house type");
        houseTypeBox.setOnAction(e -> updateTypeFields());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        int row = 0;
        addRow(form, row++, "Title:", titleField);
        addRow(form, row++, "Description:", descriptionField);
        addRow(form, row++, "Monthly rent:", rentField);
        addRow(form, row++, "Bedrooms:", bedroomsField);
        addRow(form, row++, "Neighborhood:", neighborhoodBox);
        addRow(form, row++, "House type:", houseTypeBox);
        addRow(form, row++, "Latitude:", latitudeField);
        addRow(form, row++, "Longitude:", longitudeField);
        addRow(form, row++, "Unit details:", unitDetailField);

        Label typeLabel = new Label("House-type details:");
        form.add(typeLabel, 0, row);
        form.add(typeFields, 1, row);

        Button addButton = new Button("Add Property");
        addButton.setOnAction(e -> addProperty());

        Button editButton = new Button("Edit Selected");
        editButton.setOnAction(e -> editSelectedProperty());

        Button updateButton = new Button("Update Property");
        updateButton.setOnAction(e -> updateSelectedProperty());

        Button rentedButton = new Button("Mark as Rented");
        rentedButton.setOnAction(e -> markSelectedAsRented());

        Button removeButton = new Button("Remove Property");
        removeButton.setOnAction(e -> markSelectedAsRemoved());


        VBox formSection = new VBox(
                10,
                new Label("Manage Properties"),
                form,
                addButton,
                editButton,
                updateButton,
                rentedButton,
                removeButton
        );
        buildPropertyTable();

        VBox content = new VBox(12);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
                top,
                new Separator(),
                formSection,
                new Separator(),
                new Label("My Properties"),
                propertyTable
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        view.getChildren().setAll(scrollPane);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private void addRow(
            GridPane grid,
            int row,
            String label,
            javafx.scene.Node field) {

        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
    }

    private void updateTypeFields() {

        typeFields.getChildren().clear();

        HouseType selected = houseTypeBox.getValue();

        if (selected == null) {
            return;
        }

        switch (selected) {

            case APARTMENT -> {
                floorField.setPromptText("Floor number");
                typeFields.getChildren().addAll(
                        new Label("Floor number:"),
                        floorField,
                        elevatorBox
                );
            }

            case VILLA -> {
                gardenSizeField.setPromptText("Garden size");
                typeFields.getChildren().addAll(
                        new Label("Garden size:"),
                        gardenSizeField,
                        parkingBox
                );
            }

            case CONDOMINIUM -> {
                blockField.setPromptText("Block");
                typeFields.getChildren().addAll(
                        new Label("Block:"),
                        blockField
                );
            }

            case STUDIO -> typeFields.getChildren().add(furnishedBox);
        }
    }

    private void loadNeighborhoods() {

        try {
            List<Neighborhood> neighborhoods =
                    neighborhoodDAO.findAll();

            neighborhoodBox.setItems(
                    FXCollections.observableArrayList(neighborhoods)
            );

        } catch (RuntimeException e) {
            showError("Could not load neighborhoods: " + e.getMessage());
        }
    }

    private void addProperty() {

        try {
            String title = titleField.getText().trim();
            String description = descriptionField.getText().trim();

            BigDecimal rent =
                    new BigDecimal(rentField.getText().trim());

            int bedrooms =
                    Integer.parseInt(bedroomsField.getText().trim());

            BigDecimal latitude =
                    new BigDecimal(latitudeField.getText().trim());

            BigDecimal longitude =
                    new BigDecimal(longitudeField.getText().trim());

            Neighborhood neighborhood = neighborhoodBox.getValue();
            HouseType type = houseTypeBox.getValue();

            if (neighborhood == null || type == null) {
                throw new IllegalArgumentException(
                        "Select a neighborhood and house type."
                );
            }

            Property property = createProperty(
                    type,
                    title,
                    description,
                    rent,
                    bedrooms,
                    neighborhood.id()
            );

            property.setLatitude(latitude);
            property.setLongitude(longitude);
            property.setUnitDetail(unitDetailField.getText().trim());

            propertyService.createProperty(landlord, property);

            showInfo("Property added successfully.");
            clearForm();
            refreshProperties();
        } catch (NumberFormatException e) {
            showError("Enter valid numbers for rent, bedrooms, coordinates, and house-type details.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not add property: " + e.getMessage());
        }
    }
     private void refreshProperties() {
        try {
                var properties = propertyService.getMyProperties(landlord);

                propertyTable.setItems(
                        FXCollections.observableArrayList(properties)
                );

                } catch (RuntimeException e) {
                        showError("Could not load your properties: " + e.getMessage());
                }
        }


    private void updateSelectedProperty() {

        if (selectedProperty == null) {
            showError("Please select a property and click Edit Selected first.");
            return;
        }

        try {
            String title = titleField.getText().trim();
            String description = descriptionField.getText().trim();

            BigDecimal rent =
                    new BigDecimal(rentField.getText().trim());

            int bedrooms =
                    Integer.parseInt(bedroomsField.getText().trim());

            BigDecimal latitude =
                    new BigDecimal(latitudeField.getText().trim());

            BigDecimal longitude =
                    new BigDecimal(longitudeField.getText().trim());

            Neighborhood neighborhood = neighborhoodBox.getValue();
            HouseType type = houseTypeBox.getValue();

            if (neighborhood == null || type == null) {
                throw new IllegalArgumentException(
                        "Select a neighborhood and house type."
                );
            }

            Property updatedProperty = createProperty(
                    type,
                    title,
                    description,
                    rent,
                    bedrooms,
                    neighborhood.id()
            );

            // Preserve the existing property's identity and status.
            updatedProperty.setPropertyId(selectedProperty.getPropertyId());
            updatedProperty.setStatus(selectedProperty.getStatus());

            updatedProperty.setLatitude(latitude);
            updatedProperty.setLongitude(longitude);
            updatedProperty.setUnitDetail(unitDetailField.getText().trim());

            propertyService.updateProperty(landlord, updatedProperty);
            showInfo("Property updated successfully.");

            clearForm();
            selectedProperty = null;
            refreshProperties();

        } catch (NumberFormatException e) {
            showError("Enter valid numbers for rent, bedrooms, coordinates, and house-type details.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not update property: " + e.getMessage());
        }
    }
    private void markSelectedAsRented() {

    if (selectedProperty == null) {
        showError("Please select a property first.");
        return;
    }

    try {
        propertyService.markRented(
                landlord,
                selectedProperty.getPropertyId()
        );

        showInfo("Property successfully marked as RENTED.");

        clearForm();
        selectedProperty = null;
        refreshProperties();

    } catch (RuntimeException e) {
        showError("Could not mark property as rented: " + e.getMessage());
    }
}
private void markSelectedAsRemoved() {
        if (selectedProperty == null) {
                showError("Please select a property first.");
                return;
        }

        try {
                propertyService.markRemoved(
                        landlord,
                        selectedProperty.getPropertyId()
                );

                showInfo("Property successfully removed.");

                clearForm();
                selectedProperty = null;
                refreshProperties();

        } catch (RuntimeException e) {
                showError("Could not remove property: " + e.getMessage());
        }
}

    private void editSelectedProperty() {
        if (selectedProperty == null) {
            showError("Please select a property from the table first.");
            return;
        }

        titleField.setText(selectedProperty.getTitle());
        descriptionField.setText(selectedProperty.getDescription());
        rentField.setText(selectedProperty.getMonthlyRent().toString());
        bedroomsField.setText(
                String.valueOf(selectedProperty.getBedrooms())
        );

        latitudeField.setText(selectedProperty.getLatitude().toString());
        longitudeField.setText(selectedProperty.getLongitude().toString());
        unitDetailField.setText(selectedProperty.getUnitDetail());

        houseTypeBox.setValue(selectedProperty.getHouseType());

        for (Neighborhood neighborhood : neighborhoodBox.getItems()) {
            if (neighborhood.id() == selectedProperty.getNeighborhoodId()) {
                neighborhoodBox.setValue(neighborhood);
                break;
            }
        }

        updateTypeFields();

        // Load the property-specific details.
        if (selectedProperty instanceof Apartment apartment) {
            floorField.setText(String.valueOf(apartment.getFloorNumber()));
            elevatorBox.setSelected(apartment.hasElevator());

        } else if (selectedProperty instanceof Villa villa) {
            gardenSizeField.setText(villa.getGardenSize().toString());
            parkingBox.setSelected(villa.hasParking());

        } else if (selectedProperty instanceof Condominium condominium) {
            blockField.setText(condominium.getBlock());

        } else if (selectedProperty instanceof Studio studio) {
            furnishedBox.setSelected(studio.isFurnished());
        }
    }

    private Property createProperty(
            HouseType type,
            String title,
            String description,
            BigDecimal rent,
            int bedrooms,
            long neighborhoodId) {

        Property.PropertyStatus status =
                Property.PropertyStatus.AVAILABLE;

        return switch (type) {

            case APARTMENT -> new Apartment(
                    title,
                    description,
                    rent,
                    bedrooms,
                    landlord.getUserId(),
                    neighborhoodId,
                    status,
                    Integer.parseInt(floorField.getText().trim()),
                    elevatorBox.isSelected()
            );

            case VILLA -> new Villa(
                    title,
                    description,
                    rent,
                    bedrooms,
                    landlord.getUserId(),
                    neighborhoodId,
                    status,
                    new BigDecimal(gardenSizeField.getText().trim()),
                    parkingBox.isSelected()
            );

            case CONDOMINIUM -> new Condominium(
                    title,
                    description,
                    rent,
                    bedrooms,
                    landlord.getUserId(),
                    neighborhoodId,
                    status,
                    blockField.getText().trim()
            );

            case STUDIO -> new Studio(
                    title,
                    description,
                    rent,
                    bedrooms,
                    landlord.getUserId(),
                    neighborhoodId,
                    status,
                    furnishedBox.isSelected()
            );
        };
    }

    private void buildPropertyTable() {

        TableColumn<Property, String> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getPropertyId())
                ));

        TableColumn<Property, String> titleColumn =
                new TableColumn<>("Title");
        titleColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getTitle()));

        TableColumn<Property, String> typeColumn =
                new TableColumn<>("House Type");
        typeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getHouseTypeLabel()
                ));

        TableColumn<Property, String> rentColumn =
                new TableColumn<>("Monthly Rent");
        rentColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getMonthlyRent().toString()
                ));

        TableColumn<Property, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getStatus().name()
                ));

        TableColumn<Property, String> detailsColumn =
                new TableColumn<>("Details");
        detailsColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getDisplayDetails()
                ));

        propertyTable.getColumns().addAll(
                idColumn,
                titleColumn,
                typeColumn,
                rentColumn,
                statusColumn,
                detailsColumn
        );

        propertyTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        propertyTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) -> {
                selectedProperty = newValue;
            });
    }
    private void clearForm() {

        titleField.clear();
        descriptionField.clear();
        rentField.clear();
        bedroomsField.clear();
        latitudeField.clear();
        longitudeField.clear();
        unitDetailField.clear();

        neighborhoodBox.getSelectionModel().clearSelection();
        houseTypeBox.getSelectionModel().clearSelection();

        floorField.clear();
        gardenSizeField.clear();
        blockField.clear();

        elevatorBox.setSelected(false);
        parkingBox.setSelected(false);
        furnishedBox.setSelected(false);

        typeFields.getChildren().clear();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}