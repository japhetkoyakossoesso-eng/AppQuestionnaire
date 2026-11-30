# Étape 1 : cas d'utilisation et scénarios

Le diagramme est dans `diagramme-cas-utilisation.puml` (l'image générée est `diagramme-cas-utilisation.png`). Pour la générer, voir le `README.md` de ce dossier.

Pour construire ce diagramme, nous sommes partis des règles vues en cours (S. Ebersold, partie 1) :
- un cas d'utilisation correspond à ce que l'acteur veut faire, et on le nomme avec un verbe à l'infinitif ;
- un cas doit rester simple et clair, et en général il n'a qu'un seul acteur ;
- le lien entre l'acteur et le cas est une flèche qui part de l'acteur qui déclenche le cas ;
- «include» veut dire que la partie est obligatoire : « A inclut B », la flèche va de A vers B ;
- «extend» veut dire que la partie est optionnelle : « B étend A », la flèche va de B vers A. Comme dans l'exemple de la borne bancaire du cours, le cas de base A affiche ses **points d'extension**, et une note sur la flèche donne la **condition** ;
- la généralisation se lit « B est une sorte de A », avec le triangle du côté de A.

Dans le cours, certains schémas écrivent «includes» et «extends» (avec un s), et d'autres «include» et «extend». Nous avons gardé «include» et «extend», qui est l'écriture de la norme UML 2.

## 1. Est-ce qu'on couvre bien tout le sujet ?

Nous avons repris chaque demande du sujet pour vérifier qu'elle correspond à un cas.

| Ce que demande le sujet | Notre cas |
|---|---|
| Créer un questionnaire avec un titre et une description | UC1 |
| L'organiser en sections et sous-sections | UC3 |
| Ajouter des questions | UC4 |
| Choisir l'ordre d'affichage | UC5 |
| Seul l'enquêteur qui a créé le questionnaire peut le modifier | condition de départ de UC2, UC7, UC8 et UC9 |
| Trois types de questions | UC4a, UC4b, UC4c |
| Intitulé, obligatoire ou non, propositions pour les questions à choix | détaillé dans UC4 |
| Vérifier que les réponses respectent les contraintes | UC17 |
| Consulter un questionnaire ouvert aux réponses | UC13 (et UC7 pour l'ouvrir) |
| Remplir les questions | UC14 |
| Naviguer entre les sections | UC15 |
| Soumettre, et enregistrer une soumission valide | UC16 |
| Connaître le nombre de réponses | UC10 |
| Nombre de sélections par proposition | UC11 |
| Réponses aux questions ouvertes | UC12 |

Tout est couvert. Nous avons ajouté deux cas qui ne sont pas dans le sujet : UC6 (supprimer un élément) et UC8 (clôturer un questionnaire). On explique pourquoi plus bas.

## 2. Les acteurs

Nous avons gardé deux acteurs.

**L'enquêteur** prépare l'enquête, la met en ligne, puis regarde les résultats. Il ne peut toucher qu'à ses propres questionnaires. Il intervient dans UC1, UC2, UC7, UC8 et UC9.

**Le participant** (un étudiant ou un membre du personnel) répond aux questionnaires ouverts. Il intervient dans UC13, UC14 et UC16.

Il n'y a pas d'autre système autour (pas d'annuaire de l'université, pas d'envoi de mails), donc pas d'acteur secondaire.

Le sujet ne parle pas de connexion, donc nous n'avons pas mis de cas « S'identifier ». Au lancement, l'utilisateur choisit simplement s'il est enquêteur ou participant, et l'enquêteur tape son nom. Ça suffit pour savoir qui a créé quel questionnaire. Si on nous demande une vraie connexion, il suffira d'ajouter un cas « S'identifier » inclus dans les cas de l'enquêteur.

Nous n'avons pas fait d'acteur « Utilisateur » au-dessus des deux autres, parce que l'enquêteur et le participant n'ont aucun cas en commun. Ça n'aurait rien apporté.

## 3. Les cas d'utilisation

### Ce que fait l'enquêteur

- **UC1 Créer un questionnaire** : il donne un titre et une description. Le questionnaire est vide au départ, et il est « en construction ».
- **UC2 Modifier la structure d'un questionnaire** : il ouvre un de ses questionnaires et le construit. On retrouve ici le patron Composite : un questionnaire contient des sections, qui peuvent contenir des sous-sections et des questions.
  - **UC3 Ajouter une section ou une sous-section** : une sous-section, c'est juste une section ajoutée dans une autre section, donc nous n'en avons fait qu'un seul cas.
  - **UC4 Ajouter une question** : il écrit l'intitulé, dit si la réponse est obligatoire, et choisit où la placer.
    - **UC4a et UC4b**, question à choix unique ou à choix multiple : il doit en plus écrire les propositions.
    - **UC4c**, question ouverte : pas de propositions.
  - **UC5 Ordonner les éléments** : il monte ou descend une section ou une question.
  - **UC6 Supprimer un élément**.
- **UC7 Ouvrir un questionnaire aux réponses** : à partir de là, les participants le voient. Le sujet parle de questionnaire « ouvert aux réponses », donc il fallait bien une action pour l'ouvrir.
- **UC8 Clôturer un questionnaire** : plus personne ne peut y répondre.
- **UC9 Consulter les résultats** :
  - **UC10** voir le nombre de réponses reçues ;
  - **UC11** voir combien de fois chaque proposition a été choisie ;
  - **UC12** lire les réponses écrites aux questions ouvertes.

### Ce que fait le participant

- **UC13 Consulter les questionnaires ouverts** : il voit la liste des questionnaires auxquels on peut répondre.
- **UC14 Remplir un questionnaire** : il répond aux questions.
  - **UC15 Naviguer entre les sections** : il passe d'une section à l'autre sans perdre ses réponses.
- **UC16 Soumettre ses réponses** : il envoie le questionnaire.
  - **UC17 Vérifier les réponses** : l'application contrôle que tout est correct avant d'enregistrer.

## 4. Pourquoi ces relations

**UC3, UC4, UC5 et UC6 étendent UC2 («extend»).** Quand l'enquêteur modifie son questionnaire, il peut ajouter une section, ou pas. Rien n'est obligatoire, ça dépend de ce qu'il veut faire. C'est donc optionnel.

**UC4a, UC4b et UC4c sont des sortes de UC4 (généralisation).** Ajouter une question à choix unique, c'est ajouter une question, avec une étape en plus pour les propositions. Ça prépare l'héritage qu'on aura dans le diagramme de classes (Question, puis QuestionChoixUnique, etc.).

**UC9 inclut UC10 («include»).** Le sujet demande de connaître le nombre de réponses. Nous l'affichons à chaque fois qu'on consulte les résultats, donc c'est obligatoire.

**UC11 et UC12 étendent UC9 («extend»).** L'enquêteur ne regarde le détail d'une question que s'il clique dessus.

**UC14 inclut UC13 («include»).** On ne peut pas remplir un questionnaire sans l'avoir choisi dans la liste avant.

**UC15 étend UC14 («extend»).** On ne navigue que s'il y a plusieurs sections et que le participant le veut.

**UC16 inclut UC17 («include»).** Le sujet dit qu'on ne peut pas valider si une question obligatoire est vide. La vérification a donc lieu à chaque soumission.

**Points d'extension et conditions.** Comme dans le cours, chaque cas qui est étendu affiche son point d'extension :
- UC2 a le point « modification » (après l'affichage de l'arbre). UC3 à UC6 s'y branchent selon ce que choisit l'enquêteur.
- UC9 a le point « détail_question » (après l'affichage du nombre de réponses). UC11 s'y branche si l'enquêteur choisit une question à choix, et UC12 si c'est une question ouverte.
- UC14 a le point « changement_section » (pendant la saisie). UC15 s'y branche si le questionnaire a plusieurs sections.

Pour ne pas se tromper de sens : «include» part du cas qui inclut, «extend» part du cas optionnel, et la généralisation part du cas le plus précis.

## 5. Les choix dont on n'est pas sûrs

1. **UC17 Vérifier les réponses** est fait par l'application, pas par le participant. Normalement un cas correspond à un but de l'acteur. Nous l'avons quand même gardé parce que le sujet insiste beaucoup sur cette vérification et qu'on en aura besoin dans le diagramme de séquences. On pourrait aussi l'enlever et en parler seulement dans la description de UC16.
2. **Remplir et soumettre sont deux cas séparés.** Le participant peut commencer à remplir puis abandonner sans rien envoyer. Soumettre est donc une action à part. L'autre solution serait de dire que UC14 inclut UC16.
3. **Nous avons utilisé «extend» pour UC3 à UC6.** On aurait aussi pu relier directement l'enquêteur à « Ajouter une section », « Ajouter une question », etc., sans passer par UC2. Les deux se défendent.
4. **UC6 et UC8 ne sont pas demandés.** Supprimer sert à corriger une erreur, et clôturer permet de figer les résultats. En plus, clôturer nous donne un troisième état pour le diagramme d'états-transitions. On peut les retirer sans rien casser.
5. **Modifier une question déjà créée** n'est pas dans le diagramme, parce que le sujet ne le demande pas. Si on l'ajoute, ce sera un «extend» de UC2.
6. Certaines règles viennent de nous et pas du sujet : le titre ne peut pas être vide, une question à choix a au moins deux propositions, et on ne peut pas ouvrir un questionnaire sans question.

## 6. Descriptions des cas (scénarios primaires)

Le cours dit qu'il faut décrire pour chaque cas son **début** (l'événement qui le déclenche), sa **fin** (l'événement qui l'arrête) et les **interactions** entre l'acteur et le système, en montrant bien ce qui se passe dans le système et ce qui se passe en dehors. Nous avons donc écrit chaque étape en disant qui agit : l'acteur (en dehors du système) ou le système. Le déroulement normal et les autres cas forment les scénarios primaires. Les scénarios secondaires, des exemples concrets, sont dans la partie 7.

### UC1 Créer un questionnaire
- **Acteur** : l'enquêteur.
- **Début** : l'enquêteur clique sur « Nouveau questionnaire ».
- **Déroulement normal** :
  1. Système : affiche un formulaire avec le titre et la description.
  2. Enquêteur : remplit les deux champs et valide.
  3. Système : crée le questionnaire vide, en construction, au nom de l'enquêteur.
  4. Système : ouvre l'édition du questionnaire (UC2).
- **Autres cas** : si le titre est vide, le système affiche une erreur et redemande. Si l'enquêteur annule, rien n'est créé.
- **Fin** : le questionnaire est créé, ou l'enquêteur annule.
- **Résultat** : un nouveau questionnaire vide appartient à l'enquêteur.

### UC2 Modifier la structure d'un questionnaire (avec UC3 à UC6)
- **Acteur** : l'enquêteur.
- **Avant** : le questionnaire est à lui et il est encore en construction.
- **Début** : l'enquêteur ouvre un de ses questionnaires, ou il arrive ici juste après UC1.
- **Déroulement normal** :
  1. Système : affiche le questionnaire sous forme d'arbre (sections, sous-sections et questions, dans l'ordre). C'est le point d'extension « modification ».
  2. Enquêteur : fait autant d'actions qu'il veut, chacune est un cas qui étend UC2 :
     - ajouter une section ou une sous-section (UC3) : il choisit où et tape un titre ;
     - ajouter une question (UC4) : il choisit une section et le type de question, tape l'intitulé et coche « obligatoire » si besoin. Pour une question à choix (UC4a, UC4b), il tape aussi les propositions ;
     - monter ou descendre un élément (UC5) ;
     - supprimer un élément (UC6).
  3. Système : ajoute l'élément en dernière position (ou le déplace, ou le supprime) et met l'arbre à jour.
  4. Enquêteur : clique sur « Terminer ».
  5. Système : enregistre le questionnaire.
- **Autres cas** :
  - une question à choix avec moins de deux propositions est refusée ;
  - un intitulé vide est refusé ;
  - si on supprime une section qui n'est pas vide, le système demande confirmation, puis supprime aussi tout ce qu'elle contient ;
  - monter le premier élément (ou descendre le dernier) ne fait rien.
- **Erreur** : si le questionnaire est déjà ouvert ou clôturé, on ne peut plus le modifier. Sinon, les réponses déjà reçues ne correspondraient plus aux questions.
- **Fin** : l'enquêteur clique sur « Terminer ».
- **Résultat** : la nouvelle structure est enregistrée.

### UC7 Ouvrir un questionnaire aux réponses
- **Acteur** : l'enquêteur. **Avant** : le questionnaire est à lui et il est en construction.
- **Début** : l'enquêteur clique sur « Ouvrir aux réponses ».
- **Déroulement normal** :
  1. Système : vérifie qu'il y a au moins une question.
  2. Système : passe le questionnaire à « ouvert » et l'ajoute à la liste des participants.
- **Autre cas** : s'il n'y a aucune question, le système refuse et affiche un message.
- **Fin** : le système confirme l'ouverture (ou le refus).
- **Résultat** : le questionnaire est ouvert et ne peut plus être modifié.

### UC8 Clôturer un questionnaire
- **Acteur** : l'enquêteur. **Avant** : le questionnaire est à lui et il est ouvert.
- **Début** : l'enquêteur clique sur « Clôturer ».
- **Déroulement normal** :
  1. Système : demande confirmation.
  2. Enquêteur : confirme.
  3. Système : passe le questionnaire à « clôturé » et le retire de la liste des participants.
- **Autre cas** : l'enquêteur annule, rien ne change.
- **Fin** : l'enquêteur confirme ou annule.
- **Résultat** : on ne peut plus y répondre, mais les résultats restent consultables.

### UC14 et UC16 Remplir puis soumettre un questionnaire (avec UC13, UC15, UC17)
- **Acteur** : le participant.
- **Avant** : le questionnaire est ouvert.
- **Début** : le participant choisit un questionnaire dans la liste des questionnaires ouverts (UC13).
- **Déroulement normal** :
  1. Système : affiche le titre, la description et la première section, en signalant les questions obligatoires.
  2. Participant : répond. Il coche une proposition (choix unique), une ou plusieurs (choix multiple), ou il écrit un texte (question ouverte). C'est le point d'extension « changement_section ».
  3. Participant : passe à la section suivante ou précédente (UC15, seulement s'il y a plusieurs sections). Système : affiche l'autre section et garde les réponses.
  4. Participant : clique sur « Soumettre » (UC16).
  5. Système : vérifie les réponses (UC17). Toutes les questions obligatoires doivent avoir une réponse, et une question à choix unique ne doit pas avoir plus d'une proposition cochée.
  6. Système : enregistre la soumission et affiche une confirmation.
- **Autres cas** :
  - si une question obligatoire est vide, le système refuse la soumission. Il revient à la bonne section, montre la question, et on reprend à l'étape 2 ;
  - si le participant ferme le questionnaire sans soumettre, rien n'est enregistré.
- **Erreur** : si le questionnaire a été clôturé pendant que le participant répondait, la soumission est refusée.
- **Fin** : le système confirme l'enregistrement, ou le participant abandonne.
- **Résultat** : la soumission est enregistrée et le nombre de réponses augmente de 1.

### UC9 Consulter les résultats (avec UC10 à UC12)
- **Acteur** : l'enquêteur. **Avant** : le questionnaire est à lui, et il est ouvert ou clôturé.
- **Début** : l'enquêteur choisit un de ses questionnaires et clique sur « Résultats ».
- **Déroulement normal** :
  1. Système : affiche le nombre de réponses reçues (UC10) et la liste des questions. C'est le point d'extension « détail_question ».
  2. Enquêteur : sélectionne une question.
  3. Système : pour une question à choix, affiche combien de fois chaque proposition a été cochée (UC11). Pour une question ouverte, affiche toutes les réponses écrites (UC12).
- **Autre cas** : s'il n'y a encore aucune réponse, le système affiche « 0 réponse » et des compteurs à zéro.
- **Fin** : l'enquêteur ferme l'écran des résultats.

## 7. Scénarios secondaires (exemples concrets)

Le cours dit qu'un scénario est une instance d'un cas d'utilisation : une suite d'événements précise, décrite en langage naturel. Pour les écrire, nous avons pris un questionnaire d'exemple, « Satisfaction BU ». Il utilise les trois types de questions et une sous-section :

```
Satisfaction BU
├── Section « Accueil »
│   ├── Q1 « Quels services utilisez-vous ? »          choix multiple, facultative : Prêt / Salles de travail / Ordinateurs
│   └── Sous-section « Horaires »
│       └── Q2 « Êtes-vous satisfait des horaires ? »  choix unique, obligatoire : Oui / Non / Sans avis
└── Section « Remarques »
    └── Q3 « Suggestions »                             ouverte, facultative
```

Nous réutiliserons ces scénarios pour les diagrammes de séquences.

**S1 : création du questionnaire** (UC1, UC2, UC3, UC4, UC5, UC7).
Mme Durand crée « Satisfaction BU », avec la description « Avis sur la bibliothèque ». Elle ajoute la section « Accueil », puis la sous-section « Horaires » dedans, et met Q2 dans « Horaires ». Ensuite elle ajoute Q1 dans « Accueil ». Q1 se retrouve après « Horaires », alors elle la remonte en premier. Elle ajoute la section « Remarques » avec Q3, puis elle ouvre le questionnaire.

**S2 : une soumission qui marche** (UC13 à UC17).
Léa choisit « Satisfaction BU ». Dans « Accueil », elle coche « Prêt » et « Ordinateurs » et répond « Oui » à Q2. Elle passe à « Remarques », écrit « Ouvrir le dimanche » et soumet. Tout est bon : sa réponse est enregistrée, et le questionnaire a maintenant 1 réponse.

**S3 : une soumission refusée, puis corrigée** (UC16, UC17).
Tom choisit « Satisfaction BU », coche « Salles de travail », puis passe à « Remarques » sans répondre à Q2. Il soumet. L'application refuse, le ramène à « Accueil » et lui montre que Q2 est obligatoire. Tom répond « Non » et soumet à nouveau : c'est enregistré, et le questionnaire a 2 réponses.

**S4 : consultation des résultats** (UC9 à UC12).
Mme Durand regarde les résultats. Il y a 2 réponses. Pour Q1 : Prêt 1, Salles de travail 1, Ordinateurs 1. Pour Q2 : Oui 1, Non 1, Sans avis 0. Pour Q3 : « Ouvrir le dimanche ».

**S5 : une ouverture refusée** (UC7).
M. Martin crée un questionnaire « Test », n'y met aucune question et essaie de l'ouvrir. L'application refuse, parce que le questionnaire est vide.
