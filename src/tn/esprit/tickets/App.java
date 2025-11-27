package tn.esprit.tickets;

import javax.swing.SwingUtilities;

import tn.esprit.tickets.ui.TicketReservationFrame;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TicketReservationFrame().setVisible(true));
    }
}
