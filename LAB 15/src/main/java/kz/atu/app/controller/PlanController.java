package kz.atu.app.controller;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.PlanItemType;
import kz.atu.app.model.Trip;
import kz.atu.app.repository.RepositoryException;
import kz.atu.app.service.TripService;
import kz.atu.app.util.Alerts;
import kz.atu.app.util.Backgrounds;
import kz.atu.app.util.Format;
import kz.atu.app.util.Views;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Окно плана поездки: отель + список достопримечательностей, экскурсий, транспорта и т.д. */
public class PlanController {
    private static final String ALL_TYPES = "Все типы";

    @FXML private StackPane rootPane;
    @FXML private ImageView bgImage;
    @FXML private Label headerTitle;
    @FXML private Label headerPlace;
    @FXML private Label hotelLabel;
    @FXML private Label hotelCost;
    @FXML private ComboBox<String> typeFilter;
    @FXML private Label countLabel;

    @FXML private TableView<PlanItem> itemTable;
    @FXML private TableColumn<PlanItem, String> colDate;
    @FXML private TableColumn<PlanItem, String> colTime;
    @FXML private TableColumn<PlanItem, String> colType;
    @FXML private TableColumn<PlanItem, String> colTitle;
    @FXML private TableColumn<PlanItem, String> colCost;
    @FXML private TableColumn<PlanItem, String> colNotes;

    @FXML private Label itemsTotal;
    @FXML private Label grandTotal;
    @FXML private Label perPerson;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    private TripService service;
    private Trip trip;
    private final ObservableList<PlanItem> rows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        Backgrounds.install(bgImage, rootPane);

        colDate.setCellValueFactory(c -> new SimpleStringProperty(Format.date(c.getValue().getDate())));
        colTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().getLabel()));
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colCost.setCellValueFactory(c -> new SimpleStringProperty(Format.money(c.getValue().getCost())));
        colNotes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotes()));
        itemTable.setItems(rows);
        itemTable.setPlaceholder(new Label("В плане пока ничего нет. Нажмите «Добавить пункт»."));
        itemTable.setRowFactory(tv -> {
            TableRow<PlanItem> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    onEdit();
                }
            });
            return row;
        });
        itemTable.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                onDelete();
            }
        });
        itemTable.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> updateButtons());

        List<String> types = new ArrayList<>();
        types.add(ALL_TYPES);
        for (PlanItemType t : PlanItemType.values()) {
            types.add(t.getLabel());
        }
        typeFilter.setItems(FXCollections.observableArrayList(types));
        typeFilter.setValue(ALL_TYPES);
        typeFilter.valueProperty().addListener((o, a, b) -> refresh());
    }

    public void setup(TripService service, Trip trip) {
        this.service = service;
        this.trip = trip;
        Backgrounds.apply(bgImage, rootPane, trip.getBackground());
        headerTitle.setText(trip.getTitle());
        headerPlace.setText(trip.getDestination() + ", " + trip.getCountry() + "  ·  "
                + Format.date(trip.getStartDate()) + " — " + Format.date(trip.getEndDate())
                + "  ·  " + Format.nightsWord(trip.nights()));
        refresh();
    }

    @FXML
    private void onAdd() {
        PlanItem draft = new PlanItem();
        draft.setDate(trip.getStartDate());
        PlanItemFormController form = Views.showDialog(window(), "plan-item-form.fxml", "Новый пункт плана", false,
                (PlanItemFormController c) -> c.setup(service, trip, null, draft));
        if (form.isSaved()) {
            refresh();
            itemTable.getSelectionModel().select(form.getResult());
        }
    }

    @FXML
    private void onEdit() {
        PlanItem item = itemTable.getSelectionModel().getSelectedItem();
        if (item == null) {
            return;
        }
        PlanItemFormController form = Views.showDialog(window(), "plan-item-form.fxml", "Редактирование пункта", false,
                (PlanItemFormController c) -> c.setup(service, trip, item, item.copy()));
        if (form.isSaved()) {
            refresh();
            itemTable.getSelectionModel().select(item);
        }
    }

    @FXML
    private void onDelete() {
        PlanItem item = itemTable.getSelectionModel().getSelectedItem();
        if (item == null) {
            return;
        }
        if (Alerts.confirm(window(), "Удалить пункт «" + item.getTitle() + "»?", "Действие нельзя отменить.")) {
            try {
                service.removeItem(trip, item);
            } catch (RepositoryException e) {
                Alerts.error(window(), "Не удалось сохранить изменения", e.getMessage());
            }
            refresh();
        }
    }

    @FXML
    private void onClose() {
        window().close();
    }

    private void refresh() {
        PlanItemType type = PlanItemType.fromLabel(typeFilter.getValue());
        rows.setAll(trip.sortedItems().stream()
                .filter(i -> type == null || i.getType() == type)
                .collect(Collectors.toList()));
        countLabel.setText("Пунктов: " + rows.size() + " из " + trip.getItems().size());

        hotelLabel.setText(trip.getHotelName().isEmpty() ? "Отель не указан"
                : trip.getHotelName() + "  " + Format.stars(trip.getHotelStars()));
        hotelCost.setText(Format.nightsWord(trip.nights()) + " × " + Format.money(trip.getHotelPricePerNight())
                + " = " + Format.money(trip.hotelTotal()));
        itemsTotal.setText(Format.money(trip.itemsTotal()));
        grandTotal.setText(Format.money(trip.total()));
        perPerson.setText(Format.money(trip.perPerson()) + " на человека (" + trip.getTravelers() + " чел.)");
        updateButtons();
    }

    private void updateButtons() {
        boolean none = itemTable.getSelectionModel().getSelectedItem() == null;
        editButton.setDisable(none);
        deleteButton.setDisable(none);
    }

    private Stage window() {
        return (Stage) rootPane.getScene().getWindow();
    }
}
