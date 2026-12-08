package kz.atu.app.controller;

import kz.atu.app.model.PlanItem;
import kz.atu.app.model.PlanItemType;
import kz.atu.app.model.Trip;
import kz.atu.app.repository.RepositoryException;
import kz.atu.app.service.TripService;
import kz.atu.app.util.Alerts;
import kz.atu.app.util.Format;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Форма пункта плана (достопримечательность, экскурсия, транспорт ...). */
public class PlanItemFormController {
    @FXML private Label formTitle;
    @FXML private Label rangeHint;
    @FXML private ComboBox<PlanItemType> typeBox;
    @FXML private TextField titleField;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField costField;
    @FXML private TextArea notesArea;

    private TripService service;
    private Trip trip;
    private PlanItem original;
    private PlanItem draft;
    private PlanItem result;
    private boolean saved;

    @FXML
    private void initialize() {
        typeBox.setItems(FXCollections.observableArrayList(PlanItemType.values()));
        datePicker.setConverter(Format.dateConverter());
    }

    public void setup(TripService service, Trip trip, PlanItem original, PlanItem draft) {
        this.service = service;
        this.trip = trip;
        this.original = original;
        this.draft = draft;
        formTitle.setText(original == null ? "Новый пункт плана" : "Редактирование пункта плана");
        rangeHint.setText("Даты поездки: " + Format.date(trip.getStartDate()) + " — " + Format.date(trip.getEndDate()));

        typeBox.setValue(draft.getType());
        titleField.setText(draft.getTitle());
        datePicker.setValue(draft.getDate());
        timeField.setText(draft.getTime());
        costField.setText(draft.getCost() == 0 ? "" : String.valueOf((long) draft.getCost()));
        notesArea.setText(draft.getNotes());
    }

    @FXML
    private void onSave() {
        List<String> errors = new ArrayList<>();
        draft.setType(typeBox.getValue());
        draft.setTitle(titleField.getText().trim());
        draft.setDate(datePicker.getValue());
        draft.setTime(timeField.getText().trim());
        draft.setNotes(notesArea.getText().trim());

        if (costField.getText().isBlank()) {
            draft.setCost(0);
        } else {
            Double cost = Format.parseNumber(costField.getText());
            if (cost == null) {
                errors.add("Стоимость должна быть числом.");
                draft.setCost(0);
            } else {
                draft.setCost(cost);
            }
        }

        errors.addAll(service.validate(draft, trip));
        if (!errors.isEmpty()) {
            Alerts.validation(window(), errors);
            return;
        }

        try {
            if (original == null) {
                service.addItem(trip, draft);
                result = draft;
            } else {
                service.updateItem(original, draft);
                result = original;
            }
        } catch (RepositoryException e) {
            Alerts.error(window(), "Не удалось сохранить данные", e.getMessage());
            return;
        }
        saved = true;
        window().close();
    }

    @FXML
    private void onCancel() {
        window().close();
    }

    public boolean isSaved() {
        return saved;
    }

    public PlanItem getResult() {
        return result;
    }

    private Stage window() {
        return (Stage) titleField.getScene().getWindow();
    }
}
