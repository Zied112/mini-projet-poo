# Gestion Tickets Train

Application Java Swing permettant de calculer le prix de tickets de train et d'enregistrer les réservations dans une base de données SQLite via JDBC (`java.sql`). L'interface respecte les contraintes fournies (layout BorderLayout, panneaux thématiques, panneau "Bilan du jour", etc.).

## Structure du projet

```
Mini projet poo/
├── .classpath
├── .project
├── README.md
├── data/                     # Fichier SQLite généré au premier lancement
└── src/
    └── tn/esprit/tickets/
        ├── App.java
        ├── db/DatabaseManager.java
        ├── model/DailyReport.java
        ├── model/Reservation.java
        ├── model/TravelClass.java
        ├── service/TicketService.java
        └── ui/TicketReservationFrame.java
```

## Prérequis

1. **JDK 11+** (testé avec JDK 21).
2. **Pilote JDBC SQLite** (ex. `sqlite-jdbc-3.45.1.0.jar` de [xerial](https://github.com/xerial/sqlite-jdbc/releases)).

## Mise en place dans Eclipse

1. `File > Import > Existing Projects into Workspace` et pointer vers le dossier `Mini projet poo`.
2. Télécharger le pilote SQLite et le placer dans un dossier `lib/` à la racine du projet.
3. Dans Eclipse : clic droit sur le projet → `Build Path > Configure Build Path…` → onglet **Libraries** → `Add JARs…` → sélectionner `lib/sqlite-jdbc-*.jar`.
4. Lancer `App.java` en tant qu'application Java.

> Sans le pilote, l'application démarre mais travaille en mémoire (données non persistées). Avec le pilote, les tables SQLite `Prix` et `Reservations` sont créées/initialisées automatiquement dans `data/train.db`.

## Base de données

- `Prix(ville_depart, ville_arrivee, tarif_base)` : tarifs aller simple.
- `Reservations(reservation_ts, ville_depart, ville_arrivee, classe, remise, montant)` : réservation horodatée (clé primaire `reservation_ts`).

Des trajets d'exemple sont injectés automatiquement au démarrage si la table `Prix` est vide.

## Fonctionnalités principales

- Sélection de la classe (Première, Deuxième, Confort) + option "Remise".
- Sélection des villes de départ/arrivée avec récapitulatif en bas.
- Bouton **Calculer !** :
  - applique +30 % pour Première, +50 % pour Confort (Deuxième = tarif de base) ;
  - applique une remise de 10 % si la case est cochée.
- Bouton **Réserver** : enregistre la réservation dans la base puis réinitialise la remise.
- Menu **Bilans → Bilan du jour** : affiche les réservations du jour et le total encaissé.

## Personnalisation

- Les trajets/ta rifs peuvent être modifiés directement dans la table `Prix` (SQLite) ou via un outil tel que `DB Browser for SQLite`.
- Le taux de remise peut être ajusté dans `TicketService.DISCOUNT_RATE`.

## Tests rapides

1. Choisir un trajet et une classe.
2. Cliquer sur **Calculer !** pour afficher le montant dans le panneau "Résumé".
3. Cliquer sur **Réserver** pour insérer une ligne dans `Reservations`.
4. Ouvrir **Bilans → Bilan du jour** pour vérifier l'enregistrement.
