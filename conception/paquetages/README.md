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
- la vue et le contrôleur dépendent l'un de l'autre. C'est voulu : dans le MVC du cours (CM3), la vue envoie les actions au contrôleur, et le contrôleur demande à la vue de se mettre à jour. C'est la seule dépendance dans les deux sens ;
- dans le modèle, les dépendances vont dans un seul sens : `resultat` → `reponse` → `questionnaire` → `utilisateur`. Une réponse connaît sa question, mais une question ne connaît pas ses réponses.

Ce découpage correspond aux objets utilisés dans les diagrammes de séquences détaillés.
