# Étape 4 (première partie) : diagrammes d'états-transitions

Comme pour les autres étapes, chaque diagramme a son fichier `.puml` (celui qu'on modifie) et l'image `.png` générée avec `plantuml -charset UTF-8 *.puml` dans ce dossier. Les copies à rendre sont dans `conception/export/` : le PNG, le XMI de chaque diagramme et le PDF `diagrammes-etape-4.pdf`.

| Fichier | Ce qu'il montre |
|---|---|
| `etats-1-questionnaire` | le cycle de vie d'un questionnaire : en construction, ouvert, clôturé |
| `etats-2-soumission` | le cycle de vie d'une soumission, pendant qu'un participant remplit le questionnaire |

## Pourquoi ces deux objets

Le cours (UML partie 2-3, diapos 99 à 121) dit qu'un diagramme d'états-transitions sert à montrer le cycle de vie d'un objet d'une classe : ses états, les événements qui le font changer d'état et les actions qui en résultent. On n'en fait donc pas un par classe, seulement pour les objets dont le comportement dépend vraiment de leur état.

Dans notre diagramme de classes, deux objets sont dans ce cas :
- **Questionnaire** : il a un attribut `etat` (l'énumération `EtatQuestionnaire`), et ce qu'on a le droit de faire dessus change complètement selon cet état. On l'avait déjà remarqué à l'étape 1.
- **Soumission** : elle n'a pas d'attribut d'état, mais elle passe par plusieurs étapes (remplissage, vérification, enregistrement) avec des retours en arrière quand une réponse est fausse. Le diagramme nous a aidés à voir clairement ce que fait le contrôleur de remplissage.

Les autres classes (Section, Question, Reponse, les résultats…) ne changent pas de comportement au cours de leur vie, donc un diagramme d'états n'aurait rien apporté.

## La notation qu'on a suivie

- un **état** est un rectangle aux coins arrondis avec son nom ;
- une **transition** est une flèche, avec le texte `événement [garde] / action`. L'événement est une opération de nos classes (`ouvrir()`, `soumettre()`…), la garde est une condition entre crochets, et l'action est ce qui est fait pendant la transition ;
- dans un état, `entry /` est l'action faite en entrant, `do /` l'activité qui dure tant qu'on est dans l'état, et une ligne `événement / action` est une transition interne (on reste dans le même état) ;
- le rond noir est l'**état initial**, le rond noir entouré l'**état final**. Le cours précise qu'atteindre l'état final veut dire la disparition de l'objet ;
- un **état composite** contient d'autres états (diapo 117). Une transition qui part du bord de l'état composite vaut pour tous les états qu'il contient ;
- le losange est un **point de choix** (UML 2, diapo 116) : on y arrive par une seule transition, puis on repart d'un côté ou de l'autre selon les gardes.

## 1. Le questionnaire (`etats-1-questionnaire`)

Un questionnaire naît « en construction » quand l'enquêteur le crée (UC1). Nous avons fait de cet état un état composite avec deux sous-états, **Vide** et **Avec questions**. C'est ce qui nous a permis de dessiner proprement la règle du scénario S5 : on ne peut ouvrir un questionnaire que s'il a au moins une question. La transition `ouvrir()` ne part que de « Avec questions ». Dans « Vide », `ouvrir()` est une transition interne qui se contente de refuser.

Ajouter une section, monter ou descendre un élément ne change pas le sous-état, donc nous les avons mis en transitions internes de « En construction ». Ajouter une question fait passer de « Vide » à « Avec questions », et supprimer la dernière question fait revenir à « Vide ». Pour savoir s'il reste des questions, on utilise `compterQuestions()`, l'opération du Composite.

Ensuite `ouvrir()` passe à **Ouvert** (UC7) et `cloturer()` passe à **Clôturé** (UC8). Il n'y a pas de retour en arrière : une fois ouvert, l'arbre des questions est figé, sinon les réponses déjà reçues ne correspondraient plus aux questions. C'est ce que renverra `estModifiable()` dans le code.

Nous n'avons pas mis d'état final, parce qu'un questionnaire n'est jamais supprimé : même clôturé, ses résultats restent consultables.

**Lien avec le code.** Les trois grands états sont les trois valeurs de `EtatQuestionnaire` (`EN_CONSTRUCTION`, `OUVERT`, `CLOTURE`). Les sous-états Vide et Avec questions ne sont pas stockés : on les calcule avec `compterQuestions()`. Les gardes nous donnent les vérifications à écrire au début de `ouvrir()` et `cloturer()`.

## 2. La soumission (`etats-2-soumission`)

Ce diagramme reprend les scénarios S2 et S3. Une soumission est créée quand le participant choisit un questionnaire ouvert. Elle reste **en cours de remplissage** tant que le participant répond (chaque réponse est rangée avec `ajouterReponse`) et passe d'une section à l'autre. Changer de section est une transition de « Section affichée » vers elle-même : on ressort de l'état puis on y rentre, donc l'action `entry` affiche la nouvelle section, mais les réponses déjà rangées dans la soumission ne bougent pas.

Quand le participant clique sur « Soumettre », un premier point de choix vérifie que le questionnaire est toujours ouvert. S'il a été clôturé entre-temps, la soumission est abandonnée. Sinon, elle passe **en vérification** (`valider()`). Un deuxième point de choix décide de la suite : si une question lève une `ReponseInvalideException` (S3, Q2 oubliée), on revient au remplissage sur la section de la question fautive ; sinon (S2) la soumission est **enregistrée** dans le dépôt.

Si le participant ferme la fenêtre avant de soumettre, la soumission disparaît sans être enregistrée : c'est l'état final. Une soumission enregistrée, elle, n'a pas d'état final, puisqu'elle est gardée pour les résultats.

## Les choix dont on n'est pas sûrs

1. Pour la soumission, on aurait pu ajouter un attribut d'état dans la classe `Soumission`. Nous ne l'avons pas fait, parce que le contrôleur sait déjà où il en est : c'est plus simple dans le code. Le diagramme reste utile pour comprendre l'enchaînement.
2. Dans le diagramme du questionnaire, les événements comme `ajouterQuestion` arrivent en fait par le contrôleur et la section racine, pas directement sur le questionnaire. Nous les avons quand même mis ici parce que ce sont eux qui font changer le questionnaire de sous-état.
3. Le XMI est généré à partir des `.puml` par un petit script, comme pour les étapes précédentes. Il contient le modèle (états, transitions, gardes, actions), mais pas la mise en page du dessin : StarUML range les éléments dans le Model Explorer, sans redessiner le diagramme.
