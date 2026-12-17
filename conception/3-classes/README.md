# Étape 3 : diagramme de classes

Comme pour les étapes d'avant, chaque diagramme a son fichier `.puml` (celui qu'on modifie) et l'image `.png` générée. Pour régénérer les images : `plantuml -charset UTF-8 *.puml` dans ce dossier. Les copies à rendre sont dans `conception/export/` : les PNG, et aussi un fichier `.xmi` par diagramme (le sujet demande les diagrammes au format xmi). Pour le diagramme de classes, l'export XMI de PlantUML marche bien (`plantuml -txmi:star fichier.puml`), contrairement aux cas d'utilisation.

Le diagramme complet était trop gros pour être lisible sur une seule image. Nous l'avons donc découpé par paquetage, en suivant le diagramme de paquetages de l'étape 2, avec une vue d'ensemble au début.

| Fichier | Ce qu'il montre |
|---|---|
| `classes-0-vue-ensemble` | toutes les classes, sans attributs ni opérations, avec tous les liens. C'est la carte pour se repérer. |
| `classes-1-questionnaire` | le questionnaire et son arbre de sections et de questions (patron Composite), plus les utilisateurs |
| `classes-2-reponses` | la soumission d'un participant et ses réponses |
| `classes-3-resultats` | les résultats calculés pour l'enquêteur |
| `classes-4-mvc` | les vues Swing et les contrôleurs (patron MVC) |
| `classes-5-stockage` | ce que chaque contrôleur garde (dépôt, questionnaire en cours…) et le dépôt |

Dans les diagrammes 2 à 5, quand on a besoin d'une classe d'un autre paquetage, on la montre en petit, sans détail, avec son paquetage devant (par exemple `modele.questionnaire::Question`). Son détail est dans son propre diagramme.

## La notation qu'on a suivie

Nous avons repris la partie 1-2 du cours UML (S. Ebersold, diapos 61 à 86) :
- une classe a trois cases : le nom, les attributs, les opérations ;
- un attribut s'écrit `nom : Type = valeur initiale`, une opération `nom(argument : Type) : TypeRetourné` ;
- la visibilité : `+` public, `-` privé, `#` protégé. Un élément souligné est « de classe » (`static` en Java), comme `main` ;
- une classe ou une opération **abstraite** est écrite en *italique* ;
- un attribut dérivé commence par `/` (par exemple `/nombreReponses`) ;
- une association peut avoir à chaque bout un **nom de rôle** et une **multiplicité** (`1`, `0..1`, `0..*`, `2..*`). Comme le conseille le cours, nous avons nommé les rôles plutôt que les associations ;
- une flèche au bout d'une association veut dire qu'on peut « naviguer » dans ce sens : l'objet de départ garde une référence vers celui d'arrivée ;
- le **losange plein** est une composition (la partie n'existe pas sans le tout), le **losange vide** une agrégation ;
- le **triangle vide** est la généralisation (l'héritage) ;
- la contrainte `{ordonnée}` sur un rôle veut dire que l'ordre compte (diapo 77) ;
- une flèche en **pointillés** est une dépendance : une classe en utilise une autre sans garder de lien (en paramètre, ou en la créant).

Les types sont ceux de Java (`String`, `int`, `boolean`, `List<…>`), parce que le diagramme doit nous servir directement pour écrire le code. Nous n'avons pas mis les getters évidents partout : seulement ceux qui sont utilisés dans les séquences ou dont on aura besoin dans les vues.

## 1. Le questionnaire et le patron Composite (`classes-1-questionnaire`)

C'est le cœur du projet. On a repris exactement la structure du cours de patrons (CM2, exemple des colis) :

| Dans le cours | Chez nous | Rôle |
|---|---|---|
| `Composant` | `ElementQuestionnaire` (abstraite) | ce que tous les éléments savent faire |
| `Contenant` (Colis) | `Section` | contient d'autres éléments, sections ou questions |
| `Feuille` (Objet) | `Question` | un élément qui ne contient rien |
| `getPrix()` | `compterQuestions()`, `getQuestions()` | les opérations qu'on fait sur tout l'arbre |
| `add`, `remove` | `ajouter`, `supprimer` (et `monter`, `descendre`) | gérer les enfants |

Dans le cours, le composant est une interface. Nous avons pris une **classe abstraite** à la place, parce qu'on voulait y mettre du code commun : le lien vers la section parente (`getParent()`). Sur le diagramme, ça se voit avec deux liens entre `Section` et `ElementQuestionnaire` :
- le triangle : une section **est un** élément (elle peut donc être rangée dans une autre section, c'est ce qui donne les sous-sections) ;
- le losange plein : une section **contient** de 0 à plusieurs éléments, `{ordonnée}` parce que l'ordre d'affichage compte. De l'autre côté, un élément a 0 ou 1 `parent` : 0 pour la section racine, 1 pour tout le reste.

Comment marche le parcours : quand on demande `compterQuestions()` à une section, elle le demande à chacun de ses éléments et fait la somme. Une question répond 1. Une sous-section refait la même chose avec ses propres éléments. C'est exactement ce qu'on voit dans la séquence SD 2. `getQuestions()` marche pareil mais renvoie la liste des questions dans l'ordre (utilisé par la soumission, SD 3).

**Le questionnaire.** `Questionnaire` n'est pas lui-même un élément de l'arbre : il a un titre, une description, un état, un auteur, et une **section racine** (composition, multiplicité 1). Nous avons fait ce choix pour qu'un questionnaire ne puisse pas être rangé dans une section. Les opérations `compterQuestions()` et `getQuestions()` du questionnaire passent simplement la demande à la racine. Une section est soit la racine d'un questionnaire, soit dans une autre section, jamais les deux : on l'a noté avec la contrainte `{ou-exclusif}` (diapo 78 du cours).

**L'état** est une énumération `EtatQuestionnaire` (`EN_CONSTRUCTION`, `OUVERT`, `CLOTURE`), avec `EN_CONSTRUCTION` comme valeur de départ. `estModifiable()` renvoie vrai seulement en construction, `ouvrir()` et `cloturer()` changent l'état. Le détail des changements d'état sera dans le diagramme d'états-transitions (étape 4).

**Les questions.** On a une hiérarchie d'héritage qui suit le sujet et nos cas UC4a, UC4b et UC4c :
- `Question` (abstraite) : un intitulé et `obligatoire` ;
- `QuestionChoix` (abstraite) : ajoute la liste des propositions. Nous avons mis `2..*` propositions parce qu'une question à choix avec une seule proposition n'a pas de sens. Le cours dit (diapo 74) que les multiplicités sont respectées « sauf pendant la création et la destruction » : pendant qu'on ajoute les propositions une par une (SD 1), il peut y en avoir moins de 2, c'est normal ;
- `QuestionChoixUnique`, `QuestionChoixMultiple` et `QuestionOuverte` : les trois types demandés.

**La vérification des réponses** (`verifier(r : Reponse)`) est une opération redéfinie à chaque niveau, ce qui fait du polymorphisme :
- dans `Question`, elle vérifie qu'une question obligatoire a bien une réponse non vide ;
- dans `QuestionChoix`, en plus, que les propositions cochées appartiennent bien à la question ;
- dans `QuestionChoixUnique`, en plus, qu'il n'y a pas plus d'une proposition cochée ;
- dans `QuestionOuverte`, que la réponse est bien un texte.

Chaque version appelle d'abord celle de sa classe mère. `QuestionChoixMultiple` n'a rien à ajouter, elle garde celle de `QuestionChoix`. Si quelque chose ne va pas, `verifier` lève une `ReponseInvalideException`.

**Les utilisateurs.** `Utilisateur` (abstraite, avec un nom), `Enqueteur` et `Participant`. Un questionnaire connaît son `auteur` (l'enquêteur qui l'a créé), ce qui permet de vérifier que seul lui peut le modifier. Dans l'autre sens, l'enquêteur ne garde pas la liste de ses questionnaires : on la retrouve dans le dépôt.

## 2. Les réponses (`classes-2-reponses`)

- Une `Soumission` correspond à un participant qui remplit un questionnaire. Elle connaît son questionnaire et **contient** ses réponses (composition : si on jette la soumission, ses réponses disparaissent avec). `ajouterReponse(r)` remplace l'ancienne réponse si le participant change d'avis sur la même question, et `getReponse(q)` retrouve la réponse à une question (ou rien).
- `Reponse` est abstraite et connaît sa `question`. Elle a deux sous-classes : `ReponseChoix` (les propositions cochées, 0 ou plus) et `ReponseTexte` (le texte tapé). `estVide()` est abstraite : une réponse à choix est vide si rien n'est coché, une réponse texte si le texte est vide.
- `valider()` fait la boucle de la séquence SD 3 : pour chaque question du questionnaire (dans l'ordre), elle appelle `q.verifier(getReponse(q))`. La première erreur arrête tout.
- `ReponseInvalideException` hérite de `Exception` (exception vérifiée en Java, donc on est obligés de la traiter). Elle garde la question qui pose problème : c'est comme ça que le contrôleur sait à quelle section revenir (avec `getQuestion().getParent()`).

La soumission ne garde **pas** de lien vers le participant : les réponses sont anonymes, ce qui nous paraît normal pour une enquête d'opinion.

## 3. Les résultats (`classes-3-resultats`)

- `ResultatsQuestionnaire` est créé à partir d'un questionnaire et de la liste de ses soumissions (SD 4). `/nombreReponses` est un attribut dérivé : c'est simplement le nombre de soumissions. Il répond au besoin « connaître le nombre de réponses reçues ».
- Il contient un résultat par question, dans l'ordre. Pour que `getResultat(q)` puisse renvoyer l'un ou l'autre type, nous avons ajouté une classe abstraite `ResultatQuestion`, qui n'existait pas dans nos squelettes. Elle a deux sous-classes :
  - `ResultatQuestionChoix` compte, pour chaque proposition, combien de fois elle a été cochée (`compter(r)`, `getNombreSelections(p)`) ;
  - `ResultatQuestionOuverte` garde la liste des textes (`ajouter(r)`, `getTextes()`).
- Rien n'est stocké à l'avance : les résultats sont recalculés à chaque consultation, comme expliqué à l'étape 2.

## 4. Le patron MVC (`classes-4-mvc` et `classes-5-stockage`)

Nous avons suivi l'exemple du cours CM3 (`VueMeuble`, `Controleur`, `ModeleMeubles`) :
- **la vue garde son contrôleur, et le contrôleur garde sa vue**. C'est une association sans flèche (navigable dans les deux sens), avec les rôles `vue` et `controleur`. Dans le cours, `VueMeuble` a un attribut `controleur` et `Controleur` a un attribut `vue`, c'est la même chose ;
- les **opérations privées** de la vue (`- cliquerAjouterQuestion()`, `- cliquerSoumettre()`…) correspondent aux clics de l'utilisateur. Comme `boutonAcheterClique` dans le cours, elles ne font qu'appeler le contrôleur ;
- les **opérations publiques** de la vue (`+ maj(…)`, `+ afficherErreur(…)`, `+ afficherConfirmation()`…) sont celles que le contrôleur appelle pour la mettre à jour, comme `maj(meuble)` et `afficherErreur(erreur)` dans le cours ;
- le **contrôleur** reçoit les actions, demande au modèle de se modifier, puis met la vue à jour. Il ne fait pas de calcul lui-même : c'est le modèle qui compte les questions, vérifie les réponses ou calcule les résultats.

Nous avons un trio vue + contrôleur par grande partie de l'application, ce qui suit les trois groupes de cas d'utilisation :
- `VueEditionQuestionnaire` + `ControleurEdition` pour l'enquêteur qui construit son questionnaire (UC1 à UC7) ;
- `VueRemplissage` + `ControleurRemplissage` pour le participant (UC13 à UC17) ;
- `VueResultats` + `ControleurResultats` pour les résultats et la clôture (UC8 à UC12). Nous avons mis la clôture ici parce que, dans la séquence système DSS 3, l'enquêteur clôture depuis l'écran des résultats.

`FenetrePrincipale` (un `JFrame`) contient les trois vues (des `JPanel`) et affiche celle dont on a besoin. Au lancement, elle affiche l'accueil où l'on choisit son profil et tape son nom, puis elle appelle `connecter(nom)` sur le bon contrôleur, qui crée l'`Enqueteur` ou le `Participant`. `Main` crée le dépôt, les trois contrôleurs et la fenêtre, puis relie chaque contrôleur à sa vue avec `setVue`.

`TypeQuestion` est une petite énumération du paquetage `controleur` : c'est ce que la vue envoie quand l'enquêteur choisit le type de question dans une liste. Le contrôleur s'en sert pour savoir quelle classe de question créer. Elle n'était pas dans nos squelettes non plus.

Le diagramme 5 montre ce que chaque contrôleur garde en mémoire pendant qu'il travaille : l'enquêteur connecté et le questionnaire `enEdition` pour `ControleurEdition`, le participant et la soumission `enCours` pour `ControleurRemplissage`, l'enquêteur connecté et les derniers `resultats` calculés pour `ControleurResultats`. Les trois partagent le même `DepotQuestionnaires`, qui garde (agrégation) tous les questionnaires et les soumissions valides. Pour l'instant c'est en mémoire. On a mis une agrégation et pas une composition parce que le dépôt ne fait que ranger des objets créés ailleurs.

## On a vérifié que c'est cohérent avec les séquences

Chaque message des séquences détaillées correspond à une opération du diagramme, dans la bonne classe :

| Séquence | Messages | Où on les retrouve |
|---|---|---|
| SD 1 ajouter question | `ajouterQuestion(...)`, `estModifiable()`, `new`, `ajouterProposition(libelle)`, `ajouter(q2)`, `getRacine()`, `maj(racine)`, `afficherErreur(...)` | `ControleurEdition`, `Questionnaire`, `QuestionChoix`, `Section`, `VueEditionQuestionnaire` |
| SD 2 ouvrir | `ouvrirQuestionnaire(q)`, `compterQuestions()` (sur questionnaire, section, élément), `ouvrir()`, `enregistrer(q)`, `maj(q)` | `ControleurEdition`, `Questionnaire`, `ElementQuestionnaire` et ses sous-classes, `DepotQuestionnaires`, `VueEditionQuestionnaire` |
| SD 3 soumettre | `choisirQuestionnaire(bu)`, `repondre(...)`, `ajouterReponse(r)`, `soumettre()`, `estOuvert()`, `valider()`, `getQuestions()`, `verifier(...)`, `getReponse(q)`, `enregistrerSoumission(bu, s)`, `afficherSection(...)`, `afficherErreur(...)`, `afficherConfirmation()` | `ControleurRemplissage`, `Soumission`, `Questionnaire`, `Question`, `DepotQuestionnaires`, `VueRemplissage` |
| SD 4 résultats | `consulterResultats(bu)`, `getSoumissions(bu)`, `new(bu, soumissions)`, `compter(...)`, `ajouter(...)`, `getNombreReponses()`, `maj(nb, res)`, `voirDetail(q2)`, `getResultat(q2)`, `afficherDetail(r2)` | `ControleurResultats`, `DepotQuestionnaires`, `ResultatsQuestionnaire`, `ResultatQuestionChoix`, `ResultatQuestionOuverte`, `VueResultats` |

Deux petites différences, qui viennent du fait qu'une séquence montre des exemples et le diagramme de classes des types :
- dans SD 3, on a écrit `repondre(q1, ["Salles de travail"])` avec le texte de la proposition pour que ce soit lisible. Dans le diagramme de classes, le contrôleur reçoit directement les objets `Proposition` (`List<Proposition>`), et il y a deux versions de `repondre` : une pour les questions à choix, une pour les questions ouvertes (surcharge) ;
- `maj` existe en deux versions dans `VueEditionQuestionnaire` : `maj(racine : Section)` après un ajout (SD 1, on redessine l'arbre) et `maj(q : Questionnaire)` après l'ouverture (SD 2, l'état a changé).

Toutes les classes squelettes déjà créées dans `src/main/java` se retrouvent dans le diagramme, au même endroit. Il y a deux classes en plus, qu'on ajoutera à l'étape du code : `ResultatQuestion` (modele.resultat) et `TypeQuestion` (controleur). Nous avons aussi ajouté une dépendance au diagramme de paquetages (`questionnaire` → `reponse`), expliquée dans `conception/paquetages/README.md`.

## Les choix dont on n'est pas sûrs

1. **Classe abstraite ou interface pour le composant ?** Le cours utilise une interface `Composant`. Nous avons pris une classe abstraite pour mettre le lien vers le parent une seule fois. Si on nous demande de coller au cours, on peut faire une interface `ElementQuestionnaire` et mettre le parent dans `Section` et `Question`.
2. **Le lien vers le parent** rend l'association entre `Section` et ses éléments navigable dans les deux sens. Il faut faire attention à bien le mettre à jour dans `ajouter` et `supprimer`. On en a besoin pour revenir à la section d'une question qui a une erreur (SD 3) et pour monter ou descendre un élément.
3. **La vérification dans `Question`** crée une dépendance dans les deux sens entre `questionnaire` et `reponse` (voir plus haut).
4. **Pas d'interface `Vue` commune.** Dans le cours, `VueMeuble` réalise une interface `Vue`. Chez nous, les trois vues n'ont pas les mêmes `maj`, donc une interface commune ne servirait qu'à `afficherErreur`. On ne l'a pas mise pour rester simple.
5. **La clôture dans `ControleurResultats`** plutôt que dans `ControleurEdition`, parce que c'est l'écran des résultats qui propose de clôturer (DSS 3).
