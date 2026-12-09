<div align="center">

# 💣 JeuBombeAutomatique

*Des combattants, une grille, des bombes. Un seul survivant.*

![Java](https://img.shields.io/badge/Java-TODO_version-orange)
![Architecture](https://img.shields.io/badge/architecture-MVC-blue)
![Unicaen](https://img.shields.io/badge/Unicaen-L3%20Informatique-green)



</div>

---

## 🎮 Présentation

Jeu de stratégie au tour par tour en Java, réalisé en groupe pendant la L3 Informatique à l'Université de Caen Normandie (Unicaen), dans le cadre du cours de Génie Logiciel (octobre-novembre 2026).

Des combattants s'affrontent sur une grille 2D paramétrable : déplacements, bombes, mines, tirs, bouclier. **Le dernier survivant gagne.**

## 🚀 Lancer le jeu

**Prérequis :** Java TODO (version) ou plus récent.

```bash
java -jar dist/TODO_NomDuJar.jar
```

> Le `.jar` et ses ressources se trouvent dans le dossier `dist/`.

## 🏗️ Architecture

Le projet suit une architecture **MVC** : le modèle (`model`) est totalement indépendant de la vue.

| Package | Rôle | Classes clés |
|---|---|---|
| `model.board` | Le plateau de jeu | `GameBoard`, `EditableGameBoard`, `DoubleMapBoard`, `BoardElement`, `Position` |
| `model.observer` | Observation spécifique au plateau | `ListanableMatrix`, `MatrixListener`, `AbstractListanableMatrix` |
| `util.observer` | Observation générique | `ListanableModel`, `ModelListener`, `AbstractListanableModel` |
| `model.entities` | Les éléments du jeu | `AbstractEntity`, `Bomb`, `Wall`, TODO (Mine, EnergyPotion, combattant...) |
| `model.gameactions` | Les actions possibles | `MoveAction`, `ShootAction`, `DamageAction`, `HealAction`, `PlaceAction`, `WaitAction`, `DieAction`, `CompositeAction` |
| `model.actionfactories` | Fabrique d'actions | `ActionFactory`, `ActionRegistry`, `ActionType` |
| `model.orders` | Ordre de passage des joueurs | `OrderMaker`, `FixedOrder`, `RandomOrder` |
| `model.engine` | Déroulement d'une partie | `GameEngine`, `GamePhase`, `OrderedGamePhase`, `EventPhase`, `ActionMaker`, `EventElement` |
| `model.stats` | Statistiques des entités | `StatHolder`, `StatRegistry`, `StatDefinition`, `Variable` |
| `view` | Interface graphique | TODO : description de la vue Swing |

### Vue d'ensemble

```mermaid
flowchart LR
    view --> model
    subgraph model
        engine --> board
        engine --> orders
        engine --> gameactions
        gameactions --> entities
        entities --> stats
        actionfactories --> gameactions
        board --> modelobs[model.observer]
    end
    modelobs --> util[util.observer]
```

<!-- TODO : vérifie que les flèches correspondent à tes vraies dépendances,
     je les ai déduites des noms de packages -->

## 🧩 Design patterns utilisés

| Pattern | Où | Pourquoi |
|---|---|---|
| **Proxy** | `ProxyGameBoard` | Chaque joueur accède au plateau via un proxy qui ne lui montre que ce qu'il a le droit de voir (mines et bombes posées par d'autres, par exemple). |
| **Observer** | `util.observer`, `model.observer` | La vue et les composants internes du moteur sont notifiés des changements du modèle sans lui être couplés. |
| **Factory** | `ActionRegistry` | Création des actions de jeu sans exposer leurs classes concrètes à l'appelant. |
| **Composite** | `CompositeAction` | Regroupe plusieurs actions en une seule (ex : explosion = dégâts sur 8 cases + mort de l'entité). |
| **Strategy** | TODO | TODO : remplissage de la grille / stratégie des joueurs robots, si fait. |

## 📁 Structure du dépôt

```
livraison/
├── src/      # code source commenté
├── doc/      # Javadoc
├── dist/     # exécutable (.jar) et ressources
└── rapport/  # rapport PDF (conception, design patterns, screenshots)
```

## 👥 Équipe

- TODO [Vitalii Hryhorian]
- TODO [Neo Chabaud]
- TODO [Jules Renouf]

Projet encadré dans le cadre de la Licence Informatique, Université de Caen Normandie.
