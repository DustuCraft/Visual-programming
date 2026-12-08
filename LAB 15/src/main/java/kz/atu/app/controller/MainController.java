package kz.atu.app.controller;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.Trip;
import kz.atu.app.model.TripStatus;
import kz.atu.app.repository.RepositoryException;
import kz.atu.app.service.TripService;
import kz.atu.app.util.Alerts;
import kz.atu.app.util.AppPaths;
import kz.atu.app.util.Backgrounds;
import kz.atu.app.util.Format;
import kz.atu.app.util.Views;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Главное окно: список путёвок, поиск, фильтр, карточка выбранной поездки. */
public class MainController {
    private static final String ALL_STATUSES = "Все статусы";

    @FXML private StackPane rootPane;
    @FXML private ImageView bgImage;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label countLabel;

    @FXML private TableView<Trip> tripTable;
    @FXML private TableColumn<Trip, String> colTitle;
    @FXML private TableColumn<Trip, String> colPlace;
    @FXML private TableColumn<Trip, String> colDates;
    @FXML private TableColumn<Trip, Number> colNights;
    @FXML private TableColumn<Trip, String> colStatus;
    @FXML private TableColumn<Trip, String> colPrice;

    @FXML private Label detailTitle;
    @FXML private Label detailPlace;
    @FXML private Label detailDates;
    @FXML private Label detailStatus;
    @FXML private Label detailHotel;
    @FXML private Label detailTotal;
    @FXML private Label detailPerPerson;
    @FXML private ListView<PlanItem> detailItems;

    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button planButton;

    private TripService service;
    private final ObservableList<Trip> rows = FXCollections.observableArrayList();

    /** Вызывается из MainApp после загрузки FXML. */
    public void init(TripService service) {
        this.service = service;
        refresh(null);
    }

    @FXML
    private void initialize() {
        Backgrounds.install(bgImage, rootPane);

        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colPlace.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDestination() + ", " + c.getValue().getCountry()));
        colDates.setCellValueFactory(c -> new SimpleStringProperty(
                Format.range(c.getValue().getStartDate(), c.getValue().getEndDate())));
        colNights.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().nights()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        colPrice.setCellValueFactory(c -> new SimpleStringProperty(Format.money(c.getValue().total())));
        tripTable.setItems(rows);
        tripTable.setPlaceholder(new Label("Путёвок не найдено. Нажмите «Добавить», чтобы создать первую."));

        tripTable.setRowFactory(tv -> {
            TableRow<Trip> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    onPlan();
                }
            });
            return row;
        });
        tripTable.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                onDelete();
            } else if (e.getCode() == KeyCode.ENTER) {
                onPlan();
            }
        });
        tripTable.getSelectionModel().selectedItemProperty().addListener((o, old, now) -> showDetails(now));

        List<String> statuses = new ArrayList<>();
        statuses.add(ALL_STATUSES);
        for (TripStatus s : TripStatus.values()) {
            statuses.add(s.getLabel());
        }
        statusFilter.setItems(FXCollections.observableArrayList(statuses));
        statusFilter.setValue(ALL_STATUSES);
        statusFilter.valueProperty().addListener((o, a, b) -> refresh(selected()));
        searchField.textProperty().addListener((o, a, b) -> refresh(selected()));

        detailItems.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PlanItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String day = item.getDate() == null ? "" : item.getDate().format(Format.SHORT_DATE) + "  ";
                    setText(day + item.getTitle());
                }
            }
        });
        detailItems.setPlaceholder(new Label("План пока пуст"));
        showDetails(null);
    }

    // ---------- действия ----------

    @FXML
    private void onAdd() {
        Trip draft = new Trip();
        draft.setStartDate(LocalDate.now().plusDays(30));
        draft.setEndDate(LocalDate.now().plusDays(37));
        TripFormController form = Views.showDialog(window(), "trip-form.fxml", "Новая путёвка", false,
                (TripFormController c) -> c.setup(service, null, draft));
        if (form.isSaved()) {
            searchField.clear();
            statusFilter.setValue(ALL_STATUSES);
            refresh(form.getResult());
        }
    }

    @FXML
    private void onEdit() {
        Trip trip = selected();
        if (trip == null) {
            return;
        }
        TripFormController form = Views.showDialog(window(), "trip-form.fxml", "Редактирование путёвки", false,
                (TripFormController c) -> c.setup(service, trip, trip.copy()));
        if (form.isSaved()) {
            refresh(trip);
        }
    }

    @FXML
    private void onDelete() {
        Trip trip = selected();
        if (trip == null) {
            return;
        }
        if (Alerts.confirm(window(), "Удалить путёвку «" + trip.getTitle() + "»?",
                "Вместе с путёвкой будет удалён весь её план. Действие нельзя отменить.")) {
            try {
                service.remove(trip);
            } catch (RepositoryException e) {
                Alerts.error(window(), "Не удалось сохранить изменения", e.getMessage());
            }
            refresh(null);
        }
    }

    @FXML
    private void onPlan() {
        Trip trip = selected();
        if (trip == null) {
            return;
        }
        Views.<PlanController>showDialog(window(), "plan-view.fxml", "План поездки — " + trip.getTitle(), true,
                c -> c.setup(service, trip));
        refresh(trip);
    }

    @FXML
    private void onSave() {
        try {
            service.save();
            Alerts.info(window(), "Данные сохранены", "Файл: " + AppPaths.dataFile());
        } catch (RepositoryException e) {
            Alerts.error(window(), "Не удалось сохранить данные", e.getMessage());
        }
    }

    @FXML
    private void onExit() {
        Platform.exit();
    }

    @FXML
    private void onAbout() {
        Alerts.info(window(), "Планировщик путешествий 1.0",
                "Лабораторная работа №15. Вариант 17.\n\n"
                        + "Путёвки с отелем и планом поездки: достопримечательности, экскурсии, транспорт, питание.\n"
                        + "Данные хранятся в файле:\n" + AppPaths.dataFile());
    }

    // ---------- вспомогательные методы ----------

    private void refresh(Trip toSelect) {
        if (service == null) {
            return;
        }
        TripStatus status = TripStatus.fromLabel(statusFilter.getValue());
        rows.setAll(service.search(searchField.getText(), status));
        countLabel.setText("Показано " + rows.size() + " из " + service.getAll().size());

        if (toSelect != null && rows.contains(toSelect)) {
            tripTable.getSelectionModel().select(toSelect);
            tripTable.scrollTo(toSelect);
        } else if (!rows.isEmpty()) {
            tripTable.getSelectionModel().selectFirst();
        } else {
            showDetails(null);
        }
    }

    private void showDetails(Trip t) {
        boolean has = t != null;
        editButton.setDisable(!has);
        deleteButton.setDisable(!has);
        planButton.setDisable(!has);
        if (!has) {
            detailTitle.setText("Выберите путёвку");
            detailPlace.setText("");
            detailDates.setText("");
            detailStatus.setText("");
            detailHotel.setText("");
            detailTotal.setText("");
            detailPerPerson.setText("");
            detailItems.setItems(FXCollections.observableArrayList());
            return;
        }
        Backgrounds.apply(bgImage, rootPane, t.getBackground());
        detailTitle.setText(t.getTitle());
        detailPlace.setText(t.getDestination() + ", " + t.getCountry());
        detailDates.setText(Format.range(t.getStartDate(), t.getEndDate())
                + "\n" + Format.nightsWord(t.nights()) + "  ·  " + t.getTravelers() + " чел.");
        detailStatus.setText(t.getStatus().getLabel());
        detailHotel.setText(t.getHotelName().isEmpty() ? "Отель не указан"
                : t.getHotelName() + "  " + Format.stars(t.getHotelStars()));
        detailTotal.setText(Format.money(t.total()));
        detailPerPerson.setText("≈ " + Format.money(t.perPerson()) + " на человека");
        detailItems.setItems(FXCollections.observableArrayList(t.sortedItems()));
    }

    private Trip selected() {
        return tripTable.getSelectionModel().getSelectedItem();
    }

    private Window window() {
        return rootPane.getScene().getWindow();
    }
}
