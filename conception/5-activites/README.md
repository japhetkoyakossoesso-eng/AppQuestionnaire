# Étape 4 (deuxième partie) : diagrammes d'activités

Chaque diagramme a son `.puml` et son `.png` (générés avec `plantuml -charset UTF-8 *.puml` dans ce dossier). Les copies à rendre sont dans `conception/export/`.

| Fichier | Ce qu'il montre | Cas et scénarios |
|---|---|---|
| `activite-0-mener-enquete` | la vue d'ensemble : toute la vie d'une enquête, de la création à la clôture | tous |
| `activite-1-creer-ouvrir` | créer un questionnaire, le construire, puis l'ouvrir | UC1 à UC7, S1 et S5 |
| `activite-2-remplir-soumettre` | un participant remplit puis soumet un questionnaire | UC13 à UC17, S2 et S3 |
| `activite-3-verifier-soumission` | le détail de la vérification, c'est-à-dire l'opération `Soumission.valider()` | UC17, S3 |
| `activite-4-resultats-cloture` | consulter les résultats puis clôturer | UC8 à UC12, S4 |

## Pourquoi des diagrammes d'activités

Le sujet demande ces diagrammes « pour simuler le comportement dynamique du système ». Les diagrammes de séquences de l'étape 2 montraient les messages entre objets pour un scénario précis, un seul chemin à la fois. Ici, on voit **tous les chemins possibles** sur le même dessin : les choix, les boucles, les erreurs et ce qui peut se faire en parallèle. C'est ce qui nous manquait pour écrire les `if` et les boucles du code.

Nous avons commencé par une vue d'ensemble (activité 0) pour voir comment les cas d'utilisation s'enchaînent dans le temps. Chacune de ses actions renvoie ensuite à une activité plus détaillée.

## La notation qu'on a suivie

Nous avons repris la partie 3-3 du cours UML (S. Ebersold, diapos 167 à 178) :
- une **action** est un rectangle aux coins arrondis, nommé par un verbe ;
- le rond noir est le **début**, le rond noir entouré la **fin** de l'activité ;
- le **losange** sert à la fois de décision (une entrée, plusieurs sorties avec des **gardes** entre crochets, comme `[trop chaud]` dans l'exemple du cours) et de fusion (plusieurs entrées, une sortie) ;
- la **barre épaisse** est une synchronisation : elle sépare le flot en plusieurs actions faites en parallèle, puis les rassemble ;
- les **couloirs** (partitions) montrent qui fait l'action, comme l'exemple Enseignant / Étudiant / Jury du cours ;
- un **nœud d'objet** est un rectangle à coins droits avec le nom de l'objet et son état entre crochets, comme `Commande [passée]` dans le cours. Nous l'utilisons pour montrer quand le questionnaire ou la soumission change d'état, ce qui fait le lien avec les diagrammes d'états-transitions.

## 1. La vue d'ensemble (`activite-0-mener-enquete`)

Trois couloirs : l'enquêteur, l'application et le participant. L'enquêteur crée et construit son questionnaire, puis l'ouvre. À partir de là, deux choses se passent **en même temps** : des participants répondent, et l'enquêteur peut déjà regarder les résultats provisoires. C'est pour ça que nous avons mis une barre de synchronisation. Quand l'enquêteur clôture, les deux branches se rejoignent, et il ne reste plus qu'à consulter les résultats définitifs. Les nœuds d'objets suivent l'état du questionnaire : en construction, ouvert, clôturé, comme dans `etats-1-questionnaire`.

## 2. Créer et ouvrir (`activite-1-creer-ouvrir`)

On y retrouve S1 et S5. Le titre est redemandé tant qu'il est vide. Ensuite, une grande boucle représente l'édition : l'enquêteur ajoute une question (avec les propositions si c'est une question à choix, et une erreur si l'intitulé est vide ou s'il y a moins de deux propositions) ou fait une autre modification (ajouter une section, monter, descendre, supprimer). Quand il a fini, il ouvre le questionnaire. L'application compte les questions en parcourant l'arbre (le Composite) : s'il n'y en a aucune (S5), elle refuse et le questionnaire reste en construction.

## 3. Remplir et soumettre (`activite-2-remplir-soumettre`)

On y retrouve S2 et S3. Il y a deux boucles l'une dans l'autre. La boucle intérieure, c'est la saisie : le participant répond, l'application range les réponses, et il peut changer de section autant qu'il veut. La boucle extérieure, c'est la soumission : si une réponse est invalide (S3), on revient à la saisie sur la section de la question fautive. Avant la vérification, l'application regarde aussi si le questionnaire n'a pas été clôturé entre-temps. Quand tout est bon (S2), la soumission est enregistrée.

## 4. Vérifier une soumission (`activite-3-verifier-soumission`)

Ce diagramme détaille une seule opération, `Soumission.valider()`. Ici les couloirs ne sont pas des acteurs mais des objets (`s: Soumission` et `q: Question`), pour montrer que chaque question vérifie elle-même sa réponse, comme dans la séquence `sd-3-soumettre`. La boucle parcourt les questions dans l'ordre. Une question obligatoire sans réponse, ou une question à choix unique avec plusieurs propositions cochées, lève une `ReponseInvalideException` et la vérification s'arrête tout de suite. C'est presque du pseudo-code : il nous servira directement pour écrire `valider()` et les méthodes `verifier()`.

## 5. Résultats et clôture (`activite-4-resultats-cloture`)

On y retrouve S4. Les résultats ne sont consultables que si le questionnaire est ouvert ou clôturé. L'application récupère les soumissions, puis fait deux calculs indépendants, que nous avons mis en parallèle : compter les réponses (UC10) et calculer le résultat de chaque question. L'enquêteur choisit ensuite les questions une par une : nombre de sélections par proposition pour une question à choix (UC11), liste des textes pour une question ouverte (UC12). À la fin, s'il le veut et si le questionnaire est ouvert, il peut le clôturer après une confirmation (UC8).

## Les choix dont on n'est pas sûrs

1. Dans l'activité 4, les deux calculs en parallèle ne seront pas faits dans deux threads dans notre code Java. La barre veut juste dire que l'ordre n'a pas d'importance entre les deux.
2. Dans l'activité 2, le participant peut fermer la fenêtre à n'importe quel moment. UML a une notation pour ça (une région interruptible), mais PlantUML ne sait pas la dessiner, donc nous l'avons écrit dans une note.
3. Le XMI est généré à partir des `.puml` par un petit script. Il contient les actions, les décisions, les gardes, les couloirs et les flots (flot d'objet quand une flèche touche un nœud d'objet), mais pas la mise en page.
