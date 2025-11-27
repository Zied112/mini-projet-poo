package tn.esprit.tickets.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import tn.esprit.tickets.db.DatabaseManager;
import tn.esprit.tickets.model.DailyReport;
import tn.esprit.tickets.model.Reservation;
import tn.esprit.tickets.model.TravelClass;

public class TicketService {
    public static final double DISCOUNT_RATE = 0.10; // 10% discount

    public static double calculatePrice(String villeDépart, String villeArrivée, TravelClass classe, boolean remise) {
        double basePrice = DatabaseManager.getPrice(villeDépart, villeArrivée);
        double classPrice = basePrice * classe.getMultiplier();
        if (remise) {
            classPrice *= (1 - DISCOUNT_RATE);
        }
        return Math.round(classPrice * 100.0) / 100.0;
    }

    public static void saveReservation(String villeDépart, String villeArrivée, TravelClass classe, 
                                       boolean remise, double montant) {
        Reservation reservation = new Reservation(
                LocalDateTime.now(),
                villeDépart,
                villeArrivée,
                classe,
                remise,
                montant
        );
        DatabaseManager.saveReservation(reservation);
    }

    public static DailyReport getDailyReport(LocalDate date) {
        List<Reservation> reservations = DatabaseManager.getDailyReservations(date);
        double totalAmount = reservations.stream().mapToDouble(Reservation::getMontant).sum();
        return new DailyReport(reservations, totalAmount);
    }
}
