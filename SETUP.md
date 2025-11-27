# Configuration Eclipse - Gestion Tickets Train

## Étapes de configuration

### 1. Importer le projet dans Eclipse
- Ouvrir Eclipse
- `File > Import > Existing Projects into Workspace`
- Sélectionner le dossier `Mini projet poo`
- Cliquer sur `Finish`

### 2. Télécharger le pilote SQLite JDBC
- Télécharger `sqlite-jdbc-3.45.1.0.jar` depuis :
  https://github.com/xerial/sqlite-jdbc/releases
- Placer le fichier JAR dans le dossier `lib/` du projet

### 3. Configurer le Build Path dans Eclipse
- Clic droit sur le projet → `Build Path > Configure Build Path…`
- Onglet **Libraries**
- Cliquer sur `Add JARs…`
- Naviguer vers `lib/sqlite-jdbc-3.45.1.0.jar`
- Cliquer sur `Apply and Close`

### 4. Lancer l'application
- Clic droit sur `src/tn/esprit/tickets/App.java`
- `Run As > Java Application`

## Notes importantes

- **Sans le pilote SQLite** : L'application démarre mais fonctionne en mémoire (données non persistées).
- **Avec le pilote SQLite** : Les tables sont créées automatiquement dans `data/train.db` au premier lancement.
- Les trajets d'exemple sont injectés automatiquement si la table `Prix` est vide.

## Dépannage

Si vous voyez l'erreur `ClassNotFoundException: org.sqlite.JDBC` :
- Vérifiez que le fichier JAR est bien dans le dossier `lib/`
- Vérifiez que le Build Path inclut ce JAR
- Nettoyez et reconstruisez le projet : `Project > Clean…`
