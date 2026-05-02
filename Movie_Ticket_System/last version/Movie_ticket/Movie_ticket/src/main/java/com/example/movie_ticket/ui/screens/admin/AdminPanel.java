package com.example.movie_ticket.ui.screens.admin;

import com.example.movie_ticket.database.*;
import com.example.movie_ticket.model.*;
import com.example.movie_ticket.ui.screens.FrontDeskOfficerScreen;
import com.example.movie_ticket.ui.screens.Table;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.example.movie_ticket.ui.screens.UI;

import java.util.ArrayList;
import java.util.List;

public class AdminPanel {
    private Stage stage;
    AdminScreen adminScreenTest;
    FrontDeskOfficerScreen frontDeskOfficerScreen;

    // Добавь эти строки в начало класса AdminPanel
    private final MovieDAO movieDAO = new MovieDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final CinemaDAO cinemaDAO = new CinemaDAO();
    private final CityDAO cityDAO = new CityDAO();

    public void show(Stage stage) {
        this.stage = stage;

        VBox menu = new VBox(24);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(48));
        menu.setStyle(UI.getPageStyle());

        Label eyebrow = new Label("Admin Panel");
        eyebrow.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 18px; -fx-font-weight: 600;");

        Label title = new Label("Cinema Management");
        title.setStyle("-fx-text-fill: " + UI.getPrimary() + "; -fx-font-size: 40px; -fx-font-weight: 800;");

        Label subtitle = new Label("Use the same structured editor style across every admin screen.");
        subtitle.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 16px;");

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36));
        card.setMaxWidth(560);
        card.setStyle(UI.getSurfaceStyle());

        Button b1 = createPrimaryButton("Manage Cities");
        Button b2 = createPrimaryButton("Manage Cinemas");
        Button b3 = createPrimaryButton("Manage Movies & Shows");
        Button bBack = createSecondaryButton("Exit To Launcher");

        b1.setOnAction(e -> showCityManager(stage));
        b2.setOnAction(e -> showCinemaManager(stage));
        b3.setOnAction(e -> showMovieManager(stage, Role.ADMIN));
        bBack.setOnAction(e -> {
            try {
                // Создаем и запускаем основной экран админки
                AdminScreen adminScreen = new AdminScreen();
                adminScreen.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        card.getChildren().addAll(eyebrow, title, subtitle, b1, b2, b3, bBack);
        menu.getChildren().add(card);

        stage.setScene(new Scene(menu, UI.sceneWidth(), UI.sceneHeight()));
        stage.setTitle("Admin Panel");
        stage.show();
    }

    void showCityManager(Stage stage1) {
        ObservableList<City> cityItems = FXCollections.observableArrayList(cityDAO.getAllCities());
        TableView<City> table = new TableView<>(cityItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No cities available"));
        table.setStyle(UI.getTableStyle());
        Table.styleTableHeaders(table);

        TableColumn<City, String> numberCol = new TableColumn<>("No.");
        numberCol.setMaxWidth(80);
        numberCol.setReorderable(false);
        numberCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(String.valueOf(table.getItems().indexOf(data.getValue()) + 1)));

        TableColumn<City, String> nameCol = new TableColumn<>("City Name");
        nameCol.setReorderable(false);
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        table.getColumns().addAll(numberCol, nameCol);

        TextField input = createInput("Enter city name");
        Label status = createStatusLabel();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) ->
                input.setText(newValue == null ? "" : newValue.getName()));

        Button add = createPrimaryButton("Add");
        Button update = createSecondaryButton("Update");
        Button delete = UI.createDangerButton("Delete");
        Button backButton = createSecondaryButton("Back");

        add.setOnAction(e -> {
            String value = input.getText().trim();
            if (value.isEmpty()) {
                setStatus(status, "Please enter a city name before adding.", true);
                return;
            }

            // 1. Сохраняем в реальную базу данных
            cityDAO.addCity(value);

            // 2. Обновляем список в таблице, подгружая актуальные данные из БД
            cityItems.setAll(cityDAO.getAllCities());

            input.clear();
            setStatus(status, "City added to Database.", false);


        });


        update.setOnAction(e -> {
            City selectedCity = table.getSelectionModel().getSelectedItem();
            String value = input.getText().trim();

            if (selectedCity == null) {
                setStatus(status, "Select a city first to update it.", true);
                return;
            }
            if (value.isEmpty()) {
                setStatus(status, "City name cannot be empty.", true);
                return;
            }

            // 1. Обновляем в реальной базе данных по ID
            cityDAO.updateCity(selectedCity.getId(), value);

            // 2. Обновляем локальный объект, чтобы таблица сразу показала изменения
            selectedCity.setName(value);

            // 3. Синхронизируем список (на всякий случай) и обновляем визуально
            cityItems.setAll(cityDAO.getAllCities());
            table.refresh();

            input.clear();
            setStatus(status, "City updated in Database.", false);
        });
        delete.setOnAction(e -> {
            City selectedCity = table.getSelectionModel().getSelectedItem();
            if (selectedCity == null) {
                setStatus(status, "Select a city first to delete it.", true);
                return;
            }

            // 1. Удаляем из реальной базы данных (используем имя, как в твоем DAO)
            cityDAO.deleteCity(selectedCity.getName());

            // 2. Синхронизируем таблицу: заново загружаем список всех городов из БД
            cityItems.setAll(cityDAO.getAllCities());

            input.clear();
            setStatus(status, "City deleted from Database.", false);
        });

        backButton.setOnAction(e -> {
            try {
                // Всегда создаем НОВЫЙ объект экрана для "чистого" перезапуска
                AdminScreen newAdminScreen = new AdminScreen();

                // stage — это твое текущее окно (убедись, что переменная stage доступна в методе)
                newAdminScreen.start(stage1);

            } catch (Exception ex) {
                System.err.println("Ошибка при возврате в AdminScreen: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        VBox form = createFormPane(
                "City",
                "Manage the available cities in a table-first editor layout.",
                input,
                status,
                createButtonRow(add, update),
                delete,
                backButton
        );

        stage1.setScene(new Scene(createManagerPage("Cities", "Clean editor layout applied to the city screen.", table, form), UI.sceneWidth(), UI.sceneHeight()));
    }


    void showCinemaManager(Stage stage1) {
        ObservableList<CinemaRow> cinemaItems = FXCollections.observableArrayList();

        TableView<CinemaRow> table = new TableView<>(cinemaItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No available data"));
        table.setStyle(UI.getTableStyle());
        Table.styleTableHeaders(table);

        TableColumn<CinemaRow, String> numberCol = new TableColumn<>("No.");
        numberCol.setMaxWidth(80);
        numberCol.setReorderable(false);
        numberCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(String.valueOf(table.getItems().indexOf(data.getValue()) + 1)));

        TableColumn<CinemaRow, String> cityCol = new TableColumn<>("City");
        cityCol.setReorderable(false);
        cityCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().cityName()));

        TableColumn<CinemaRow, String> cinemaCol = new TableColumn<>("Cinema Name");
        cinemaCol.setReorderable(false);
        cinemaCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().cinema().getName()));
        table.getColumns().addAll(numberCol, cityCol, cinemaCol);

        ComboBox<City> cityDrop = new ComboBox<>(FXCollections.observableArrayList(cityDAO.getAllCities()));        cityDrop.setPromptText("Select city");
        cityDrop.setMaxWidth(Double.MAX_VALUE);
        cityDrop.setStyle(UI.getComboStyle());
        Table.applyComboTextFix(cityDrop);

        TextField name = createInput("Enter cinema name");
        Label status = createStatusLabel();

        cityDrop.setOnAction(e -> refreshCinemaRows(cinemaItems, cityDrop.getValue()));
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                name.setText(newValue.cinema().getName());
                cityDrop.setValue(findCityByName(newValue.cityName()));
            }
        });

        Button add = createPrimaryButton("Add");
        Button update = createSecondaryButton("Update");
        Button delete = UI.createDangerButton("Delete");
        Button backButton = createSecondaryButton("Back");

        add.setOnAction(e -> {
            City selectedCity = cityDrop.getValue();
            String cinemaName = name.getText().trim();
            if (selectedCity == null || cinemaName.isEmpty()) {
                setStatus(status, "Please choose a city and enter a cinema name.", true);
                return;
            }
            cinemaDAO.addCinema(cinemaName, selectedCity.getName());            refreshCinemaRows(cinemaItems, selectedCity);
            name.clear();
            setStatus(status, "Cinema added.", false);
        });

        update.setOnAction(e -> {
            CinemaRow selectedRow = table.getSelectionModel().getSelectedItem();
            String cinemaName = name.getText().trim();
            if (selectedRow == null) {
                setStatus(status, "Select a cinema first to update it.", true);
                return;
            }
            if (cinemaName.isEmpty()) {
                setStatus(status, "Cinema name cannot be empty.", true);
                return;
            }
            selectedRow.cinema().setName(cinemaName);
            refreshCinemaRows(cinemaItems, findCityByName(selectedRow.cityName()));
            table.refresh();
            setStatus(status, "Cinema updated.", false);
        });

        delete.setOnAction(e -> {
            CinemaRow selectedRow = table.getSelectionModel().getSelectedItem();
            City selectedCity = cityDrop.getValue();
            if (selectedRow == null || selectedCity == null) {
                setStatus(status, "Select a cinema from a city before deleting.", true);
                return;
            }
            selectedCity.getCinemas().remove(selectedRow.cinema());
            sessionDAO.deleteSession(selectedRow.cinema().getId());            refreshCinemaRows(cinemaItems, selectedCity);
            name.clear();
            setStatus(status, "Cinema deleted.", false);
        });

        backButton.setOnAction(e -> {
            adminScreenTest = new AdminScreen();
            adminScreenTest.start(stage1);
        });

        VBox form = createFormPane(
                "Cinema",
                "Pick a city, then add cinemas while keeping the same editor structure.",
                cityDrop,
                name,
                status,
                createButtonRow(add, update),
                delete,
                backButton
        );

        stage1.setScene(new Scene(createManagerPage("Cinemas", "Same admin style, adapted for city-linked cinema data.", table, form), UI.sceneWidth(), UI.sceneHeight()));
    }

    public void showMovieManager(Stage stage1, Role role) {
// Заменяем <Movie> на <AdminMovieRow> и вызываем правильный метод
        ObservableList<AdminMovieRow> movieItems = FXCollections.observableArrayList(movieDAO.getAllAdminMovies());
        ObservableList<Cinema> allCinemas = FXCollections.observableArrayList(cinemaDAO.getAllCinemas());
        TableView<AdminMovieRow> table = new TableView<>(movieItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No movies available"));
        table.setStyle(UI.getTableStyle());
        Table.styleTableHeaders(table);

        // 1. Создаем поля ввода напрямую
        TextField titleInput = new TextField();
        titleInput.setPromptText("Movie id");

        TextField languageInput = new TextField();
        languageInput.setPromptText("Language");


        TextField ratingInput = new TextField();
        ratingInput.setPromptText("Rating");

        TextArea descriptionInput = new TextArea();
        descriptionInput.setPromptText("Description");
        descriptionInput.setPrefRowCount(3);

        TextField timeInput = this.createInput("Show time (e.g. 18:30)");


        TextField imageURLInput = new TextField();
        imageURLInput.setPromptText("Image URL");

        Label status = createStatusLabel();

        TableColumn<AdminMovieRow, String> numberCol = new TableColumn<>("No.");
        numberCol.setMaxWidth(80);
        numberCol.setReorderable(false);

        numberCol.setCellValueFactory(data -> {
            int index = table.getItems().indexOf(data.getValue()) + 1;
            return new ReadOnlyStringWrapper(String.valueOf(index));
        });

        // 1. Меняем Movie на AdminMovieRow в объявлении колонок
        TableColumn<AdminMovieRow, String> titleCol = new TableColumn<>("Movie Title");
        titleCol.setReorderable(false);
        titleCol.setCellValueFactory(data -> data.getValue().nameProperty());

        TableColumn<AdminMovieRow, String> genreCol = new TableColumn<>("Release Year"); // Переименовал в год
        genreCol.setReorderable(false);
        genreCol.setCellValueFactory(data -> data.getValue().registeredDateProperty());



        table.getColumns().addAll(numberCol, titleCol, genreCol);



        ComboBox<Cinema> cinemaDrop = new ComboBox<>(allCinemas);
        cinemaDrop.setPromptText("Select cinema");
        cinemaDrop.setMaxWidth(Double.MAX_VALUE);
        cinemaDrop.setStyle(UI.getComboStyle());
        Table.applyComboTextFix(cinemaDrop);

        ComboBox<String> hallDrop = new ComboBox<>(FXCollections.observableArrayList("Hall 1", "Hall 2", "Hall 3"));
        hallDrop.setPromptText("Select hall");
        hallDrop.setMaxWidth(Double.MAX_VALUE);
        hallDrop.setStyle(UI.getComboStyle());
        Table.applyComboTextFix(hallDrop);

        Label hallHint = new Label("Hall 1 and Hall 2 are Regular. Hall 3 is VIP.");
        hallHint.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 12px;");

        Label selectedMovieLabel = new Label("Selected movie: none");
        selectedMovieLabel.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 14px; -fx-font-weight: 600;");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            selectedMovieLabel.setText(newValue == null
                    ? "Selected movie: none"
                    : "Selected movie: " + newValue.getTitle());
            if (newValue != null) {
                titleInput.setText(newValue.getId());
            } else {
                titleInput.clear();
            }
        });


        Button addShow = createPrimaryButton("Add Show");
        Button backButton = createSecondaryButton("Back");

        addShow.setOnAction(e -> {
            Cinema cinema = cinemaDrop.getValue();
            String id = titleInput.getText().trim();
            String cinemaS;
            if (cinema != null) cinemaS = cinema.getName();
            else  return;
            String hall = hallDrop.getValue();
            String showtime = timeInput.getText();
            System.out.println(id + " " + cinemaS + " " + hall + " " + showtime);

            if (cinemaS == null) {
                setStatus(status, "Please select cinema! ", true);
            } else if (hall == null) {
                setStatus(status, "Please select hall! ", true);
            } else if (id == null || !checkID(id)) {
                setStatus(status, "Please write proper id! ", true);
            } else if (showtime == null) {
                setStatus(status, "Please write showtime! ", true);
            } else {
                sessionDAO.addSession(Integer.parseInt(id), showtime, hall, cinemaS);
                timeInput.clear();
                titleInput.clear();
                cinemaDrop.getSelectionModel().clearSelection();
                hallDrop.getSelectionModel().clearSelection();
                cinemaDrop.setPromptText("Select cinema");
                hallDrop.setPromptText("Select hall");
            }
        });


        if (role == Role.ADMIN) {
            backButton.setOnAction(e -> {
                adminScreenTest = new AdminScreen();
                adminScreenTest.start(stage1);
            });
        }
        else {
            backButton.setOnAction(e -> {
                frontDeskOfficerScreen = new FrontDeskOfficerScreen();
                frontDeskOfficerScreen.start(stage1);
            });
        }

        VBox form = createFormPane(
                "Movies & Shows",
                "Edit movie names/genres and add shows with fixed halls.",
                titleInput,
                selectedMovieLabel,
                cinemaDrop,
                hallDrop,
                hallHint,
                timeInput,
                status,
                addShow,
                backButton
        );

        stage1.setScene(new Scene(createManagerPage("Movies & Shows", "Structured editor screen for both movie and show management.", table, form), UI.sceneWidth(), UI.sceneHeight()));
    }

    private BorderPane createManagerPage(String titleText, String subtitleText, TableView<?> table, VBox formPane) {
        BorderPane page = new BorderPane();
        page.setPadding(new Insets(28));
        page.setStyle(UI.getPageStyle());

        Label title = new Label(titleText);
        title.setStyle("-fx-text-fill: " + UI.getPrimary() + "; -fx-font-size: 28px; -fx-font-weight: 800;");

        Label subtitle = new Label(subtitleText);
        subtitle.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 14px;");

        VBox header = new VBox(6, title, subtitle);
        header.setPadding(new Insets(0, 0, 18, 0));

        VBox leftCard = new VBox(16);
        leftCard.setPadding(new Insets(18));
        leftCard.setStyle(UI.getSurfaceStyle());
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPrefHeight(540);
        leftCard.getChildren().addAll(header, table);

        ScrollPane formScroll = new ScrollPane(formPane);
        formScroll.setFitToWidth(true);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setPrefWidth(400);
        formScroll.setPannable(true);
        formScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        HBox content = new HBox(24, leftCard, formScroll);
        content.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        page.setCenter(content);
        return page;
    }

    private VBox createFormPane(String sectionTitle, String helperText, Object... nodes) {
        VBox card = new VBox(12);
        card.setPrefWidth(380);
        card.setMaxWidth(380);
        card.setPadding(new Insets(18));
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(UI.getSurfaceStyle());

        Label title = new Label(sectionTitle);
        title.setStyle("-fx-text-fill: " + UI.getLightText() + "; -fx-font-size: 18px; -fx-font-weight: 800;");

        Label helper = new Label(helperText);
        helper.setWrapText(true);
        helper.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 13px;");

        card.getChildren().addAll(title, helper, createDivider());

        for (Object node : nodes) {
            if (node instanceof Region) {
                Region region = (Region) node;
                region.setMaxWidth(Double.MAX_VALUE);
                card.getChildren().add(region);
            }
        }

        return card;
    }

    private HBox createButtonRow(Button left, Button right) {
        HBox row = new HBox(12, left, right);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setMaxWidth(Double.MAX_VALUE);
        right.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    private Region createDivider() {
        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setStyle("-fx-background-color: " + UI.getPanelDark() + ";");
        return divider;
    }

    private TextField createInput(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(UI.getInputStyle());
        return field;
    }

    private Label createStatusLabel() {
        Label label = new Label("Fill the fields and choose an item when you want to update or delete.");
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 12px;");
        return label;
    }

    private void setStatus(Label label, String message, boolean isError) {
        label.setText(message);
        label.setStyle("-fx-text-fill: " + (isError ? "#ff8a80" : UI.getPrimary()) + "; -fx-font-size: 12px; -fx-font-weight: 700;");
    }

    private Button createPrimaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        String baseStyle = "-fx-background-color: " + UI.getPrimary() + "; -fx-text-fill: black; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 12 20; -fx-background-radius: 18; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: " + UI.getPrimaryHover() + "; -fx-text-fill: black; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 12 20; -fx-background-radius: 18; -fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(255, 204, 0, 0.24), 12, 0.2, 0, 0);";
        String pressedStyle = "-fx-background-color: #c79f00; -fx-text-fill: black; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 13 20 11 20; -fx-background-radius: 18; -fx-cursor: hand;";
        Table.bindButtonStates(button, baseStyle, hoverStyle, pressedStyle);
        return button;
    }

    private Button createSecondaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        String baseStyle = "-fx-background-color: #222222; -fx-text-fill: " + UI.getLightText() + "; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 12 20; -fx-background-radius: 18; -fx-cursor: hand; " +
                "-fx-border-color: " + UI.getBlack() + "; -fx-border-radius: 18; -fx-border-width: 1;";
        String hoverStyle = "-fx-background-color: #2a2a2a; -fx-text-fill: " + UI.getLightText() + "; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 12 20; -fx-background-radius: 18; -fx-cursor: hand; " +
                "-fx-border-color: " + UI.getPrimary() + "; -fx-border-radius: 18; -fx-border-width: 1.5; " +
                "-fx-effect: dropshadow(gaussian, rgba(255, 204, 0, 0.12), 10, 0.15, 0, 0);";
        String pressedStyle = "-fx-background-color: #1a1a1a; -fx-text-fill: " + UI.getLightText() + "; -fx-font-size: 14px; " +
                "-fx-font-weight: 700; -fx-padding: 13 20 11 20; -fx-background-radius: 18; -fx-cursor: hand; " +
                "-fx-border-color: " + UI.getPrimary() + "; -fx-border-radius: 18; -fx-border-width: 1.5;";
        Table.bindButtonStates(button, baseStyle, hoverStyle, pressedStyle);
        return button;
    }

    private void refreshCinemaRows(ObservableList<CinemaRow> rows, City city) {
        rows.clear();
        if (city == null) {
            return;
        }

        for (Cinema cinema : city.getCinemas()) {
            rows.add(new CinemaRow(city.getName(), cinema));
        }
    }

    private List<Cinema> getCinemasByCity() {
        return cinemaDAO.getCinemasByCity(UI.getLightText() + ";");
    }

    private City findCityByName(String cityName) {
        return cityDAO.findCityByName(cityName);
    }

    private String getHallType(String hallName) {
        return "Hall 3".equals(hallName) ? "VIP" : "REGULAR";
    }
    //3 ta metoding Table classda


    public void AddMovieManager(Stage stage) {
        ObservableList<Movie> movieItems = FXCollections.observableArrayList(movieDAO.getAllMovies());
        TableView<Movie> table = new TableView<>(movieItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No movies available"));
        table.setStyle(UI.getTableStyle());
        Table.styleTableHeaders(table);

        TableColumn<Movie, String> numberCol = new TableColumn<>("No.");
        numberCol.setMaxWidth(50);
        numberCol.setReorderable(false);
        numberCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(String.valueOf(table.getItems().indexOf(data.getValue()) + 1)));

        TableColumn<Movie, String> titleCol = new TableColumn<>("Title");
        titleCol.setReorderable(false);
        titleCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getTitle()));

        TableColumn<Movie, String> genreCol = new TableColumn<>("Genre");
        genreCol.setReorderable(false);
        genreCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getGenre()));

        TableColumn<Movie, String> yearCol = new TableColumn<>("Year");
        yearCol.setMaxWidth(80);
        yearCol.setReorderable(false);
        yearCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(String.valueOf(data.getValue().getReleaseYear())));

        table.getColumns().addAll(numberCol, titleCol, genreCol, yearCol);

        TextField titleInput = createInput("Title");
        TextField genreInput = createInput("Genre");
        TextField languageInput = createInput("Language");
        TextField durationInput = createInput("Duration (min)");
        TextField yearInput = createInput("Release Year");
        TextField ratingInput = createInput("Rating (e.g., PG-13)");
        TextField priceInput = createInput("Price");
        TextField imageUrlInput = createInput("Image URL");
        TextField descInput = createInput("Description");

        Label status = createStatusLabel();

        // 4. Слушатель выбора в таблице (заполняет все поля при клике)
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                titleInput.setText(newValue.getTitle());
                genreInput.setText(newValue.getGenre());
                languageInput.setText(newValue.getLanguage());
                durationInput.setText(String.valueOf(newValue.getDuration()));
                yearInput.setText(String.valueOf(newValue.getReleaseYear()));
                ratingInput.setText(newValue.getRating());
                priceInput.setText(String.valueOf(newValue.getPrice()));
                imageUrlInput.setText(newValue.getImageUrl());
                descInput.setText(newValue.getDescription());
            } else {
                titleInput.clear(); genreInput.clear(); languageInput.clear();
                durationInput.clear(); yearInput.clear(); ratingInput.clear();
                priceInput.clear(); imageUrlInput.clear(); descInput.clear();
            }
        });

        Button add = createPrimaryButton("Add");
        Button update = createSecondaryButton("Update");
        Button backButton = createSecondaryButton("Back");

        add.setOnAction(e -> {
            String title = titleInput.getText().trim();
            String genre = genreInput.getText().trim();
            String language = languageInput.getText().trim();
            String durationStr = durationInput.getText().trim();
            String yearStr = yearInput.getText().trim();
            String rating = ratingInput.getText().trim();
            String priceStr = priceInput.getText().trim();
            String imageUrl = imageUrlInput.getText().trim();
            String description = descInput.getText().trim();

            if (title.isEmpty() || genre.isEmpty() || yearStr.isEmpty() || priceStr.isEmpty()) {
                setStatus(status, "Please fill in all required fields (Title, Genre, Year, Price).", true);
                return;
            }

            try {
                int duration = Integer.parseInt(durationStr);
                int releaseYear = Integer.parseInt(yearStr);
                double price = Double.parseDouble(priceStr.replace(",", "."));

                movieDAO.addMovie(title, genre, language, duration, releaseYear, rating, price, imageUrl, description);

                movieItems.setAll(movieDAO.getAllMovies());

                titleInput.clear(); genreInput.clear(); languageInput.clear();
                durationInput.clear(); yearInput.clear(); ratingInput.clear();
                priceInput.clear(); imageUrlInput.clear(); descInput.clear();

                setStatus(status, "Movie added to Database.", false);

            } catch (NumberFormatException ex) {
                setStatus(status, "Error: Duration, Year, and Price must be numbers.", true);
            }
        });

        backButton.setOnAction(e -> {
            try {
                AdminScreen adminScreen = new AdminScreen();
                adminScreen.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox formPane = new VBox(16);

        Label formTitle = new Label("Movie Details");
        formTitle.setStyle("-fx-text-fill: " + UI.getPrimary() + "; -fx-font-size: 20px; -fx-font-weight: 800;");

        VBox inputsBox = new VBox(12,
                titleInput, genreInput, languageInput,
                durationInput, yearInput, ratingInput,
                priceInput, imageUrlInput, descInput
        );

        HBox actionButtons = new HBox(10, add, update);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        formPane.getChildren().addAll(formTitle, inputsBox, actionButtons, status, backButton);

        BorderPane page = createMoviePage("Movies", "Manage cinema catalog", table, formPane);

        Scene scene = new Scene(page, 1200, 800);
        stage.setScene(scene);
        stage.setTitle("Movie Manager");
    }


    // метод для сборки карточки
    private BorderPane createMoviePage(String titleText, String subtitleText, TableView<?> table, VBox formPane) {
        BorderPane page = new BorderPane();
        page.setPadding(new Insets(28));
        page.setStyle(UI.getPageStyle());

        Label title = new Label(titleText);
        title.setStyle("-fx-text-fill: " + UI.getPrimary() + "; -fx-font-size: 28px; -fx-font-weight: 800;");

        Label subtitle = new Label(subtitleText);
        subtitle.setStyle("-fx-text-fill: " + UI.getMuted() + "; -fx-font-size: 14px;");

        VBox header = new VBox(6, title, subtitle);
        header.setPadding(new Insets(0, 0, 18, 0));

        VBox leftCard = new VBox(16);
        leftCard.setPadding(new Insets(18));
        leftCard.setStyle(UI.getSurfaceStyle());
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPrefHeight(540);
        leftCard.getChildren().addAll(header, table);

        ScrollPane formScroll = new ScrollPane(formPane);
        formScroll.setFitToWidth(true);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setPrefWidth(400);
        formScroll.setPannable(true);
        formScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        HBox content = new HBox(24, leftCard, formScroll);
        content.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        page.setCenter(content);
        return page;
    }
    public boolean checkID(String id) {
        try {
            Integer.parseInt(id);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
