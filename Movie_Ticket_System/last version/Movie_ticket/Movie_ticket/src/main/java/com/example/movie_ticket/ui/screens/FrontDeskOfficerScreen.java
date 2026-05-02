package com.example.movie_ticket.ui.screens;

import com.example.movie_ticket.database.MovieDAO;
import com.example.movie_ticket.model.*;
import com.example.movie_ticket.ui.ItemManagementWindow;
import com.example.movie_ticket.ui.screens.admin.AdminPanel;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.example.movie_ticket.model.AdminMovieRow;

import java.util.List;

public class FrontDeskOfficerScreen extends Application {


    FrontDeskOfficer frontDeskOfficer;
    AdminPanel adminPanel;
    BorderPane root = new BorderPane();
    Scene scene = new Scene(root, UI.sceneWidth(), UI.sceneHeight());
    Stage frontDeskOfficerStage;
    LoginScreen loginScreen;
    Stage shopStage;

    final ObservableList<AdminMovieRow> movieData = FXCollections.observableArrayList();

    final MovieDAO movieDAO = new MovieDAO();

    @Override
    public void start(Stage stage) {
        frontDeskOfficerStage = stage;
        createScene(stage);
        stage.setTitle("Front Desk Officer Panel");
        stage.setScene(scene);
        stage.show();

        List<AdminMovieRow> listFromDb = movieDAO.getAllAdminMovies();
        movieData.addAll(listFromDb);
    }

    public void sessionScene(BorderPane root) {
        Label moviesLabel = new Label("Sessions");
        moviesLabel.setFont(Font.font("Bahnschrift", FontWeight.BOLD, 35));
        moviesLabel.setTextFill(Color.web(UI.getLightText()));

        ObservableList<MovieTableRow> movies = FXCollections.observableArrayList(
                new MovieTableRow("1234", "Avoongers", "12.04.2024", "Big Cinema", "12:30", Movie.STATUS_EXISTS),
                new MovieTableRow("2456", "SpooderMan", "10.12.2025", "Cinema XD", "8:00", Movie.STATUS_CANCELED),
                new MovieTableRow("6789", "Gorzilla", "10.04.2025", "Caynema", "11:00", Movie.STATUS_CANCELED)
        );

        TableView<MovieTableRow> moviesTable = new TableView<>(movies);
        moviesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        moviesTable.setFixedCellSize(54);
        moviesTable.setPrefHeight(280);
        moviesTable.setMaxWidth(980);
        moviesTable.setStyle(
                "-fx-background-color: " + UI.getPanelGray() + ";" +
                        "-fx-control-inner-background: " + UI.getPanelGray() + ";" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: " + UI.getBorderColor() + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 8;" +
                        "-fx-table-cell-border-color: transparent;"
        );
        moviesTable.setRowFactory(table -> new TableRowStyled());
        moviesTable.skinProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                moviesTable.lookupAll(".column-header-background").forEach(node ->
                        node.setStyle("-fx-background-color:"+ UI.getBlack() +"; -fx-background-radius: 14 14 0 0;")
                );
                moviesTable.lookupAll(".column-header .label").forEach(node ->
                        node.setStyle("-fx-text-fill: "+ UI.getBlack() + "; -fx-font-weight: bold;")
                );
            }
        });

        TableColumn<MovieTableRow, String> idColumn = Table.createTextColumn("ID", 0.8, MovieTableRow::idProperty);
        TableColumn<MovieTableRow, String> nameColumn = Table.createTextColumn("Name", 1.6, MovieTableRow::nameProperty);
        TableColumn<MovieTableRow, String> registeredDateColumn = Table.createTextColumn("Registered Date", 1.1, MovieTableRow::registeredDateProperty);
        TableColumn<MovieTableRow, String> cinemaColumn = Table.createTextColumn("Cinema", 1.1, MovieTableRow::cinemaProperty);
        TableColumn<MovieTableRow, String> showtimeColumn = Table.createTextColumn("Showtime", 1.0, MovieTableRow::showtimeProperty);
        TableColumn<MovieTableRow, String> statusColumn = Table.createTextColumn("Status", 1.1, MovieTableRow::statusProperty);
        idColumn.setSortable(false);
        nameColumn.setSortable(false);
        registeredDateColumn.setSortable(false);
        cinemaColumn.setSortable(false);
        showtimeColumn.setSortable(false);
        statusColumn.setSortable(false);
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle(null);
                    return;
                }

                setText(item);
                setTextFill(Movie.STATUS_CANCELED.equals(item) ? Color.web("#A63C00") : Color.web("#206A37"));
                setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");
            }
        });

        TableColumn<MovieTableRow, Void> actionColumn = new TableColumn<>("Cancel/Not");
        actionColumn.setSortable(false);
        actionColumn.setResizable(false);
        actionColumn.setPrefWidth(130);
        actionColumn.setCellFactory(column -> new TableCell<>() {
            public final Button actionButton = new Button();

            {
                actionButton.setFont(Font.font("Bahnschrift", FontWeight.BOLD, 14));
                UI.applyActionButtonStyle(actionButton);
                actionButton.setOnAction(event -> {
                    MovieTableRow row = getTableView().getItems().get(getIndex());
                    if (Movie.STATUS_CANCELED.equals(row.getStatus())) {
                        row.setStatus(Movie.STATUS_EXISTS);
                    } else {
                        row.setStatus(Movie.STATUS_CANCELED);
                    }
                    actionButton.setText(getActionLabel(row));
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }

                MovieTableRow row = getTableView().getItems().get(getIndex());
                actionButton.setText(getActionLabel(row));
                setGraphic(actionButton);
            }
        });

        moviesTable.getColumns().addAll(idColumn, nameColumn, registeredDateColumn, cinemaColumn, showtimeColumn, statusColumn, actionColumn);

        Button addSessionButton = UI.createSectionAddButton();
        addSessionButton.setOnAction(e -> {
            adminPanel = new AdminPanel();
            adminPanel.showMovieManager(frontDeskOfficerStage, Role.FRONT_DESK_OFFICER);
        });

        VBox centerBar = new VBox(16, moviesLabel, moviesTable, addSessionButton);
        centerBar.setPadding(new Insets(30, 40, 30, 90));

        root.setCenter(centerBar);
    }

    public String getActionLabel(MovieTableRow row) {
        return Movie.STATUS_CANCELED.equals(row.getStatus()) ? "Undo" : "Cancel";
    }

    public void createScene(Stage stage) {
        Label officerPanelLabel = UI.createTitle("Front Desk Officer Panel");

        Button sessionButton = UI.createLeftButton("Session");
        Button moviesButton = UI.createLeftButton("Movies");
        Button shopButton = UI.createLeftButton("Add Shop Item");
        Button exitButton = UI.createExitButton();

        moviesButton.setOnAction(actionEvent -> moviesScene(root));

        sessionButton.setOnAction(e -> sessionScene(root));

        shopButton.setOnAction(e -> {
            if (shopStage == null || !shopStage.isShowing()) {
                shopStage = shopScene();
                shopStage.setOnHidden(event -> shopStage = null);
            } else {
                shopStage.toFront();
                shopStage.requestFocus();
            }
        });

        exitButton.setOnAction(event -> {
            loginScreen = new LoginScreen();
            loginScreen.start(frontDeskOfficerStage);
        });


        Background backgroundLeft = new Background(new BackgroundFill(Color.web(UI.getPanelDark()), CornerRadii.EMPTY, Insets.EMPTY));

        BorderPane topBar = new BorderPane();
        topBar.setCenter(officerPanelLabel);
        topBar.setRight(exitButton);
        topBar.setStyle("-fx-border-color: " + UI.getBorderColor() + "; -fx-border-width: 0 0 1 0; -fx-background-color:" + UI.getDarkGray() + " ;");
        topBar.setPadding(new Insets(10));

        VBox leftBar = new VBox(sessionButton, moviesButton, shopButton);
        leftBar.setBackground(backgroundLeft);
        leftBar.setStyle("-fx-pref-width: 200");
        VBox.setMargin(moviesButton, new Insets(10));
        VBox.setMargin(sessionButton, new Insets(10));
        VBox.setMargin(shopButton, new Insets(10));

        root.setBackground(new Background(new BackgroundFill(Color.web(UI.getDarkGray()), CornerRadii.EMPTY, Insets.EMPTY)));
        root.setTop(topBar);
        root.setLeft(leftBar);
        sessionScene(root);
    }

    public void moviesScene(BorderPane root) {
        Label moviesLabel = UI.createSectionTitle("Movies");

        TableView<AdminMovieRow> moviesTable = Table.createStyledTable(movieData, 320, 920);
        moviesTable.getColumns().addAll(
                Table.createTextColumn("ID", 1.0, AdminMovieRow::idProperty),
                Table.createTextColumn("Name", 1.8, AdminMovieRow::nameProperty),
                Table.createTextColumn("Registered Date", 1.5, AdminMovieRow::registeredDateProperty),
                Table.createMovieStatusColumn("Status", 1.1, AdminMovieRow::statusProperty),
                Table.createMovieActionColumn(this.movieDAO)
        );

        Button addMovieButton = UI.createSectionAddButton();
        addMovieButton.setText("Add");

        addMovieButton.setOnAction(e -> {
            adminPanel = new AdminPanel();
            adminPanel.AddMovieManager(frontDeskOfficerStage);
        });

        VBox centerBar = new VBox(16, moviesLabel, moviesTable, addMovieButton);
        centerBar.setPadding(new Insets(30, 40, 30, 50));

        ScrollPane movieScrollPane = UI.createScrollPane(centerBar);
        root.setCenter(movieScrollPane);
    }
    public Stage shopScene() {
        ItemManagementWindow shop = new ItemManagementWindow();
        return shop.show();
    }



    public static class TableRowStyled extends javafx.scene.control.TableRow<MovieTableRow> {
        @Override
        protected void updateItem(MovieTableRow item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setStyle(null);
                return;
            }

            if (getIndex() % 2 == 0) {
                setStyle("-fx-background-color: " + UI.getDark() + "; -fx-text-background-color: " + UI.getLightText() + ";");
            } else {
                setStyle("-fx-background-color: " + UI.getDarkColumn() + "; -fx-text-background-color: " + UI.getLightText() + ";");
            }
        }
    }
}
