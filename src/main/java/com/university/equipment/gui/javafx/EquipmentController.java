package com.university.equipment.gui.javafx;

import java.util.Comparator;

import com.university.equipment.gui.SampleData;
import com.university.equipment.model.Category;
import com.university.equipment.model.Equipment;
import com.university.equipment.model.GenericEquipment;
import com.university.equipment.model.Status;
import com.university.equipment.repository.EquipmentRepository;
import com.university.equipment.repository.InMemoryEquipmentRepository;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Chapter 4 exercise: the logic is intentionally kept in the event handlers
 * of this controller. A later chapter separates it from the interface.
 */
public class EquipmentController {

    @FXML private TableView<Equipment> equipmentTable;
    @FXML private TableColumn<Equipment, Integer> idColumn;
    @FXML private TableColumn<Equipment, String> nameColumn;
    @FXML private TableColumn<Equipment, Category> categoryColumn;
    @FXML private TableColumn<Equipment, Status> statusColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private ComboBox<Status> statusComboBox;
    @FXML private Label selectedLabel;

    private final EquipmentRepository repository =
            new InMemoryEquipmentRepository();

    private final ObservableList<Equipment> equipmentList =
            FXCollections.observableArrayList();

    private FilteredList<Equipment> filteredList;

    private int nextId;

    @FXML
    public void initialize() {

        SampleData.populate(repository);
        nextId = SampleData.nextFreeId(repository);

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        categoryComboBox.setItems(
                FXCollections.observableArrayList(Category.values())
        );
        statusComboBox.setItems(
                FXCollections.observableArrayList(Status.values())
        );
        categoryComboBox.getSelectionModel().selectFirst();
        statusComboBox.getSelectionModel().selectFirst();

        // Live search: a FilteredList wraps the data shown by the table.
        filteredList = new FilteredList<>(equipmentList, e -> true);

        equipmentTable.setItems(filteredList);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    String keyword = newValue.trim().toLowerCase();

                    filteredList.setPredicate(equipment ->
                            keyword.isEmpty()
                                    || equipment.getName()
                                            .toLowerCase()
                                            .contains(keyword)
                    );
                }
        );

        // The label always reflects the selected row.
        selectedLabel.textProperty().bind(
                Bindings.createStringBinding(
                        () -> {
                            Equipment selected = equipmentTable
                                    .getSelectionModel()
                                    .getSelectedItem();

                            return selected == null
                                    ? "No equipment selected"
                                    : "Selected: " + selected.getName();
                        },
                        equipmentTable.getSelectionModel()
                                .selectedItemProperty()
                )
        );

        loadEquipment();
    }

    @FXML
    private void handleAdd() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Name is required.");
            return;
        }

        Equipment equipment = new GenericEquipment(
                nextId++,
                name,
                categoryComboBox.getValue()
        );

        equipment.setStatus(statusComboBox.getValue());

        repository.save(equipment);

        nameField.clear();

        loadEquipment();

        showAlert(Alert.AlertType.INFORMATION,
                "Equipment added successfully.");
    }

    @FXML
    private void handleDelete() {

        Equipment selected =
                equipmentTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Please select an equipment row.");
            return;
        }

        repository.delete(selected.getId());

        loadEquipment();

        showAlert(Alert.AlertType.INFORMATION, "Equipment deleted.");
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        loadEquipment();
    }

    private void loadEquipment() {
        equipmentList.setAll(
                repository.findAll()
                        .stream()
                        .sorted(Comparator.comparingInt(Equipment::getId))
                        .toList()
        );
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
