# AppQuestionnaire — Projet COO 2026 (L3 MIASHS info, UT2J)

Groupe 9 : Japhet KOYAKOSSO-ESSO, Kaba Ismael N'FALLAH, YASSIR MAHAMAT NOUR et AHMAT Mahamat Ali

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
├── doc/demarche.md              Document de démarche (demarche.pdf : version à rendre, avec les diagrammes)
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

## Lien entre le code et les diagrammes

| Diagramme | Où le retrouver dans le code |
|---|---|
| Cas d'utilisation | Les commentaires des contrôleurs citent le cas traité (UC1, UC7...) |
| SD 1 ajouter une question | `ControleurEdition.ajouterQuestion()` |
| SD 2 ouvrir | `ControleurEdition.ouvrirQuestionnaire()`, `Section.compterQuestions()` |
| SD 3 soumettre | `ControleurRemplissage.soumettre()`, `Soumission.valider()` |
| SD 4 résultats | `ControleurResultats.consulterResultats()`, `ResultatsQuestionnaire` |
| Classes | Une classe Java par classe du diagramme, dans le paquetage du même nom |
| États du questionnaire | `EtatQuestionnaire`, `Questionnaire.ouvrir()` et `cloturer()` |
| Activité « vérifier une soumission » | `Soumission.valider()` et les méthodes `verifier()` des questions |

Quelques petites opérations (accesseurs, `toString()`) et la classe `Style`, qui ne sert
qu'à l'apparence des fenêtres, ne sont pas sur les diagrammes pour qu'ils restent lisibles.

## Compiler et lancer

```
mvn compile        # compilation
mvn test           # tests JUnit
java -cp target/classes fr.ut2j.questionnaire.Main   # lancer l'application (après mvn compile)
```

Sous Eclipse/IntelliJ : *Import > Existing Maven Project*.

L'application est terminée : 74 tests JUnit et 12 tests manuels (voir `tests-manuels/README.md`).
Les données sont gardées en mémoire, elles sont perdues quand on ferme la fenêtre.
