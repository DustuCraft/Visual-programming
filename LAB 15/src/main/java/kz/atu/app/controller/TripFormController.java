package kz.atu.app.controller;

import kz.atu.app.model.Trip;
import kz.atu.app.model.TripStatus;
import kz.atu.app.repository.RepositoryException;
import kz.atu.app.service.TripService;
import kz.atu.app.util.Alerts;
import kz.atu.app.util.Backgrounds;
import kz.atu.app.util.Format;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/** Форма создания / редактирования путёвки. */
public class TripFormController {
    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextField destinationField;
    @FXML private TextField countryField;
    @FXML private DatePicker startPicker;
    @FXML private DatePicker endPicker;
    @FXML private TextField travelersField;
    @FXML private ComboBox<TripStatus> statusBox;
    @FXML private ComboBox<Backgrounds.Background> backgroundBox;
    @FXML private ImageView preview;
    @FXML private TextField hotelField;
    @FXML private ComboBox<Integer> starsBox;
    @FXML private TextField priceField;

    private TripService service;
    private Trip original;   // null, если создаём новую
    private Trip draft;      // редактируемая копия
    private boolean saved;
    private Trip result;

    @FXML
    private void initialize() {
        statusBox.setItems(FXCollections.observableArrayList(TripStatus.values()));
        backgroundBox.setItems(FXCollections.observableArrayList(Backgrounds.ALL));
        starsBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        startPicker.setConverter(Format.dateConverter());
        endPicker.setConverter(Format.dateConverter());
        backgroundBox.valueProperty().addListener((o, a, b) -> {
            if (b != null) {
                preview.setImage(Backgrounds.image(b.key()));
            }
        });
    }

    public void setup(TripService service, Trip original, Trip draft) {
        this.service = service;
        this.original = original;
        this.draft = draft;
        formTitle.setText(original == null ? "Новая путёвка" : "Редактирование путёвки");

        titleField.setText(draft.getTitle());
        destinationField.setText(draft.getDestination());
        countryField.setText(draft.getCountry());
        startPicker.setValue(draft.getStartDate());
        endPicker.setValue(draft.getEndDate());
        travelersField.setText(String.valueOf(draft.getTravelers()));
        statusBox.setValue(draft.getStatus());
        backgroundBox.setValue(Backgrounds.find(draft.getBackground()));
        hotelField.setText(draft.getHotelName());
        starsBox.setValue(draft.getHotelStars());
        priceField.setText(draft.getHotelPricePerNight() == 0 ? "" : String.valueOf((long) draft.getHotelPricePerNight()));
    }

    @FXML
    private void onSave() {
        List<String> errors = new ArrayList<>();

        draft.setTitle(titleField.getText().trim());
        draft.setDestination(destinationField.getText().trim());
        draft.setCountry(countryField.getText().trim());
        draft.setStartDate(startPicker.getValue());
        draft.setEndDate(endPicker.getValue());
        draft.setStatus(statusBox.getValue());
        draft.setBackground(backgroundBox.getValue() == null ? "scotland" : backgroundBox.getValue().key());
        draft.setHotelName(hotelField.getText().trim());
        draft.setHotelStars(starsBox.getValue() == null ? 3 : starsBox.getValue());

        Double travelers = Format.parseNumber(travelersField.getText());
        if (travelers == null || travelers != Math.rint(travelers)) {
            errors.add("Количество путешественников — целое число.");
            draft.setTravelers(1);
        } else {
            draft.setTravelers(travelers.intValue());
        }

        if (priceField.getText().isBlank()) {
            draft.setHotelPricePerNight(0);
        } else {
            Double price = Format.parseNumber(priceField.getText());
            if (price == null) {
                errors.add("Цена за ночь должна быть числом.");
                draft.setHotelPricePerNight(0);
            } else {
                draft.setHotelPricePerNight(price);
            }
        }

        errors.addAll(service.validate(draft));
        if (!errors.isEmpty()) {
            Alerts.validation(window(), errors);
            return;
        }

        try {
            if (original == null) {
                service.add(draft);
                result = draft;
            } else {
                service.update(original, draft);
                result = original;
            }
        } catch (RepositoryException e) {
            Alerts.error(window(), "Не удалось сохранить данные", e.getMessage());
            return;
        }
        saved = true;
        close();
    }

    @FXML
    private void onCancel() {
        close();
    }

    public boolean isSaved() {
        return saved;
    }

    public Trip getResult() {
        return result;
    }

    private Stage window() {
        return (Stage) titleField.getScene().getWindow();
    }

    private void close() {
        window().close();
    }
}
