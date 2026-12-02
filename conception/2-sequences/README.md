# Étape 2 : diagrammes de séquences

Dans ce dossier, chaque diagramme a son fichier `.puml` (celui qu'on modifie) et l'image `.png` générée. On génère les images comme à l'étape 1 : `plantuml -charset UTF-8 *.puml` dans ce dossier, ou avec le site de PlantUML.

Nous avons suivi la notation de la partie 3-4 du cours (exemple « Acheter » du Monopoly) : chaque diagramme est dans un cadre « interaction Nom », les objets s'écrivent « nom: Classe » (ou « : Classe » s'ils n'ont pas besoin de nom), les messages sont numérotés « 1 : … » dans l'ordre, et une valeur retournée s'écrit directement dans le message (« n = compterQuestions() ») au lieu d'une flèche de retour. Les conditions sont dans des fragments (opt, alt, loop), comme le « OPT j.cash>=pr » du cours.

Nous avons fait les diagrammes en deux temps.

## 1. Les séquences système (DSS)

Ici, l'application est une seule boîte noire (`:Application`). On ne montre que ce que l'acteur envoie et ce que l'application lui répond. Ça nous a permis de lister les opérations que l'interface devra proposer, sans encore penser aux classes.

| Fichier | Cas d'utilisation | Scénarios |
|---|---|---|
| `dss-1-creer-ouvrir-questionnaire` | UC1 à UC7 | S1, S5 |
| `dss-2-remplir-soumettre` | UC13 à UC17 | S2, S3 |
| `dss-3-resultats-cloture` | UC8 à UC12 | S4 |

Plutôt que de faire un diagramme par scénario, nous avons regroupé les scénarios qui suivent le même chemin et nous avons montré les différences avec des fragments : `alt` pour les cas différents (ouverture acceptée en S1 ou refusée en S5, soumission acceptée en S2 ou refusée en S3), `loop` pour ce qui se répète (ajouter des éléments, répondre aux questions) et `opt` pour ce qui est facultatif (changer de section, clôturer).

## 2. Les séquences détaillées (SD)

Ensuite nous avons ouvert la boîte noire. On y voit les objets de notre découpage MVC : la vue reçoit le clic, elle appelle le contrôleur, et le contrôleur travaille sur les objets du modèle et sur le dépôt. Les noms des objets reprennent les classes déjà créées dans `src/`, et les valeurs viennent du questionnaire d'exemple « Satisfaction BU ».

| Fichier | Ce qu'il montre | Scénarios |
|---|---|---|
| `sd-1-ajouter-question` | création de Q2 (choix unique) et de ses propositions, puis ajout dans la sous-section « Horaires » | S1 |
| `sd-2-ouvrir-questionnaire` | comptage des questions avant l'ouverture, en parcourant l'arbre (patron Composite) | S1, S5 |
| `sd-3-soumettre` | réponses gardées dans une `Soumission`, vérification question par question, refus avec `ReponseInvalideException` | S2, S3 |
| `sd-4-consulter-resultats` | calcul des résultats à partir des soumissions enregistrées | S4 |

Nous n'avons pas détaillé les cas très simples (monter un élément, clôturer) : ils suivent le même chemin vue → contrôleur → modèle que SD 1 et SD 2.

## Nos choix

- **Les opérations des DSS deviennent celles des contrôleurs.** Une action de l'acteur dans une séquence système (`choisirQuestionnaire`, `consulterResultats`, `voirDetail`…) garde le même nom quand on la retrouve dans le contrôleur des séquences détaillées et du diagramme de classes. Au début on avait changé certains noms en route, on les a harmonisés à la relecture.

- **Le MVC suit le cours de patrons de conception (CM3).** La vue ne fait aucun traitement : elle transmet l'action de l'utilisateur au contrôleur. Le contrôleur demande au modèle de se modifier, puis il dit à la vue de se mettre à jour (`maj(...)`) ou d'afficher une erreur (`afficherErreur(...)`). C'est la même chose que l'exemple `meubleAchete` du cours.
- **Le Composite sert à parcourir l'arbre** (comme `getPrix()` sur les colis dans le CM2). Pour compter les questions (SD 2) ou pour les récupérer dans l'ordre (SD 3), on demande à la section racine, qui transmet à ses éléments. Une question répond pour elle-même, une section transmet à ses enfants. Le questionnaire n'a pas besoin de savoir combien il y a de niveaux de sous-sections.
- **Chaque question vérifie sa propre réponse** (`verifier`). Une question obligatoire refuse une réponse vide, une question à choix unique refuse plusieurs propositions. La soumission n'a qu'à faire la boucle. Dès qu'une réponse est mauvaise, on sort de la boucle (fragment `break`) et l'exception remonte jusqu'au contrôleur, qui demande à la vue de revenir à la bonne section et d'afficher l'erreur.
- **La soumission est créée dès que le participant choisit le questionnaire**, et chaque réponse y est ajoutée tout de suite. Changer de section ne fait donc rien perdre. Elle n'est enregistrée dans le dépôt que si elle est valide.
- **Les résultats sont recalculés à chaque consultation** à partir des soumissions. On ne garde pas de compteurs à part, donc ils ne peuvent pas être faux.

## Ce qu'on retient pour le diagramme de classes

Ces diagrammes nous donnent déjà des opérations : `ajouter`, `compterQuestions` et `getQuestions` sur les éléments du questionnaire, `verifier` sur `Question`, `ajouterProposition` sur `QuestionChoix`, `estModifiable`, `estOuvert` et `ouvrir` sur `Questionnaire`, `ajouterReponse` et `valider` sur `Soumission`, `enregistrer`, `enregistrerSoumission` et `getSoumissions` sur `DepotQuestionnaires`, `getNombreReponses` et `getResultat` sur `ResultatsQuestionnaire`, et du côté des vues `maj`, `afficherErreur` et `afficherConfirmation`.
