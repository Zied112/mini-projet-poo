package tn.esprit.tickets.model;

import java.time.LocalDateTime;

public class Reservation {
    private LocalDateTime reservationTs;
    private String villeDépart;
    private String villeArrivée;
    private TravelClass classe;
    private boolean remise;
    private double montant;

    public Reservation(LocalDateTime reservationTs, String villeDépart, String villeArrivée,
                       TravelClass classe, boolean remise, double montant) {
        this.reservationTs = reservationTs;
        this.villeDépart = villeDépart;
        this.villeArrivée = villeArrivée;
        this.classe = classe;
        this.remise = remise;
        this.montant = montant;
    }

    public LocalDateTime getReservationTs() {
        return reservationTs;
    }

    public String getVilleDépart() {
        return villeDépart;
    }

    public String getVilleArrivée() {
        return villeArrivée;
    }

    public TravelClass getClasse() {
        return classe;
    }

    public boolean isRemise() {
        return remise;
    }

    public double getMontant() {
        return montant;
    }
}
