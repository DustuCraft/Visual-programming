package kz.atu.lab12.controller;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Callback;
import kz.atu.lab12.RestaurantApplication;
import kz.atu.lab12.model.*;
import kz.atu.lab12.repository.RestaurantRepository;
import kz.atu.lab12.repository.ReviewRepository;
import kz.atu.lab12.util.MapPane;
import kz.atu.lab12.util.StarsView;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {
    private static final Logger LOG = Logger.getLogger(MainController.class.getName());

    // ----- общее -----
    @FXML private TabPane tabs;
    @FXML private Tab tabModeration;
    @FXML private Label lblUser, lblStatus, lblReviewsTitle;
    @FXML private TextField txtSearch;

    // ----- каталог (CRUD заведений — администратор) -----
    @FXML private TableView<Restaurant> tableRestaurants;
    @FXML private TableColumn<Restaurant, Number> colId;
    @FXML private TableColumn<Restaurant, String> colName, colCuisine, colType;
    @FXML private TableColumn<Restaurant, Double> colRating;
    @FXML private VBox adminBox;
    @FXML private TextField txtName, txtCuisine, txtAddress, txtLat, txtLon;
    @FXML private ComboBox<Category> cmbCategory;

    // ----- отзывы (пользователь) -----
    @FXML private TableView<Review> tableReviews;
    @FXML private TableColumn<Review, String> colRevAuthor, colRevText, colRevStatus;
    @FXML private TableColumn<Review, Integer> colRevRating;
    @FXML private VBox reviewBox;
    @FXML private Spinner<Integer> spnRating;
    @FXML private HBox starsHolder;
    @FXML private TextArea txtComment;
    @FXML private Button btnAddReview, btnUpdateReview;

    // ----- модерация (администратор) -----
    @FXML private TableView<Review> tableModeration;
    @FXML private TableColumn<Review, String> colModRestaurant, colModAuthor, colModText, colModStatus, colModDate;
    @FXML private TableColumn<Review, Integer> colModRating;

    // ----- карта -----
    @FXML private StackPane mapHolder;
    @FXML private FlowPane legendPane;

    private final RestaurantRepository restaurantRepo = new RestaurantRepository();
    private final ReviewRepository reviewRepo = new ReviewRepository();

    private final ObservableList<Restaurant> items = FXCollections.observableArrayList();
    private final ObservableList<Review> reviewItems = FXCollections.observableArrayList();
    private final ObservableList<Review> moderationItems = FXCollections.observableArrayList();
    private FilteredList<Restaurant> filtered;

    private final StarsView starsPreview = new StarsView(5, 20);
    private MapPane map;
    private User user;
    private Review ownReview;

    private record RestaurantForm(String name, String cuisine, Category category,
                                  String address, double lat, double lon) {}

    // =====================================================================
    //  Инициализация
    // =====================================================================
    @FXML
    private void initialize() {
        // --- заведения ---
        colId.setCellValueFactory(d -> new ReadOnlyIntegerWrapper(d.getValue().id()));
        colName.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().name()));
        colCuisine.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().cuisine()));
        colType.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().category().toString()));
        colRating.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().avgRating()));
        colRating.setCellFactory(c -> new TableCell<Restaurant, Double>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                Restaurant r = getTableRow() == null ? null : getTableRow().getItem();
                if (empty || v == null || r == null) {
                    setText(null);
                } else {
                    setText(r.reviewCount() == 0 ? "—" : String.format(Locale.US, "%.1f / 10", v));
                }
            }
        });

        filtered = new FilteredList<>(items, r -> true);
        SortedList<Restaurant> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(tableRestaurants.comparatorProperty()); // сортировка по клику на заголовок
        tableRestaurants.setItems(sorted);

        txtSearch.textProperty().addListener((obs, oldV, newV) -> {
            String q = newV.trim().toLowerCase();
            filtered.setPredicate(r -> q.isEmpty()
                    || r.name().toLowerCase().contains(q)
                    || r.cuisine().toLowerCase().contains(q));
            updateStatus();
        });

        cmbCategory.setItems(FXCollections.observableArrayList(Category.values()));
        tableRestaurants.getSelectionModel().selectedItemProperty().addListener((obs, o, r) -> {
            fillAdminForm(r);
            loadReviews();
        });

        // --- отзывы ---
        colRevAuthor.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().authorName()));
        colRevRating.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().rating()));
        colRevRating.setCellFactory(c -> ratingCell());
        colRevText.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().comment()));
        colRevText.setCellFactory(wrappedCell());
        colRevStatus.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().status().title()));
        tableReviews.setItems(reviewItems);

        spnRating.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 5));
        spnRating.valueProperty().addListener((o, a, b) -> starsPreview.setRating(b));
        starsHolder.getChildren().add(starsPreview);

        // --- модерация ---
        colModRestaurant.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().restaurantName()));
        colModAuthor.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().authorName()));
        colModRating.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().rating()));
        colModRating.setCellFactory(c -> ratingCell());
        colModText.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().comment()));
        colModText.setCellFactory(wrappedCell());
        colModStatus.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().status().title()));
        colModDate.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().createdAt()));
        tableModeration.setItems(moderationItems);

        // --- карта и легенда ---
        map = new MapPane(this::showRestaurantDialog);
        mapHolder.getChildren().add(map);
        for (Category c : Category.values()) legendPane.getChildren().add(new Label(c.toString()));
    }

    /** Вызывается после успешного входа (см. RestaurantApplication.showMain). */
    public void setUser(User u) {
        this.user = u;
        boolean admin = u.isAdmin();
        lblUser.setText((admin ? "🛡 " : "👤 ") + u.displayName() + (admin ? " (администратор)" : " (пользователь)"));
        adminBox.setVisible(admin);
        adminBox.setManaged(admin);
        reviewBox.setVisible(!admin);
        reviewBox.setManaged(!admin);
        if (!admin) tabs.getTabs().remove(tabModeration);
        reloadAll();
    }

    // =====================================================================
    //  Загрузка данных
    // =====================================================================
    private void reloadAll() {
        try {
            Restaurant prev = tableRestaurants.getSelectionModel().getSelectedItem();
            int prevId = prev == null ? -1 : prev.id();

            items.setAll(restaurantRepo.findAll());
            map.setRestaurants(items);
            if (user.isAdmin()) moderationItems.setAll(reviewRepo.findForModeration());

            if (prevId != -1) {
                tableRestaurants.getItems().stream().filter(r -> r.id() == prevId).findFirst()
                        .ifPresent(r -> tableRestaurants.getSelectionModel().select(r));
            }
            loadReviews();
            updateStatus();
        } catch (SQLException e) {
            fail("Не удалось загрузить данные", e);
        }
    }

    private void loadReviews() {
        if (user == null) return;
        Restaurant r = tableRestaurants.getSelectionModel().getSelectedItem();
        reviewItems.clear();
        ownReview = null;
        if (r == null) {
            lblReviewsTitle.setText("Отзывы: выберите заведение в таблице");
            txtComment.clear();
            updateReviewButtons(null);
            return;
        }
        try {
            reviewItems.setAll(reviewRepo.findVisible(r.id(), user));
            if (!user.isAdmin()) {
                ownReview = reviewRepo.findOwn(r.id(), user.id()).orElse(null);
            }
        } catch (SQLException e) {
            fail("Не удалось загрузить отзывы", e);
            return;
        }
        lblReviewsTitle.setText("Отзывы: " + r.name());
        if (ownReview != null) {
            spnRating.getValueFactory().setValue(ownReview.rating());
            txtComment.setText(ownReview.comment());
        } else {
            spnRating.getValueFactory().setValue(5);
            txtComment.clear();
        }
        starsPreview.setRating(spnRating.getValue());
        updateReviewButtons(r);
    }

    private void updateReviewButtons(Restaurant r) {
        btnAddReview.setDisable(r == null || ownReview != null);
        btnUpdateReview.setDisable(r == null || ownReview == null);
    }

    private void updateStatus() {
        lblStatus.setText("Заведений: " + items.size() + " (показано: " + filtered.size() + ")");
    }

    // =====================================================================
    //  Заведения: CRUD (администратор)
    // =====================================================================
    @FXML
    private void onAdd() {
        if (!isAdmin()) return;
        try {
            RestaurantForm f = readRestaurantForm();
            restaurantRepo.insert(f.name(), f.cuisine(), f.category(), f.address(), f.lat(), f.lon());
            reloadAll();
            setStatus("Заведение «" + f.name() + "» добавлено");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            fail("Ошибка сохранения в БД", e);
        }
    }

    @FXML
    private void onUpdate() {
        if (!isAdmin()) return;
        Restaurant sel = tableRestaurants.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Выберите заведение в таблице"); return; }
        try {
            RestaurantForm f = readRestaurantForm();
            int n = restaurantRepo.update(sel.id(), f.name(), f.cuisine(), f.category(), f.address(), f.lat(), f.lon());
            if (n == 0) { showError("Запись не найдена (возможно, удалена)"); }
            else { setStatus("Изменения сохранены"); }
            reloadAll();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            fail("Ошибка сохранения в БД", e);
        }
    }

    @FXML
    private void onDelete() {
        if (!isAdmin()) return;
        Restaurant sel = tableRestaurants.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Выберите заведение в таблице"); return; }
        if (!confirm("Удалить «" + sel.name() + "» вместе со всеми отзывами?")) return;
        try {
            int n = restaurantRepo.delete(sel.id());
            setStatus(n == 0 ? "Запись уже была удалена" : "Заведение удалено");
            reloadAll();
        } catch (SQLException e) {
            fail("Ошибка удаления из БД", e);
        }
    }

    @FXML
    private void onClear() {
        tableRestaurants.getSelectionModel().clearSelection();
        fillAdminForm(null);
    }

    @FXML
    private void onRefresh() { reloadAll(); }

    @FXML
    private void onLogout() { RestaurantApplication.showLogin(); }

    private void fillAdminForm(Restaurant r) {
        if (r == null) {
            txtName.clear(); txtCuisine.clear(); txtAddress.clear(); txtLat.clear(); txtLon.clear();
            cmbCategory.setValue(null);
            return;
        }
        txtName.setText(r.name());
        txtCuisine.setText(r.cuisine());
        txtAddress.setText(r.address());
        txtLat.setText(String.valueOf(r.lat()));
        txtLon.setText(String.valueOf(r.lon()));
        cmbCategory.setValue(r.category());
    }

    private RestaurantForm readRestaurantForm() {
        String name = txtName.getText().trim();
        String cuisine = txtCuisine.getText().trim();
        String address = txtAddress.getText().trim();
        if (name.isBlank() || cuisine.isBlank())
            throw new IllegalArgumentException("Заполните название и кухню");
        if (name.length() > 100 || cuisine.length() > 100 || address.length() > 200)
            throw new IllegalArgumentException("Слишком длинное значение в одном из полей");
        Category category = cmbCategory.getValue();
        if (category == null) throw new IllegalArgumentException("Выберите тип заведения");

        double lat = parseCoord(txtLat.getText(), "Широта");
        double lon = parseCoord(txtLon.getText(), "Долгота");
        if (lat < MapPane.LAT_MIN || lat > MapPane.LAT_MAX)
            throw new IllegalArgumentException(String.format(Locale.US,
                    "Широта должна быть от %.3f до %.3f (область карты)", MapPane.LAT_MIN, MapPane.LAT_MAX));
        if (lon < MapPane.LON_MIN || lon > MapPane.LON_MAX)
            throw new IllegalArgumentException(String.format(Locale.US,
                    "Долгота должна быть от %.3f до %.3f (область карты)", MapPane.LON_MIN, MapPane.LON_MAX));
        return new RestaurantForm(name, cuisine, category, address, lat, lon);
    }

    private static double parseCoord(String text, String label) {
        try {
            double v = Double.parseDouble(text.trim().replace(',', '.'));
            if (!Double.isFinite(v)) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " должна быть числом");
        }
    }

    // =====================================================================
    //  Отзывы (пользователь: написать и изменить свой)
    // =====================================================================
    @FXML
    private void onAddReview() {
        if (user == null || user.isAdmin()) return;
        Restaurant r = tableRestaurants.getSelectionModel().getSelectedItem();
        if (r == null) { showError("Выберите заведение в таблице"); return; }
        try {
            String text = readComment();
            reviewRepo.insert(r.id(), user.id(), spnRating.getValue(), text);
            reloadAll();
            setStatus("Отзыв отправлен на проверку администратору");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            fail("Ошибка сохранения отзыва (возможно, вы уже оставили отзыв)", e);
        }
    }

    @FXML
    private void onUpdateReview() {
        if (user == null || user.isAdmin()) return;
        if (ownReview == null) { showError("У вас нет отзыва для этого заведения"); return; }
        try {
            String text = readComment();
            int n = reviewRepo.update(ownReview.id(), user.id(), spnRating.getValue(), text);
            if (n == 0) showError("Отзыв не найден");
            else setStatus("Отзыв изменён и отправлен на повторную проверку");
            reloadAll();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            fail("Ошибка сохранения отзыва", e);
        }
    }

    private String readComment() {
        String text = txtComment.getText() == null ? "" : txtComment.getText().trim();
        if (text.length() < 5 || text.length() > 500)
            throw new IllegalArgumentException("Отзыв должен содержать от 5 до 500 символов");
        return text;
    }

    // =====================================================================
    //  Модерация (администратор)
    // =====================================================================
    @FXML private void onApprove() { moderate(ReviewStatus.APPROVED); }
    @FXML private void onReject() { moderate(ReviewStatus.REJECTED); }

    private void moderate(ReviewStatus status) {
        if (!isAdmin()) return;
        Review sel = tableModeration.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Выберите отзыв в таблице"); return; }
        try {
            int n = reviewRepo.setStatus(sel.id(), status);
            if (n == 0) showError("Отзыв не найден (возможно, удалён)");
            else setStatus(status == ReviewStatus.APPROVED ? "Отзыв подтверждён" : "Отзыв отклонён");
            reloadAll();
        } catch (SQLException e) {
            fail("Ошибка обновления статуса отзыва", e);
        }
    }

    @FXML
    private void onDeleteReview() {
        if (!isAdmin()) return;
        Review sel = tableModeration.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Выберите отзыв в таблице"); return; }
        if (!confirm("Удалить отзыв пользователя «" + sel.authorName() + "» о «" + sel.restaurantName() + "»?")) return;
        try {
            reviewRepo.delete(sel.id());
            reloadAll();
            setStatus("Отзыв удалён");
        } catch (SQLException e) {
            fail("Ошибка удаления отзыва", e);
        }
    }

    // =====================================================================
    //  Окно заведения (по клику на маркер карты)
    // =====================================================================
    private void showRestaurantDialog(Restaurant r) {
        List<Review> approved;
        try {
            approved = reviewRepo.findApproved(r.id());
        } catch (SQLException e) {
            fail("Не удалось загрузить отзывы", e);
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Заведение");
        dialog.setHeaderText(r.category().emoji() + "  " + r.name());

        Label info = new Label(r.category().title() + " • " + r.cuisine() + "\n📍 " + r.address());
        info.setWrapText(true);

        Label score = new Label(r.reviewCount() == 0
                ? "Пока нет подтверждённых оценок"
                : String.format(Locale.US, "%.1f / 10  •  отзывов: %d", r.avgRating(), r.reviewCount()));
        score.setStyle("-fx-font-weight: bold;");
        HBox rating = new HBox(10, new StarsView(r.avgRating(), 22), score);
        rating.setAlignment(Pos.CENTER_LEFT);

        VBox list = new VBox(8);
        if (approved.isEmpty()) list.getChildren().add(new Label("Отзывов пока нет."));
        for (Review v : approved) list.getChildren().add(reviewCard(v));
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(260);

        Label reviewsTitle = new Label("Отзывы");
        reviewsTitle.setStyle("-fx-font-weight: bold;");
        VBox content = new VBox(10, info, rating, new Separator(), reviewsTitle, scroll);
        content.setPrefWidth(470);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private Node reviewCard(Review v) {
        Label author = new Label(v.authorName());
        author.setStyle("-fx-font-weight: bold;");
        Label points = new Label(v.rating() + "/10");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label date = new Label(v.createdAt());
        date.setStyle("-fx-text-fill: #999; -fx-font-size: 11px;");
        HBox head = new HBox(8, author, new StarsView(v.rating(), 14), points, spacer, date);
        head.setAlignment(Pos.CENTER_LEFT);

        Label text = new Label(v.comment());
        text.setWrapText(true);
        VBox card = new VBox(4, head, text);
        card.setPadding(new Insets(8));
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-background-radius: 6;"
                + "-fx-background-color: #fafafa;");
        return card;
    }

    // =====================================================================
    //  Вспомогательные методы
    // =====================================================================
    private boolean isAdmin() { return user != null && user.isAdmin(); }

    private void setStatus(String message) { lblStatus.setText(message); }

    private void showError(String message) {
        lblStatus.setText("⚠ " + message);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** Подробности пишем в лог, пользователю — короткое сообщение без технических деталей. */
    private void fail(String message, Exception e) {
        LOG.log(Level.SEVERE, message, e);
        showError(message);
    }

    private boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Подтверждение");
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /** Ячейка «звёзды + n/10». */
    private static <S> TableCell<S, Integer> ratingCell() {
        return new TableCell<S, Integer>() {
            @Override
            protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(v + "/10");
                    setGraphic(new StarsView(v, 14));
                    setContentDisplay(ContentDisplay.LEFT);
                }
            }
        };
    }

    /** Ячейка с переносом длинного текста. */
    private static <S> Callback<TableColumn<S, String>, TableCell<S, String>> wrappedCell() {
        return col -> new TableCell<S, String>() {
            private final Text text = new Text();
            {
                text.wrappingWidthProperty().bind(col.widthProperty().subtract(12));
                setGraphic(text);
            }
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                text.setText(empty || s == null ? "" : s);
            }
        };
    }
}
