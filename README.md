<div align="center">

# 💣 JeuBombeAutomatique

*Des combattants, une grille, des bombes. Un seul survivant.*

![Java](https://img.shields.io/badge/Java-16%2B-orange)
![Architecture](https://img.shields.io/badge/architecture-MVC-blue)
![Tests](https://img.shields.io/badge/tests-120%20JUnit%205-brightgreen)
![Unicaen](https://img.shields.io/badge/Unicaen-L3%20Informatique-green)



</div>

---

## 🎮 Présentation

Jeu de stratégie au tour par tour en Java, réalisé en groupe pendant la L3 Informatique à l'Université de Caen Normandie (Unicaen), dans le cadre du cours de Génie Logiciel / Méthodes de conception (octobre-novembre 2026).

Des combattants s'affrontent sur une grille 2D paramétrable : déplacements, bombes, mines, tirs, bouclier, potions d'énergie. **Le dernier survivant gagne.**

### Les règles en bref

- Chaque combattant joue une action par tour : se déplacer, tirer une flèche, poser une mine ou une bombe (visible ou cachée), activer son bouclier, ou attendre.
- Les **bombes** explosent après un compte à rebours et blessent les 8 cases autour d'elles.
- Les **mines** sont passables : elles explosent quand quelqu'un marche dessus.
- Les **potions d'énergie** soignent le combattant qui les ramasse.
- Les mines et bombes cachées ne sont visibles que par leur propriétaire.

| Statistique | Valeur par défaut |
|---|---|
| Énergie | 100 |
| Dégâts | 10 |
| Bombes / flèches / mines | 3 / 5 / 2 |
| Boucliers | 2 |
| Coût d'une action | 1 énergie |
| Explosion d'une bombe | 3 tours après la pose |
| Soin d'une potion | 10 |
| Portée de tir | 5 cases |

## 🚀 Lancer le jeu

**Prérequis :** Java 16 ou plus récent (le projet utilise les `record`).

```bash
java -jar dist/TODO_NomDuJar.jar
```

Deux lanceurs sont disponibles :

- `AllLauncher` : vue terminal + vue graphique. Un tour est joué à chaque appui sur **Entrée** (console) ou sur le bouton **Tour suivant** (fenêtre).
- `LaucherGraphic` : la fenêtre principale et une fenêtre par joueur, qui ne montre que ce que ce joueur a le droit de voir.

## 🏗️ Architecture

Le projet suit une architecture **MVC** : le package `model` n'importe jamais `view`, Swing ou AWT. Le modèle ignore complètement comment il est affiché, ce qui est rendu possible par le pattern Observer.

| Package | Rôle | Classes clés |
|---|---|---|
| `util.observer` | Observer générique | `ListanableModel`, `ModelListener`, `AbstractListanableModel` |
| `model.observer` | Observer spécialisé pour une matrice (ajouts / suppressions) | `ListanableMatrix`, `MatrixListener`, `AbstractListanableMatrix` |
| `model.board` | Le plateau de jeu | `GameBoard`, `EditableGameBoard`, `DoubleMapBoard`, `ProxyGameBoard`, `BoardElement`, `Position` |
| `model.generators` | Remplissage initial du plateau | `BoardGenerator`, `RandomBoardGenerator`, `FixedBoardGenerator` |
| `model.stats` | Statistiques des entités | `StatHolder`, `StatRegistry`, `StatDefinition`, `Variable` |
| `model.actionfactories` | Types d'actions, directions, fabriques | `ActionFactory`, `ActionRegistry`, `ActionType`, `Direction`, `ActionKey` |
| `model.gameactions` | Les actions possibles, sous forme d'objets | `MoveAction`, `ShootAction`, `DamageAction`, `HealAction`, `PlaceAction`, `ShieldAction`, `WaitAction`, `DieAction`, `CompositeAction`, `CostlyAction`, `StockAction` |
| `model.entities` | Les éléments du jeu | `PlayerActor`, `Bomb`, `Mine`, `EnergyPotion`, `Wall`, `RandomActionProvider` |
| `model.engine` | Déroulement d'une partie | `GameEngine`, `GamePhase`, `OrderedGamePhase`, `ActionMaker`, `EventElement` |
| `model.orders` | Ordre de passage des acteurs | `OrderMaker`, `FixedOrder`, `RandomOrder` |
| `model.session` | Associe chaque joueur à sa vue filtrée du plateau | `SessionManager`, `ProxyHolder` |
| `view` | Interface Swing, vue terminal et assemblage de la partie | `GraphicalView`, `BoardPanel`, `PlayerFrame`, `FighterTableModel`, `TerminalView`, `GameSetup` |

### Vue d'ensemble

```mermaid
flowchart LR
    view --> model
    subgraph model
        engine --> orders
        engine --> board
        engine --> entities
        entities --> gameactions
        gameactions --> board
        actionfactories --> gameactions
        entities --> stats
        session --> board
        board --> modelobs[model.observer]
    end
    modelobs --> util[util.observer]
```

### Déroulement d'un tour

1. `GameEngine.executeRound()` joue les phases dans l'ordre : joueurs, puis bombes. Il s'arrête dès qu'il reste au plus un joueur.
2. Chaque phase fait jouer ses acteurs dans l'ordre défini par un `OrderMaker` (fixe ou aléatoire).
3. Un joueur demande à son `ActionProvider` une action parmi celles qui sont valides, puis l'exécute.
4. L'action modifie le plateau, qui prévient ses écouteurs : les phases, les mines, les proxys et les vues se mettent à jour tout seuls.
5. Une bombe posée rejoint automatiquement la phase bombes, décrémente son compteur à chaque tour et explose à 0.

## 🧩 Design patterns utilisés

| Pattern | Où | Pourquoi |
|---|---|---|
| **Observer** | `util.observer`, `model.observer`, vues, phases, mines | Prévenir vues, phases, mines et proxys d'un changement sans que le modèle les connaisse. |
| **Proxy** (de protection) | `ProxyGameBoard` | Chaque joueur voit le plateau sans les objets cachés des autres, en lecture seule. |
| **Command** | `GameAction` et ses implémentations | Une action est un objet : on peut la créer à l'avance, tester `isValid()`, la choisir au hasard, l'exécuter plus tard. |
| **Decorator** | `CostlyAction`, `StockAction` | Ajouter « coûte de l'énergie » et « consomme une munition » à n'importe quelle action sans sous-classes. |
| **Composite** | `CompositeAction` | Une explosion (8 `DamageAction` + `DieAction`) est traitée comme une seule action. |
| **Strategy** | `ActionProvider`, `OrderMaker`, `BoardGenerator` | Changer l'IA des joueurs, l'ordre de jeu ou la génération du plateau sans toucher au reste. |
| **Factory** | `ActionFactory`, `EntityFactory`, `ActionRegistry` | Créer des actions et des entités à partir d'un type, sans `switch` géant. |
| **Template Method** | `AbstractEventEntity` | Algorithme commun « je suis retiré, donc je déclenche mon effet » ; `Mine` et `EnergyPotion` ne définissent que l'effet. |
| **Adapter** | `FighterTableModel` | Adapte les joueurs du modèle à l'interface `TableModel` de `JTable`. |
| **Facade** | `GameSetup` | Un seul appel pour construire plateau, joueurs, moteur et sessions. |
| **Null Object** | `WaitAction` | Une action toujours valide qui ne fait rien : plus de cas `null`. |

> Détail sympa : les mines et potions se déclenchent grâce à l'**ordre des notifications** du plateau. Quand un joueur arrive sur une mine, le plateau annonce d'abord l'arrivée du joueur, puis le retrait de la mine : la mine trouve donc le joueur sur sa case au moment d'exploser.

## 🧪 Tests

120 tests JUnit 5 couvrent le plateau, le proxy, les phases, le moteur, les ordres de passage, les générateurs, le registre d'actions, les sessions et l'observer. Les `Random` sont injectés (graine fixe), donc les tests sont reproductibles, et des mocks (`test/mocks`) isolent chaque classe testée.

## 📁 Structure du dépôt

```
livraison/
├── src/      # code source commenté
├── test/     # tests JUnit 5 et mocks
├── doc/      # Javadoc
├── dist/     # exécutable (.jar) et ressources
└── rapport/  # rapport PDF (conception, design patterns, screenshots)
```

📄 [Javadoc](doc/) · [Rapport](rapport/)

## 👥 Équipe

- TODO Prénom [Renouf](https://github.com/TODO)
- TODO Prénom [Hryhorian](https://github.com/TODO)
- TODO Prénom [Chabaud](https://github.com/TODO)
- TODO Prénom [Mottier](https://github.com/TODO)

Projet réalisé dans le cadre de la Licence Informatique, Université de Caen Normandie.
