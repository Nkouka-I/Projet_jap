# Projet Japonais

Application de bureau en Java pour apprendre le japonais : exercices de kana, thème et version sur des listes de mots, bibliothèque de vocabulaire et suivi de la maîtrise.

> **État :** Sprint 1 en cours (exercice de kana).

## Sommaire

1. [Fonctionnalités](#fonctionnalités)
2. [Technologies et architecture](#technologies-et-architecture)
3. [Démarrage](#démarrage)
4. [Règles métier](#règles-métier)
5. [Base de données](#base-de-données)
6. [Classes disponibles](#classes-disponibles)
7. [Règles d'équipe](#règles-déquipe)

## Fonctionnalités

| # | User story | Priorité | État |
|---|---|---|---|
| US1 | Un kana s'affiche, je réponds en romaji | 1 | 🔨 Sprint 1 |
| US2 | Choisir hiragana/katakana, avec ou sans accents, avec ou sans combinaisons | 1 | 🔨 Sprint 1 |
| US3 | Répondre en écrit ou en QCM (3 ou 5 choix) | 1 | ⏸️ Bonus |
| US4 | Ajouter, modifier, supprimer un mot | 2 | 📋 |
| US5 | Ranger des mots dans des listes | 2 | 📋 |
| US6 | Exercice de thème (français → japonais) | 3 | 📋 |
| US7 | Exercice de version (japonais → français) | 4 | 📋 |
| US8 | Bibliothèque (recherche en romaji, kana ou français) | 5 | 📋 |
| US9 | Niveau de maîtrise de chaque mot et kana | 6 | 📋 |
| US10 | Liste « Erreurs » automatique | 6 | 📋 |

Critères d'acceptation : dans les issues GitHub.

## Technologies et architecture

**Java 11+**, **SQLite** via JDBC (un simple fichier, sans serveur), **JavaFX** pour l'interface. Application pour ordinateur.

```
src/
├── model/        classes métier : ni SQL, ni affichage
├── dao/          tout le SQL
├── view/         écrans
└── controller/   lien entre écrans et métier
lib/              pilote JDBC SQLite
sql/              création et remplissage de la base
test/             programmes de test
res/              diagrammes et documents
```

Les dépendances vont dans un seul sens : `view → controller → model`, et `dao → model`. **`model` n'utilise personne.**

## Démarrage

Toutes les commandes se lancent **depuis la racine du projet**.

**Prérequis :** JDK 11+, `sqlite3` en ligne de commande (Linux/WSL : `sudo apt install sqlite3`). Le pilote JDBC est fourni dans `lib/`.

**1. Créer la base** (le fichier `japonais.db` n'est pas versionné) :

```bash
sqlite3 japonais.db < sql/tables_kana.sql
sqlite3 japonais.db < sql/insertion_kana.sql
```

**2. Compiler :**

```bash
javac -encoding UTF-8 -d bin -cp lib/sqlite-jdbc-3.46.1.3.jar $(find src -name "*.java")
```

**3. Tester** (JUnit 5) :

```bash
javac -encoding UTF-8 -d bin -cp bin:lib/sqlite-jdbc-3.46.1.3.jar:lib/junit-platform-console-standalone-1.9.1.jar $(find test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.9.1.jar -cp bin:lib/sqlite-jdbc-3.46.1.3.jar --scan-class-path
```

Les tests de `KanaDAO` utilisent une base en mémoire. `TestConnexion` a besoin de `japonais.db` à la racine : sans elle, il est ignoré (*aborted*), pas en échec.

> ⚠️ **Windows :** remplacer `:` par `;` dans le *classpath*.
> ⚠️ **Lancer depuis la racine :** ailleurs, SQLite crée une base **vide** sans prévenir (erreur « no such table: kana »).
> ⚠️ **Après un changement de schéma :** supprimer `japonais.db` et relancer les scripts.

## Règles métier

**Kana**
- Hiragana et katakana, avec accents (dakuten, handakuten) et combinaisons (きゃ…).
- Un kana peut avoir **plusieurs romaji** : *shi/si*, *tsu/tu*, *ji/zi*, *sha/sya*… Tous sont acceptés.
- Un seul romaji **principal** par kana : c'est lui qu'on affiche comme bonne réponse.
- La casse et les espaces autour de la réponse sont ignorés.
- Exercice dans un seul sens : un kana s'affiche, on répond en romaji.

**Mots**
- Plusieurs traductions possibles. Kanji facultatif (sinon on affiche les kana).
- Avec plusieurs champs de réponse, tous doivent être justes.

**Niveaux de maîtrise** (sur les 10 dernières réponses, 5 essais minimum)

| ⚪ Nouveau | 🔴 À revoir | 🟡 En cours | 🟢 Maîtrisé |
|---|---|---|---|
| < 5 essais | < 50 % | 50 à 79 % | ≥ 80 % |

## Base de données

Schéma complet : `res/diagrammes_kana.dbml`.

| Table | Contenu |
|---|---|
| `kana` | un caractère par ligne, avec `type_kana`, `accent` et `est_combinaison` (0/1) |
| `romaji` | chaque transcription une seule fois |
| `kana_romaji` | quels romaji pour quel kana, avec `est_principal` (0/1) |

- `accent` et `est_combinaison` sont séparés, car ぎゃ est les deux à la fois.
- Un index unique partiel (`idx_kanaromaji_principal`) interdit deux romaji principaux pour un même kana.
- SQLite ne vérifie pas les clés étrangères par défaut : `Connexion` active `PRAGMA foreign_keys = ON` à chaque connexion.

## Classes disponibles

Le détail est dans la Javadoc.

### `model` : `TypeKana`, `ListAccent`, `Kana`

```java
enum TypeKana   { hiragana, katakana }
enum ListAccent { aucun, dakuten, handakuten }
```

En minuscules, par exception à la convention : les noms doivent être identiques aux valeurs de la base.

`Kana` est **non modifiable** et n'accède pas à la base : on peut en créer un directement dans un test.

```java
new Kana(int idKana, String caractere, TypeKana alphabet, ArrayList<String> listRomaji,
         ListAccent accent, Boolean combinaison, String romajiPrincipal)

getIdKana()  getCaractere()  getAlphabet()  getAccent()  getCombinaison()
getListRomaji()       // copie, contient aussi le principal
getRomajiPrincipal()
```

Le constructeur refuse (`IllegalArgumentException`) un principal absent de la liste. La vérification d'une réponse (casse, espaces) n'est **pas** faite par `Kana`.

### `dao` : `Connexion`, `KanaFiltre`, `KanaDAO`, `ModeleException`

```java
try (Connection cx = Connexion.ouvrirConnexion()) {     // à fermer par l'appelant
    KanaDAO dao = new KanaDAO(cx);

    KanaFiltre filtre = KanaFiltre.builder()
            .ajouterAlphabet(TypeKana.hiragana)          // ou tousAlphabets()
            .tousAccents()                               // ou ajouterAccent(ListAccent.aucun)
            .toutesCombinaisons()                        // ou ajouterCombinaison(false)
            .build();                                    // refuse un critère vide

    List<Kana> kana = dao.trouverKana(filtre);           // ou KanaFiltre.toutCocher()
}
```

| Case d'US2 | Méthode du filtre |
|---|---|
| avec accents / sans accents | `tousAccents()` / `ajouterAccent(ListAccent.aucun)` |
| avec combinaisons / sans | `toutesCombinaisons()` / `ajouterCombinaison(false)` |

Résultats attendus : `toutCocher()` → **208** kana, un alphabet tout coché → **104**, deux alphabets sans accent ni combinaison → **92**.

`ModeleException` (exception vérifiée) signale un problème de base. Son message peut être affiché tel quel à l'utilisateur.

## Règles d'équipe

Les choix importants du projet et leurs raisons sont dans [`res/Decisions.md`](res/Decisions.md).

**Méthode :** Scrum, sprints de 3 semaines. Devs : Frieren, Nobara, Mob.

### Code

- Noms en français sans accents ; classes en `PascalCase`, méthodes et variables en `camelCase`, constantes en `MAJUSCULES`, suffixe `DAO` pour l'accès aux données.
- Attributs `private`, une responsabilité par classe.
- Javadoc sur tout ce qui est **public**.
- Pas de valeurs magiques : 10 réponses, 5 essais, 80 % sont des constantes nommées.

### Git (GitHub Flow)

1. Pas de push direct sur `main`, qui compile toujours.
2. Une tâche = une issue = une branche : `feature/T4-kana-dao`, `fix/…`, `docs/…`.
3. Commits courts et préfixés : `feat:`, `fix:`, `docs:`, `test:`, `refactor:`.
4. Pull request avec ce qui a été fait, comment tester et `Closes #<numéro>`, relue par un autre dev.
5. Après la fusion, supprimer la branche.

Une information manque (signature, format) ? On ne l'invente pas : on la demande dans une issue.

### Definition of Done

Une **tâche** est terminée quand :

- [ ] le code compile et l'appli se lance ;
- [ ] les règles métier ont des tests JUnit dans test/ qui passent, y compris pour les cas refusés ;
- [ ] la Javadoc et les conventions sont respectées ;
- [ ] la pull request est relue et fusionnée, et `main` compile ;
- [ ] le ticket est en « Terminé », avec le temps passé.

Une **user story** est terminée quand toutes ses tâches le sont, que ses critères d'acceptation sont vérifiés et que le PO l'a validée.