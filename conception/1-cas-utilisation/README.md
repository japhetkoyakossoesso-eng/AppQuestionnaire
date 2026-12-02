# Étape 1 : cas d'utilisation

Dans ce dossier :
- `diagramme-cas-utilisation.puml` : notre diagramme écrit en PlantUML. C'est ce fichier qu'on modifie.
- `diagramme-cas-utilisation.png` et `.svg` : l'image générée à partir du `.puml`. Il y a aussi une copie dans `conception/export/` pour le rendu sur Iris.
- `cas-utilisation.md` : nos explications (acteurs, cas, choix des relations, descriptions et scénarios).

## Générer l'image

On a trois façons de faire :
- sur le site <https://www.plantuml.com/plantuml> : on colle le contenu du `.puml` et on télécharge l'image ;
- sur le Mac : on installe PlantUML avec `brew install plantuml`, puis on lance `plantuml -charset UTF-8 diagramme-cas-utilisation.puml` dans ce dossier (ça crée `diagramme-cas-utilisation.png`) ;
- dans Eclipse : on installe le plugin PlantUML depuis l'Eclipse Marketplace, puis on ouvre la vue PlantUML et on clique dans le fichier.

Le sujet parle aussi du format XMI. PlantUML a bien une option pour ça (`-txmi:star`), mais quand on l'a essayée, les cas d'utilisation sont devenus des « composants », donc ce n'est pas utilisable ici. On rend le `.puml` et l'image, et on demandera à l'enseignante si ça lui va.

## La syntaxe qu'on a utilisée

- `E -- UC1` : l'acteur E est relié au cas UC1.
- `UC9 ..> UC10 : <<include>>` : UC9 inclut UC10 (la flèche part de UC9).
- `UC2 <.. UC3 : <<extend>>` : UC3 étend UC2 (la flèche part de UC3 et va vers UC2).
- `UC4 <|-- UC4a` : UC4a est une sorte de UC4 (le triangle est du côté de UC4).
