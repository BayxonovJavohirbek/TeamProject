package com.example.movie_ticket.database;

import com.example.movie_ticket.model.CustomerRow;
import com.example.movie_ticket.model.Notification;
import com.example.movie_ticket.model.Product;
import com.example.movie_ticket.service.UserSession;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public boolean registerCustomer(String name, String surname, String login, String password, String email, String phone) {
        String insertAccount = "INSERT INTO accounts (login, password, email) VALUES (?, ?, ?)";
        String insertPerson = "INSERT INTO users (name, surname, login_fk, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement psAcc = conn.prepareStatement(insertAccount)) {
                psAcc.setString(1, login);
                psAcc.setString(2, password);
                psAcc.setString(3, email);
                psAcc.executeUpdate();
            }

            try (PreparedStatement psPers = conn.prepareStatement(insertPerson)) {
                psPers.setString(1, name);
                psPers.setString(2, surname);
                psPers.setString(3, login); // Link to account via login
                psPers.setString(4, phone);
                psPers.executeUpdate();
            }

            conn.commit(); // Confirm save
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                Connection conn = DatabaseConnection.getConnection();
                if (conn != null) {
                    conn.rollback(); // Rollback on error
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        }
    }

    public String authenticateUser(String login, String password) {
        String sql = "SELECT role FROM accounts WHERE login = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void loadUserDataToSession(String login) {
        String query = "SELECT a.login, a.email, u.id, u.name, u.surname, u.phone, u.balance " +
                "FROM accounts a " +
                "JOIN users u ON a.login = u.login_fk " +
                "WHERE a.login = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, login);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                int id = resultSet.getInt("id");
                String username = resultSet.getString("login");
                double coins = resultSet.getDouble("balance");
                String firstName = resultSet.getString("name");
                String lastName = resultSet.getString("surname");
                String phone = resultSet.getString("phone");
                String email = resultSet.getString("email");

                UserSession.getInstance().loginUser(id, username, coins, firstName, lastName, phone, email);
                System.out.println("SUCCESS! User data loaded into session. Name: " + firstName);
            } else {
                System.out.println("WARNING: Login exists in accounts, but no linked record in users table!");
            }
        } catch (Exception e) {
            System.err.println("!!! SQL QUERY ERROR !!!");
            e.printStackTrace();
        }
    }


    public int getNumberOfCustomers() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public List<CustomerRow> getAllCustomers() {
        List<CustomerRow> customersList = new ArrayList<>();
        String sql = "SELECT id, registered_date, booked_tickets, status FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("id");
                String regDate = rs.getString("registered_date");
                String bookedTickets = String.valueOf(rs.getInt("booked_tickets"));
                String status = rs.getString("status");

                if (status == null) {
                    status = "Active";
                }

                CustomerRow row = new CustomerRow(id, regDate, bookedTickets, status);
                customersList.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customersList;
    }

    public void updateUserStatus(String userId, String newStatus) {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public double getBalance(String userId) {
        String sql = "SELECT balance FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0.0;
    }

    public void updateBalance(String userId, double newBalance) {
        String sql = "UPDATE users SET balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newBalance);
            ps.setString(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }



    public static UserProfileData loadProfile() {
        int userId = UserSession.getInstance().getUserId();
        if (userId <= 0) return new UserProfileData("", "", "", "");

        String sql = "SELECT name AS first_name, surname AS last_name, phone " +
                "FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Note: Email is in the accounts table. We pull what we can from users here.
                    return new UserProfileData(
                            nvl(rs.getString("first_name")),
                            nvl(rs.getString("last_name")),
                            "", // Email omitted here or requires JOIN with accounts
                            nvl(rs.getString("phone"))
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.loadProfile: " + e.getMessage());
        }
        return new UserProfileData("", "", "", "");
    }

    public static boolean saveProfile(String firstName, String lastName, String email, String phone) {
        int userId = UserSession.getInstance().getUserId();
        String sql = "UPDATE users SET name=?, surname=?, phone=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, phone);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UserDAO.saveProfile: " + e.getMessage());
            return false;
        }
    }



    public static List<TicketData> loadTickets() {
        List<TicketData> list = new ArrayList<>();
        int userId = UserSession.getInstance().getUserId();
        if (userId <= 0) return list;

        String sql =
                "SELECT t.ticket_id, t.booking_id, t.movie_title, t.price, " +
                        "       t.show_time, t.booked_at, b.payment_method " +
                        "FROM booked_tickets t " +
                        "JOIN bookings b ON t.booking_id = b.booking_id " +
                        "WHERE b.user_id = ? " +
                        "ORDER BY t.booked_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String rawShowTime = rs.getString("show_time");
                    LocalDateTime showTime = null;

                    if (rawShowTime != null && !rawShowTime.trim().isEmpty()) {
                        String cleaned = rawShowTime.trim();
                        try {
                            if (cleaned.length() == 16) {
                                showTime = LocalDateTime.parse(cleaned, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                            } else if (cleaned.length() >= 19) {
                                showTime = LocalDateTime.parse(cleaned.substring(0, 16), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                            }
                        } catch (Exception parseEx) {
                            System.err.println("Could not parse show_time: '" + cleaned + "' — " + parseEx.getMessage());
                        }
                    }

                    Timestamp bookedTs = rs.getTimestamp("booked_at");
                    String bookedAt = bookedTs != null
                            ? bookedTs.toLocalDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                            : "N/A";

                    list.add(new TicketData(
                            rs.getInt("ticket_id"),
                            rs.getString("booking_id"),
                            rs.getString("movie_title"),
                            rs.getDouble("price"),
                            showTime,
                            bookedAt,
                            nvl(rs.getString("payment_method"))
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.loadTickets: " + e.getMessage());
        }
        return list;
    }

    public static boolean deleteTicket(int ticketId) {
        String sql = "DELETE FROM booked_tickets WHERE ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UserDAO.deleteTicket: " + e.getMessage());
            return false;
        }
    }



    public static List<Notification> loadNotifications() {
        return Notification.loadForCurrentUser();
    }

    public static void sendNotification(int userId, String title, String desc) {
        Notification.send(userId, title, desc);
    }

    public static void markNotificationRead(int notifId) {
        Notification.markRead(notifId);
    }

    public static void markAllNotificationsRead(int userId) {
        Notification.markAllRead(userId);
    }



    public static String loadShowTimesForMovie(String movieTitle) {
        String sql =
                "SELECT DISTINCT s.show_time " +
                        "FROM shows s " +
                        "JOIN movies m ON s.movie_id = m.movie_id " +
                        "WHERE m.title = ? " +
                        "ORDER BY s.show_time " +
                        "LIMIT 4";

        StringBuilder result = new StringBuilder();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movieTitle);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String raw = rs.getString("show_time");
                    if (raw != null && raw.length() >= 16) {
                        if (result.length() > 0) result.append("  •  ");
                        result.append(raw.substring(11, 16));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("UserDAO.loadShowTimes: " + e.getMessage());
        }
        return result.length() > 0 ? result.toString() : "No showtimes";
    }



    public static class UserProfileData {
        public final String firstName, lastName, email, phone;
        public UserProfileData(String fn, String ln, String em, String ph) {
            firstName = fn; lastName = ln; email = em; phone = ph;
        }
    }

    public static class TicketData {
        public final int           ticketId;
        public final String        bookingId;
        public final String        movieTitle;
        public final double        price;
        public final LocalDateTime showTime;
        public final String        bookedAt;
        public final String        payMethod;

        public TicketData(int ticketId, String bookingId, String movieTitle,
                          double price, LocalDateTime showTime,
                          String bookedAt, String payMethod) {
            this.ticketId   = ticketId;
            this.bookingId  = bookingId;
            this.movieTitle = movieTitle;
            this.price      = price;
            this.showTime   = showTime;
            this.bookedAt   = bookedAt;
            this.payMethod  = payMethod;
        }

        public boolean isRefundEligible() {
            if (showTime == null) return false;
            return LocalDateTime.now().plusHours(2).isBefore(showTime);
        }
    }

    public void savePurchase(String userId, int productId) {
        String sql = "INSERT INTO user_products (user_id, product_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void deletePurchase(String userId, int productId) {
        String sql = "DELETE FROM user_products WHERE user_id = ? AND product_id = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Product> getUserProducts(String userId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.* FROM products p " +
                "JOIN user_products up ON p.id = up.product_id " +
                "WHERE up.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getString("image_path"),
                            rs.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return products;
    }

    // Null-safe string helper
    private static String nvl(String s) { return s != null ? s : ""; }
}