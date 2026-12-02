# AppQuestionnaire — Projet COO 2026 (L3 MIASHS info, UT2J)

Équipe : Japhet KOYAKOSSO-ESSO et Ismael KABA N'FALLAH

Application Java (Swing) pour créer des questionnaires, recueillir les réponses
des participants et consulter les résultats. Patrons imposés : **MVC** et **Composite**.

## Arborescence

```
AppQuestionnaire/
├── pom.xml                      Build Maven (Java 17, JUnit 5)
├── conception/                  Diagrammes UML (sources PlantUML .puml + images)
│   ├── 1-cas-utilisation/       Cas d'utilisation + scénarios textuels
│   ├── 2-sequences/             Diagrammes de séquences des scénarios
│   ├── paquetages/              Diagramme de paquetages
│   ├── 3-classes/               Diagramme de classes
│   ├── 4-etats-transitions/     Ex. cycle de vie d'un questionnaire
│   ├── 5-activites/             Ex. remplir et soumettre un questionnaire
│   └── export/                  PNG, XMI et PDF à déposer sur Iris
├── doc/demarche.md              Document de démarche à rendre
├── tests-manuels/               Jeux de tests manuels (scénarios de démo)
└── src/
    ├── main/java/fr/ut2j/questionnaire/
    │   ├── Main.java
    │   ├── modele/              M de MVC
    │   │   ├── questionnaire/   Composite : ElementQuestionnaire, Section, Question...
    │   │   ├── reponse/         Reponse, Soumission, validation
    │   │   ├── resultat/        Statistiques par question
    │   │   └── utilisateur/     Enqueteur, Participant
    │   ├── vue/                 V de MVC (Swing)
    │   ├── controleur/          C de MVC
    │   └── stockage/            Dépôt des questionnaires et soumissions
    └── test/java/fr/ut2j/questionnaire/   Tests JUnit 5
```

## Patron Composite

- `ElementQuestionnaire` : composant abstrait
- `Section` : composite (contient sections et questions, ordonnées)
- `Question` : feuille, spécialisée en `QuestionChoixUnique`, `QuestionChoixMultiple`, `QuestionOuverte`

## Compiler et lancer

```
mvn compile        # compilation
mvn test           # tests JUnit
mvn exec:java -Dexec.mainClass=fr.ut2j.questionnaire.Main   # (après ajout du plugin exec)
```

Sous Eclipse/IntelliJ : *Import > Existing Maven Project*.

> Les classes sont encore des squelettes vides. Le diagramme de classes est fait
> (conception/3-classes/), on les remplira à l'étape 5 en suivant ce diagramme.
