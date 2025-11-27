package tn.esprit.tickets.model;

public enum TravelClass {
    PREMIERE("Première", 1.30),
    DEUXIEME("Deuxième", 1.0),
    CONFORT("Confort", 1.50);

    private final String label;
    private final double multiplier;

    TravelClass(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public static TravelClass fromLabel(String label) {
        for (TravelClass tc : values()) {
            if (tc.label.equals(label)) {
                return tc;
            }
        }
        return DEUXIEME;
    }
}
