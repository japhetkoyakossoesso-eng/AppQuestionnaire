# Démarche de conception (à rendre au plus tard le 18 décembre, 23h55)

Pour chaque diagramme, dans l'ordre retenu : ce qu'il a permis de modéliser et pourquoi.

1. Diagramme des cas d'utilisation et scénarios
   Ce diagramme nous a servi à délimiter ce que fait l'application et pour qui. Nous avons trouvé deux acteurs, l'enquêteur et le participant, puis la liste de ce que chacun peut faire, avec les liens entre les cas (include, extend, généralisation). Nous avons aussi écrit des scénarios d'exemple (S1 à S5) qui vont nous servir pour les diagrammes de séquences. Enfin, il nous a fait remarquer qu'un questionnaire passe par plusieurs états (en construction, ouvert, clôturé), ce qu'on reprendra dans le diagramme d'états-transitions. Tout est dans conception/1-cas-utilisation/.
2. Diagrammes de séquences et premiers paquetages
   Nous sommes partis des scénarios S1 à S5. D'abord, nous avons fait trois diagrammes de séquences système, où l'application est une boîte noire : ils nous ont donné la liste des actions que l'interface doit proposer (créer, ajouter une section ou une question, ouvrir, répondre, soumettre, consulter les résultats, clôturer). Ensuite, nous avons fait quatre diagrammes de séquences détaillés avec les objets de la vue, du contrôleur et du modèle. C'est là que nous avons vu comment utiliser le patron Composite (on parcourt l'arbre des sections pour compter ou récupérer les questions) et où placer la vérification des réponses (chaque question vérifie sa réponse, et une exception remonte jusqu'au contrôleur si quelque chose ne va pas). Pour le MVC, nous avons suivi le cours de patrons de conception : la vue transmet les actions au contrôleur, qui modifie le modèle puis demande à la vue de se mettre à jour. Nous avons repris la notation de la partie 3-4 du cours UML (cadre « interaction », objets « nom: Classe », messages numérotés). En même temps, nous avons dessiné le diagramme de paquetages pour vérifier que le découpage MVC tient la route et que le modèle ne dépend pas de l'interface. Les opérations trouvées ici serviront de base au diagramme de classes. Tout est dans conception/2-sequences/ et conception/paquetages/.
3. Diagramme de classes
4. Diagrammes états-transitions et d'activités
5. Développement Java
6. Tests
