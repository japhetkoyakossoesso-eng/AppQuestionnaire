# Tests manuels de l'interface Swing

Les tests JUnit vérifient le modèle et les contrôleurs, mais pas les fenêtres. Pour l'interface, nous avons fait des tests à la main en rejouant nos scénarios des cas d'utilisation (S1 à S5), plus quelques cas d'erreur. Pour chaque test, on note ce qu'on attend, ce qu'on a vraiment obtenu, et on garde une capture d'écran dans ce dossier.

## Lancer l'application

- Dans VS Code : ouvrir `src/main/java/fr/ut2j/questionnaire/Main.java` et cliquer sur « Run » au-dessus de `main`.
- Ou dans un terminal, à la racine du projet : `mvn compile` puis `java -cp target/classes fr.ut2j.questionnaire.Main`.

Attention, tout est gardé en mémoire : si on ferme la fenêtre, on perd les questionnaires. Pour passer d'enquêteur à participant sans relancer, on utilise le bouton « Changer de profil » en haut à droite (ou le menu Fichier).

## Les tests

| N° | Scénario | Ce qu'on fait | Ce qu'on attend | Obtenu | Capture |
|---|---|---|---|---|---|
| T1 | S1 | Profil enquêteur, nom « Durand ». « Nouveau questionnaire » : titre « Satisfaction BU ». | Le questionnaire apparaît à gauche, « (en construction) », et l'arbre montre la racine. | OK | `T1-creation.png` |
| T2 | S1 | Ajouter Q1 « Quels espaces utilisez-vous ? » (choix multiple, obligatoire, 2 propositions), puis une section « Horaires ». En sélectionnant « Horaires », ajouter Q2 (choix unique, obligatoire, Oui / Non / Sans avis) et Q3 « Vos suggestions » (ouverte, facultative). | L'arbre affiche les 3 questions au bon endroit, avec leur type et une * pour les obligatoires. | OK | `T2-arbre.png` |
| T3 | UC5, UC6 | Sélectionner Q3, cliquer « Monter », puis « Descendre ». Ajouter une question pour rien et la supprimer. | Q3 change de place puis revient. La question supprimée disparaît, après une confirmation. | OK | `T3-monter.png` |
| T4 | UC4 erreur | Ajouter une question à choix avec une seule proposition, puis une question sans intitulé. | Un message « Question incomplète… » s'affiche et rien n'est ajouté. | OK | `T4-incomplete.png` |
| T5 | S5 | Créer un questionnaire « Test » sans question et cliquer « Ouvrir aux participants ». | Message « Le questionnaire est vide », il reste en construction. | OK | `T5-vide.png` |
| T6 | S1, UC7 | Revenir sur « Satisfaction BU » et cliquer « Ouvrir aux participants ». | Il passe « (ouvert) » et tous les boutons d'édition se grisent. | OK | `T6-ouvert.png` |
| T7 | S2 | Changer de profil : participant « Léa ». Choisir « Satisfaction BU », cocher les deux espaces, « Section suivante », cocher « Oui », écrire une suggestion, « Envoyer mes réponses ». | Page 1 sur 2, puis 2 sur 2. Message « Merci ! », l'écran se vide. | OK | `T7-lea.png` |
| T8 | S3 | Participant « Tom » : cocher seulement « Salles de travail » et envoyer tout de suite. | Message d'erreur sur Q2, et l'application revient d'elle-même sur la page « Horaires ». Après avoir coché « Non », l'envoi marche. | OK | `T8-tom-erreur.png` |
| T9 | S3 bis | Pendant le remplissage, aller page 2 puis revenir page 1. | Ce qui était déjà coché est toujours coché. | OK | `T9-retour.png` |
| T10 | S4 | Profil enquêteur « Durand », onglet « Résultats », choisir « Satisfaction BU » puis Q2. | « 2 réponses reçues ». Détail de Q2 : Oui 1, Non 1, Sans avis 0. Q3 affiche le texte de Léa. | OK | `T10-resultats.png` |
| T11 | UC8 | Toujours dans les résultats, « Clôturer le questionnaire ». | Après confirmation, il passe « (clôturé) », le bouton se grise et les résultats restent affichés. | OK | `T11-cloture.png` |
| T12 | UC13 | Profil participant. | « Satisfaction BU » n'est plus dans la liste des questionnaires ouverts. | OK | `T12-plus-ouvert.png` |

## Bilan

Nous avons passé les 12 tests deux fois : une première fois, puis une deuxième après avoir repris l'apparence des fenêtres. Les 12 ont donné le résultat attendu. Les captures sont celles du deuxième passage. T9 se fait pendant le remplissage de Léa, donc avant la fin de T7.

Le premier passage nous a quand même servi. Après chaque ajout, la sélection dans l'arbre était perdue et il fallait recliquer sur « Horaires » : maintenant elle est gardée. En reprenant les fenêtres, nous avons aussi corrigé deux défauts que ces tests ne montraient pas :

- si un participant changeait de profil sans envoyer, le suivant voyait ses réponses à l'écran ;
- quand un enquêteur revenait sur son profil, il ne pouvait pas toujours rouvrir le dernier questionnaire affiché.
