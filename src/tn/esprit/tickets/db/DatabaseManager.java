package tn.esprit.tickets.db;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tn.esprit.tickets.model.Reservation;
import tn.esprit.tickets.model.TravelClass;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:data/train.db";
    private static Connection connection;
    private static Map<String, Double> inMemoryPrices = new HashMap<>();
    private static List<Reservation> inMemoryReservations = new ArrayList<>();
    private static boolean useInMemory = false;

    public static void init() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            createTables();
            initializePrices();
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found. Working in memory mode.");
            connection = null;
            useInMemory = true;
            initializeInMemoryPrices();
        } catch (SQLException e) {
            e.printStackTrace();
            useInMemory = true;
            initializeInMemoryPrices();
        }
    }

    private static void initializeInMemoryPrices() {
        inMemoryPrices.put("Tunis-Sousse", 15.0);
        inMemoryPrices.put("Tunis-Sfax", 25.0);
        inMemoryPrices.put("Tunis-Gafsa", 35.0);
        inMemoryPrices.put("Sousse-Sfax", 12.0);
        inMemoryPrices.put("Sousse-Gafsa", 25.0);
        inMemoryPrices.put("Sfax-Gafsa", 15.0);
    }

    private static void createTables() throws SQLException {
        if (connection == null) return;

        String createPrix = "CREATE TABLE IF NOT EXISTS Prix ("
                + "ville_depart TEXT NOT NULL, "
                + "ville_arrivee TEXT NOT NULL, "
                + "tarif_base REAL NOT NULL, "
                + "PRIMARY KEY (ville_depart, ville_arrivee))";

        String createReservations = "CREATE TABLE IF NOT EXISTS Reservations ("
                + "reservation_ts TEXT PRIMARY KEY, "
                + "ville_depart TEXT NOT NULL, "
                + "ville_arrivee TEXT NOT NULL, "
                + "classe TEXT NOT NULL, "
                + "remise INTEGER NOT NULL, "
                + "montant REAL NOT NULL)";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createPrix);
            stmt.execute(createReservations);
        }
    }

    private static void initializePrices() throws SQLException {
        if (connection == null) return;

        String checkQuery = "SELECT COUNT(*) FROM Prix";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkQuery)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertPrices = "INSERT INTO Prix (ville_depart, ville_arrivee, tarif_base) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertPrices)) {
                    Object[][] prices = {
                            {"Tunis", "Sousse", 15.0},
                            {"Tunis", "Sfax", 25.0},
                            {"Tunis", "Gafsa", 35.0},
                            {"Sousse", "Sfax", 12.0},
                            {"Sousse", "Gafsa", 25.0},
                            {"Sfax", "Gafsa", 15.0}
                    };
                    for (Object[] price : prices) {
                        pstmt.setString(1, (String) price[0]);
                        pstmt.setString(2, (String) price[1]);
                        pstmt.setDouble(3, (Double) price[2]);
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                    connection.commit();
                }
            }
        }
    }

    public static double getPrice(String villeDépart, String villeArrivée) {
        if (connection == null) return 0.0;

        String query = "SELECT tarif_base FROM Prix WHERE ville_depart = ? AND ville_arrivee = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, villeDépart);
            pstmt.setString(2, villeArrivée);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("tarif_base");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public static List<String> getCities() {
        List<String> cities = new ArrayList<>();
        if (connection == null) {
            cities.addAll(List.of("Tunis", "Sousse", "Sfax", "Gafsa"));
            return cities;
        }

        String query = "SELECT DISTINCT ville_depart FROM Prix UNION SELECT DISTINCT ville_arrivee FROM Prix ORDER BY 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                cities.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cities;
    }

    public static void saveReservation(Reservation reservation) {
        if (connection == null) return;

        String insert = "INSERT INTO Reservations (reservation_ts, ville_depart, ville_arrivee, classe, remise, montant) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insert)) {
            pstmt.setString(1, reservation.getReservationTs().toString());
            pstmt.setString(2, reservation.getVilleDépart());
            pstmt.setString(3, reservation.getVilleArrivée());
            pstmt.setString(4, reservation.getClasse().getLabel());
            pstmt.setInt(5, reservation.isRemise() ? 1 : 0);
            pstmt.setDouble(6, reservation.getMontant());
            pstmt.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Reservation> getDailyReservations(LocalDate date) {
        List<Reservation> reservations = new ArrayList<>();
        if (connection == null) return reservations;

        String query = "SELECT * FROM Reservations WHERE DATE(reservation_ts) = ? ORDER BY reservation_ts DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, date.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime ts = LocalDateTime.parse(rs.getString("reservation_ts"));
                    String villeDépart = rs.getString("ville_depart");
                    String villeArrivée = rs.getString("ville_arrivee");
                    TravelClass classe = TravelClass.fromLabel(rs.getString("classe"));
                    boolean remise = rs.getInt("remise") == 1;
                    double montant = rs.getDouble("montant");

                    reservations.add(new Reservation(ts, villeDépart, villeArrivée, classe, remise, montant));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }

    public static void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
