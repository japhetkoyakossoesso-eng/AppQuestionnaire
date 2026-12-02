# Étape 2 : diagramme de paquetages

Le diagramme est dans `diagramme-paquetages.puml` (image : `diagramme-paquetages.png`). Il reprend les paquetages Java déjà créés dans `src/main/java/fr/ut2j/questionnaire`.

Nous avons découpé l'application selon le patron MVC demandé dans le sujet :
- `modele` contient les données et les règles. Il est lui-même coupé en quatre : `questionnaire` (le Composite : sections et questions), `reponse` (les soumissions des participants), `resultat` (les calculs pour l'enquêteur) et `utilisateur` ;
- `vue` contient les écrans Swing ;
- `controleur` reçoit les actions de la vue et modifie le modèle ;
- `stockage` garde les questionnaires et les soumissions (en mémoire pour l'instant) ;
- `Main` crée tout au démarrage.

Comme dans le cours (diapo 182), une flèche pointillée est une dépendance : au moins un élément du paquetage de départ utilise un élément du paquetage d'arrivée. Ce qu'on a vérifié :
- le modèle ne dépend ni de la vue, ni du contrôleur, ni du stockage, donc on peut le tester sans interface ;
- la vue et le contrôleur dépendent l'un de l'autre. C'est voulu : dans le MVC du cours (CM3), la vue envoie les actions au contrôleur, et le contrôleur demande à la vue de se mettre à jour ;
- dans le modèle, les dépendances vont presque toutes dans le même sens : `resultat` → `reponse` → `questionnaire` → `utilisateur`. Une réponse garde un lien vers sa question, mais une question ne garde aucun lien vers ses réponses.
- **Mise à jour pendant l'étape 3.** En faisant le diagramme de classes, nous avons ajouté la flèche `questionnaire` → `reponse`. La raison : dans la séquence « Soumettre », c'est chaque question qui vérifie la réponse qu'on lui donne (`verifier(r : Reponse)`), et elle lève une `ReponseInvalideException` si ça ne va pas. La question reçoit donc une réponse en paramètre, ce qui crée une dépendance, même si elle ne la garde pas. Il y a maintenant une dépendance dans les deux sens entre `questionnaire` et `reponse`. Nous l'avons gardée parce que c'est le plus naturel : c'est la question qui connaît ses règles (obligatoire, choix unique). L'autre solution aurait été de mettre la vérification dans `Reponse`, mais il aurait fallu tester le type de la question avec des `instanceof`.

Ce découpage correspond aux objets utilisés dans les diagrammes de séquences détaillés.
