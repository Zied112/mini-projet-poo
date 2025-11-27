package tn.esprit.tickets.model;

import java.util.List;

public class DailyReport {
    private List<Reservation> reservations;
    private double totalAmount;

    public DailyReport(List<Reservation> reservations, double totalAmount) {
        this.reservations = reservations;
        this.totalAmount = totalAmount;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
