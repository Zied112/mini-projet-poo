package tn.esprit.tickets.ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

import tn.esprit.tickets.db.DatabaseManager;
import tn.esprit.tickets.model.DailyReport;
import tn.esprit.tickets.model.Reservation;
import tn.esprit.tickets.model.TravelClass;
import tn.esprit.tickets.service.TicketService;

public class TicketReservationFrame extends JFrame {
    private JComboBox<String> cbClasse;
    private JCheckBox cbRemise;
    private JComboBox<String> cbVilleDépart;
    private JComboBox<String> cbVilleArrivée;
    private JLabel lblMontant;
    private JLabel lblVoyageDe;
    private JLabel lblVers;
    private double currentMontant = 0.0;

    public TicketReservationFrame() {
        DatabaseManager.init();
        initUI();
    }

    private void initUI() {
        setTitle("Gestion Tickets Train");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Titre (North)
        JPanel panTitre = createTitlePanel();
        add(panTitre, BorderLayout.NORTH);

        // Panel Classe (West)
        JPanel panClasse = createClassPanel();
        add(panClasse, BorderLayout.WEST);

        // Panel Ville (Center)
        JPanel panVille = createCityPanel();
        add(panVille, BorderLayout.CENTER);

        // Panel Montant (South)
        JPanel panMontant = createAmountPanel();
        add(panMontant, BorderLayout.SOUTH);

        // Menu Bar
        createMenuBar();
    }

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 240, 240));
        panel.setPreferredSize(new Dimension(0, 60));
        JLabel label = new JLabel("Réservation Tickets");
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setForeground(new Color(0, 0, 255));
        panel.add(label);
        return panel;
    }

    private JPanel createClassPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(150, 0));

        Border border = BorderFactory.createTitledBorder("Classe :");
        panel.setBorder(border);

        cbClasse = new JComboBox<>(new String[]{"Première", "Deuxième", "Confort"});
        panel.add(cbClasse);
        panel.add(Box.createVerticalStrut(10));

        cbRemise = new JCheckBox("Remise !");
        panel.add(cbRemise);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createCityPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        Border border = BorderFactory.createTitledBorder("Destination :");
        panel.setBorder(border);

        List<String> cities = DatabaseManager.getCities();
        String[] citiesArray = cities.toArray(new String[0]);

        JPanel pDépart = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pDépart.add(new JLabel("Ville Départ :"));
        cbVilleDépart = new JComboBox<>(citiesArray);
        cbVilleDépart.addActionListener(e -> updateSummary());
        pDépart.add(cbVilleDépart);
        panel.add(pDépart);

        panel.add(Box.createVerticalStrut(10));

        JPanel pArrivée = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pArrivée.add(new JLabel("Ville Arrivée :"));
        cbVilleArrivée = new JComboBox<>(citiesArray);
        cbVilleArrivée.addActionListener(e -> updateSummary());
        pArrivée.add(cbVilleArrivée);
        panel.add(pArrivée);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createAmountPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        Border border = BorderFactory.createTitledBorder("Résumé :");
        panel.setBorder(border);

        // Summary line
        JPanel pSummary = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblVoyageDe = new JLabel("Voyage de : ...");
        lblVers = new JLabel("vers : ...");
        pSummary.add(lblVoyageDe);
        pSummary.add(lblVers);
        lblMontant = new JLabel("Montant : 00.00");
        lblMontant.setFont(new Font("Arial", Font.BOLD, 12));
        pSummary.add(lblMontant);
        panel.add(pSummary);

        panel.add(Box.createVerticalStrut(10));

        // Buttons
        JPanel pButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton btnCalculer = new JButton("Calculer !");
        btnCalculer.addActionListener(e -> calculatePrice());
        pButtons.add(btnCalculer);

        JButton btnRéserver = new JButton("Réserver");
        btnRéserver.addActionListener(e -> reserve());
        pButtons.add(btnRéserver);

        panel.add(pButtons);
        return panel;
    }

    private void updateSummary() {
        String départ = (String) cbVilleDépart.getSelectedItem();
        String arrivée = (String) cbVilleArrivée.getSelectedItem();
        lblVoyageDe.setText("Voyage de : " + départ);
        lblVers.setText("vers : " + arrivée);
    }

    private void calculatePrice() {
        String départ = (String) cbVilleDépart.getSelectedItem();
        String arrivée = (String) cbVilleArrivée.getSelectedItem();
        String classeLabel = (String) cbClasse.getSelectedItem();
        boolean remise = cbRemise.isSelected();

        TravelClass classe = TravelClass.fromLabel(classeLabel);
        currentMontant = TicketService.calculatePrice(départ, arrivée, classe, remise);
        lblMontant.setText(String.format("Montant : %.2f", currentMontant));
    }

    private void reserve() {
        if (currentMontant == 0.0) {
            JOptionPane.showMessageDialog(this, "Veuillez calculer le montant d'abord.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String départ = (String) cbVilleDépart.getSelectedItem();
        String arrivée = (String) cbVilleArrivée.getSelectedItem();
        String classeLabel = (String) cbClasse.getSelectedItem();
        boolean remise = cbRemise.isSelected();

        TravelClass classe = TravelClass.fromLabel(classeLabel);
        TicketService.saveReservation(départ, arrivée, classe, remise, currentMontant);

        JOptionPane.showMessageDialog(this, "Réservation enregistrée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
        cbRemise.setSelected(false);
        currentMontant = 0.0;
        lblMontant.setText("Montant : 00.00");
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuBilans = new JMenu("Bilans");
        JMenuItem itemBilanDuJour = new JMenuItem("Bilan du jour");
        itemBilanDuJour.addActionListener(e -> showDailyReport());
        menuBilans.add(itemBilanDuJour);
        menuBar.add(menuBilans);
        setJMenuBar(menuBar);
    }

    private void showDailyReport() {
        DailyReport report = TicketService.getDailyReport(LocalDate.now());
        List<Reservation> reservations = report.getReservations();

        JDialog dialog = new JDialog(this, "Bilan du jour", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel(new BorderLayout());

        // Table
        String[] columns = {"Heure", "Départ", "Arrivée", "Classe", "Remise", "Montant"};
        Object[][] data = new Object[reservations.size()][6];
        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            data[i][0] = r.getReservationTs().toLocalTime().toString();
            data[i][1] = r.getVilleDépart();
            data[i][2] = r.getVilleArrivée();
            data[i][3] = r.getClasse().getLabel();
            data[i][4] = r.isRemise() ? "Oui" : "Non";
            data[i][5] = String.format("%.2f", r.getMontant());
        }

        JTable table = new JTable(data, columns);
        table.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(table);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Total
        JPanel pTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pTotal.add(new JLabel(String.format("Total du jour : %.2f", report.getTotalAmount())));
        contentPanel.add(pTotal, BorderLayout.SOUTH);

        dialog.add(contentPanel);
        dialog.setVisible(true);
    }
}
