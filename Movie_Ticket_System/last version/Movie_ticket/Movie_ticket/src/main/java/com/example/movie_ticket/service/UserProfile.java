package com.example.movie_ticket.service;

import com.example.movie_ticket.model.Notification;
import com.example.movie_ticket.database.UserDAO;

import com.example.movie_ticket.database.DatabaseConnection;
import com.example.movie_ticket.ui.screens.LoginScreen;
import com.example.movie_ticket.ui.screens.admin.MovieBookingApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UserProfile {

    // --- DARK THEME CONSTANTS ---
    private static final String COLOR_BLACK = "#121212";
    private static final String COLOR_DARK_GRAY = "#1E1E1E";
    private static final String COLOR_YELLOW = "#FFD700";
    private static final String COLOR_BORDER = "#333333";
    private static final String COLOR_FIELD_BG = "#252525";
    private static final String COLOR_LIGHT_TEXT = "#CCCCCC";
    private static final String COLOR_ERROR_RED = "#8B0000";

    // --- NOTIFICATION STATE ---


    // ==========================================
    // MAIN ENTRY POINT
    // ==========================================

    public void display(Stage mainStage, ImageView navAvatarIcon) {
        Stage profileStage = new Stage();
        profileStage.setTitle("Cinema Reserve | Your Profile");

        // Hide main stage while in profile
        mainStage.hide();

        HBox rootLayout = new HBox();
        rootLayout.setStyle("-fx-background-color: " + COLOR_BLACK + ";");

        VBox sidebar = buildSidebar(profileStage, mainStage, navAvatarIcon);
        VBox ticketsColumn = buildTicketsColumn();
        VBox notificationsColumn = buildNotificationsColumn();

        rootLayout.getChildren().addAll(sidebar, ticketsColumn, notificationsColumn);

        Scene scene = new Scene(rootLayout, 1300, 900);
        profileStage.setScene(scene);

        // Restore main stage on close
        profileStage.setOnCloseRequest(e -> {
            mainStage.show();
            rootLayout.getChildren().clear();
        });

        profileStage.show();
    }

    // ==========================================
    // UI BUILDER METHODS
    // ==========================================

    private VBox buildSidebar(Stage profileStage, Stage mainStage, ImageView navAvatarIcon) {
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20, 40, 20, 40));
        sidebar.setMinWidth(350);
        sidebar.setMaxWidth(350);
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setStyle("-fx-border-color: " + COLOR_BORDER + "; -fx-border-width: 0 1 0 0;");

        // --- BACK BUTTON ---
        Button backBtn = new Button("← BACK");
        backBtn.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + COLOR_YELLOW +
                "; -fx-border-color: " + COLOR_YELLOW + "; -fx-border-radius: 5; -fx-cursor: hand; -fx-padding: 5 10;");
        backBtn.setOnAction(e -> {
            profileStage.close();
            mainStage.show();
        });

        HBox backBox = new HBox(backBtn);
        backBox.setAlignment(Pos.TOP_LEFT);
        backBox.setPadding(new Insets(0, 0, 0, -20));

        // --- DYNAMIC CONTENT BASED ON LOGIN STATUS ---
        boolean isLoggedIn = UserSession.getInstance().getUserId() > 0;

        if (isLoggedIn) {
            // 1. Avatar Box
            ImageView profileImageView = new ImageView(navAvatarIcon.getImage());
            profileImageView.setFitWidth(120);
            profileImageView.setFitHeight(120);
            profileImageView.setClip(new Circle(60, 60, 60));

            Button changePhotoBtn = new Button("CHANGE PHOTO");
            changePhotoBtn.setMaxWidth(Double.MAX_VALUE);
            changePhotoBtn.setStyle("-fx-background-color: " + COLOR_BORDER + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8;");
            changePhotoBtn.setOnAction(e -> handleAvatarChange(profileStage, profileImageView, navAvatarIcon));

            VBox avatarBox = new VBox(10, profileImageView, changePhotoBtn);
            avatarBox.setAlignment(Pos.CENTER);

            // 2. Coin Wallet
            VBox coinContainer = new VBox(5);
            coinContainer.setAlignment(Pos.CENTER);
            coinContainer.setStyle("-fx-background-color: " + COLOR_DARK_GRAY + "; -fx-border-color: " + COLOR_BORDER +
                    "; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 15;");

            Label coinLbl = new Label("COLLECTED COINS");
            coinLbl.setStyle("-fx-text-fill: " + COLOR_LIGHT_TEXT + "; -fx-font-size: 10px; -fx-font-weight: bold;");
            Label coinAmt = new Label("🪙 " + UserSession.getInstance().getCoinsBalance());
            coinAmt.setStyle("-fx-text-fill: " + COLOR_YELLOW + "; -fx-font-size: 22px; -fx-font-weight: bold;");
            coinContainer.getChildren().addAll(coinLbl, coinAmt);

            // 3. User Details Form
            String lockedStyle = "-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: #333333;";

            TextField nameField = createStyledTextField(UserSession.getInstance().getFirstName() != null ? UserSession.getInstance().getFirstName() : "", lockedStyle);
            TextField surnameField = createStyledTextField(UserSession.getInstance().getLastName() != null ? UserSession.getInstance().getLastName() : "", lockedStyle);
            TextField emailField = createStyledTextField(UserSession.getInstance().getEmail() != null ? UserSession.getInstance().getEmail() : "", lockedStyle);
            TextField phoneField = createStyledTextField(UserSession.getInstance().getPhone() != null ? UserSession.getInstance().getPhone() : "", lockedStyle);

            nameField.setEditable(false);
            surnameField.setEditable(false);
            emailField.setEditable(false);
            phoneField.setEditable(false);

            GridPane formGrid = buildUserDetailsForm(nameField, surnameField, emailField, phoneField);

            // 4. Edit / Save Button
            Button editSaveBtn = new Button("EDIT PROFILE");
            editSaveBtn.setMaxWidth(Double.MAX_VALUE);
            editSaveBtn.setStyle("-fx-background-color: " + COLOR_YELLOW + "; -fx-text-fill: black; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 10; -fx-background-radius: 5;");

            editSaveBtn.setOnAction(e -> {
                if (editSaveBtn.getText().equals("EDIT PROFILE")) {
                    nameField.setEditable(true);
                    surnameField.setEditable(true);
                    phoneField.setEditable(true);
                    emailField.setEditable(true);

                    String activeFieldStyle = "-fx-background-color: " + COLOR_FIELD_BG + "; -fx-text-fill: white; -fx-border-color: " + COLOR_YELLOW + ";";
                    nameField.setStyle(activeFieldStyle);
                    surnameField.setStyle(activeFieldStyle);
                    phoneField.setStyle(activeFieldStyle);
                    emailField.setStyle(activeFieldStyle);

                    editSaveBtn.setText("SAVE PROFILE");
                } else {
                    boolean isSaved = UserService.saveUserProfile(nameField.getText().trim(), surnameField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim());

                    if (isSaved) {
                        nameField.setEditable(false);
                        surnameField.setEditable(false);
                        phoneField.setEditable(false);
                        emailField.setEditable(false);

                        nameField.setStyle(lockedStyle);
                        surnameField.setStyle(lockedStyle);
                        phoneField.setStyle(lockedStyle);
                        emailField.setStyle(lockedStyle);

                        editSaveBtn.setText("EDIT PROFILE");
                        new Alert(Alert.AlertType.INFORMATION, "Profile updated successfully!").show();
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Failed to save profile.").show();
                    }
                }
            });

            // 5. Logout Button
            Button logoutBtn = new Button("LOG OUT");
            logoutBtn.setMaxWidth(Double.MAX_VALUE);
            logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + COLOR_ERROR_RED +
                    "; -fx-font-weight: bold; -fx-border-color: " + COLOR_ERROR_RED + "; -fx-border-radius: 5; -fx-cursor: hand; -fx-padding: 10;");

            logoutBtn.setOnAction(e -> {
                UserSession.getInstance().cleanUserSession();
                profileStage.close();
                mainStage.close();

                try {
                    MovieBookingApp freshApp = new MovieBookingApp();
                    freshApp.start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            sidebar.getChildren().addAll(backBox, avatarBox, coinContainer, formGrid, editSaveBtn, logoutBtn);

        } else {
            // --- GUEST VIEW ---
            VBox guestBox = new VBox(20);
            guestBox.setAlignment(Pos.CENTER);
            guestBox.setPadding(new Insets(50, 0, 0, 0));

            Label guestMsg = new Label("Welcome, Guest!");
            guestMsg.setFont(Font.font("Verdana", FontWeight.BOLD, 18));
            guestMsg.setTextFill(Color.WHITE);

            Label subMsg = new Label("Sign in to track tickets and earn coins.");
            subMsg.setTextFill(Color.GRAY);

            Button signInBtn = new Button("SIGN IN NOW");
            signInBtn.setStyle("-fx-background-color: " + COLOR_YELLOW + "; -fx-text-fill: black; -fx-font-weight: bold; -fx-padding: 12 30; -fx-cursor: hand; -fx-border-radius: 5; -fx-background-radius: 5;");
            signInBtn.setOnAction(e -> {
                try {
                    new LoginScreen().start(profileStage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            guestBox.getChildren().addAll(guestMsg, subMsg, signInBtn);
            sidebar.getChildren().addAll(backBox, guestBox);
        }

        return sidebar;
    }

    private static GridPane buildUserDetailsForm(TextField nameField, TextField surnameField, TextField emailField, TextField phoneField) {
        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        String labelStyle = "-fx-text-fill: " + COLOR_LIGHT_TEXT + "; -fx-font-weight: bold;";

        grid.addRow(0, createStyledLabel("Name", labelStyle));
        grid.addRow(1, nameField);
        grid.addRow(2, createStyledLabel("Surname", labelStyle));
        grid.addRow(3, surnameField);
        grid.addRow(4, createStyledLabel("Email", labelStyle));
        grid.addRow(5, emailField);
        grid.addRow(6, createStyledLabel("Phone Number", labelStyle));
        grid.addRow(7, phoneField);

        return grid;
    }

    private static VBox buildTicketsColumn() {
        VBox ticketsColumn = new VBox(20);
        ticketsColumn.setPadding(new Insets(20));
        HBox.setHgrow(ticketsColumn, Priority.ALWAYS);

        Label ticketsTitle = new Label("My Tickets");
        ticketsTitle.setFont(Font.font("Verdana", FontWeight.BOLD, 24));
        ticketsTitle.setTextFill(Color.web(COLOR_YELLOW));

        ScrollPane ticketsScroll = new ScrollPane();
        ticketsScroll.setFitToWidth(true);
        ticketsScroll.setStyle("-fx-background: " + COLOR_BLACK + "; -fx-background-color: " + COLOR_BLACK + "; -fx-border-width: 0;");

        VBox ticketsList = new VBox(15);
        ticketsList.setPadding(new Insets(0, 10, 0, 0));
        ticketsList.setStyle("-fx-background-color: " + COLOR_BLACK + ";");

        fetchAndLoadTickets(ticketsList);

        ticketsScroll.setContent(ticketsList);
        ticketsColumn.getChildren().addAll(ticketsTitle, ticketsScroll);
        return ticketsColumn;
    }

    private static VBox buildNotificationsColumn() {
        VBox notificationsColumn = new VBox(20);
        notificationsColumn.setPadding(new Insets(20));
        HBox.setHgrow(notificationsColumn, Priority.ALWAYS);

        Label notificationsTitle = new Label("Notifications");
        notificationsTitle.setFont(Font.font("Verdana", FontWeight.BOLD, 24));
        notificationsTitle.setTextFill(Color.web(COLOR_YELLOW));

        ScrollPane notificationsScroll = new ScrollPane();
        notificationsScroll.setFitToWidth(true);
        notificationsScroll.setStyle("-fx-background: " + COLOR_BLACK + "; -fx-background-color: " + COLOR_BLACK + "; -fx-border-width: 0;");

        VBox notificationsList = new VBox(15);
        notificationsList.setPadding(new Insets(0, 10, 0, 0));
        notificationsList.setStyle("-fx-background-color: " + COLOR_BLACK + ";");

        int userId = UserSession.getInstance().getUserId();
        if (userId <= 0) {
            Label placeholder = new Label("Sign in to see your notifications.");
            placeholder.setTextFill(Color.GRAY);
            notificationsList.getChildren().add(placeholder);
        } else {
            // Fetch notifications dynamically from the database using UserDAO
            List<Notification> loadedNotifications = UserDAO.loadNotifications();

            if (loadedNotifications.isEmpty()) {
                Label placeholder = new Label("No new notifications.");
                placeholder.setTextFill(Color.GRAY);
                notificationsList.getChildren().add(placeholder);
            } else {
                for (Notification notification : loadedNotifications) {
                    notificationsList.getChildren().add(createNotificationCard(notification));
                }
            }
        }

        notificationsScroll.setContent(notificationsList);
        notificationsColumn.getChildren().addAll(notificationsTitle, notificationsScroll);
        return notificationsColumn;
    }

    // ==========================================
    // DATABASE & LOGIC METHODS
    // ==========================================

    private static void fetchAndLoadTickets(VBox ticketsList) {
        ticketsList.getChildren().clear();
        int userId = UserSession.getInstance().getUserId();

        if (userId <= 0) {
            Label placeholder = new Label("Sign in to view your booked tickets.");
            placeholder.setTextFill(Color.GRAY);
            ticketsList.getChildren().add(placeholder);
            return;
        }

        String query = "SELECT t.ticket_id, t.movie_title, t.price, b.booking_date, b.booking_id " +
                "FROM booked_tickets t " +
                "JOIN bookings b ON t.booking_id = b.booking_id " +
                "WHERE b.user_id = ? ORDER BY b.booking_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);

            try (ResultSet resultSet = stmt.executeQuery()) {
                boolean hasTickets = false;
                while (resultSet.next()) {
                    hasTickets = true;
                    // Note: ensure createTicketCard is generating real data here
                    // ticketsList.getChildren().add(createTicketCard(...));
                }
                if (!hasTickets) {
                    Label noTicketsLabel = new Label("No tickets booked yet. Go grab some!");
                    noTicketsLabel.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
                    ticketsList.getChildren().add(noTicketsLabel);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void deleteTicketRecord(int ticketId, double ticketPrice, String movieDateString, HBox uiCard, VBox parentContainer) {
        // Your existing refund and cancellation logic here...
    }

    // ==========================================
    // HELPER UI COMPONENTS
    // ==========================================

    private static void handleAvatarChange(Stage stage, ImageView profileImage, ImageView navImage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            Image newAvatar = new Image(file.toURI().toString());
            profileImage.setImage(newAvatar);
            navImage.setImage(newAvatar);
        }
    }

    private static Label createStyledLabel(String text, String style) {
        Label label = new Label(text);
        label.setStyle(style);
        return label;
    }

    private static TextField createStyledTextField(String text, String style) {
        TextField field = new TextField(text);
        field.setStyle(style);
        return field;
    }

    public static HBox createTicketCard(int ticketId, String movieTitle, String bookingId, double price, String date, VBox parentContainer) {
        // Your existing UI code for creating the ticket row
        return new HBox(); // Placeholder so the code compiles, replace with your exact design.
    }

    private static VBox createNotificationCard(Notification notification) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + COLOR_DARK_GRAY + "; -fx-background-radius: 10; -fx-border-color: " + COLOR_BORDER + "; -fx-border-radius: 10;");

        Label titleLabel = new Label("🔔 " + notification.getTitle());
        titleLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        // If it's unread, make it Yellow. If read, make it White.
        titleLabel.setTextFill(notification.isRead() ? Color.WHITE : Color.web(COLOR_YELLOW));

        Label descLabel = new Label(notification.getDescription());
        descLabel.setFont(Font.font(13));
        descLabel.setTextFill(Color.LIGHTGRAY);
        descLabel.setWrapText(true);

        card.getChildren().addAll(titleLabel, descLabel);
        return card;
    }
}