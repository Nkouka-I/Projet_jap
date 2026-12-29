# Décisions d'architecture

Ce fichier garde une trace des choix importants du projet. Chaque décision est une fiche courte, appelée **ADR** (*Architecture Decision Record*).

**Règles :**

- On **n'efface jamais** une décision. Si elle change, on en écrit une nouvelle et on passe l'ancienne au statut *Remplacée par ADR-xxx*.
- Statuts possibles : *Proposée*, *Acceptée*, *À revoir*, *Remplacée*.
- Pour en ajouter une, copier le modèle en bas du fichier.

## Sommaire

# | Décision | Statut

001 | Java comme langage | Acceptée

002 | SQLite plutôt que MariaDB | Acceptée

003 | JavaFX pour l'interface | Acceptée

004 | MVC + DAO, et découpage en tranches verticales | Acceptée

005 | Une ligne par caractère dans la table `kana` | Acceptée

006 | Accent et combinaison en deux colonnes | Acceptée

007 | Plusieurs romaji par kana, dont un principal | Acceptée

008 | Chargement des kana par CSV métier et table de staging | Acceptée

009 | Valeurs des enums en minuscules | Acceptée

010 | `Kana` immuable, construit par `KanaDAO` | Acceptée

011 | `KanaFiltre` avec des ensembles et un Builder | Acceptée (package à confirmer)

012 | Réutilisation de `ModeleException` | Acceptée

013 | GitHub Flow | Acceptée

---

## ADR-001 : Java comme langage

**Date :** 17/11/2026 · **Statut :** Acceptée

**Contexte.** L'application est un logiciel de bureau, et une version téléphone est envisagée plus tard.

**Décision.** Java.

**Pourquoi.**

- Langage maîtrisé par l'équipe, qui veut aussi le perfectionner.
- L'approche objet colle au domaine : mots, kana, listes, exercices.
- Android utilise Java.

**Conséquences.**

- Android n'utilise **pas les mêmes bibliothèques graphiques** : l'interface devra être réécrite pour le téléphone. Seules les classes indépendantes de l'affichage et de la base seront réutilisables (voir ADR-004).

---

## ADR-002 : SQLite plutôt que MariaDB

**Date :** 17/11/2026 · **Statut :** Acceptée

**Contexte.** MariaDB et phpMyAdmin étaient envisagés, car fournis par l'école et déjà connus. Mais l'application tourne sur l'ordinateur du client, pour lui seul, et le serveur de l'école ne sera plus accessible après les études.

**Décision.** SQLite, utilisé via JDBC (`lib/sqlite-jdbc-3.46.1.3.jar`).

**Pourquoi.**

- Base **embarquée** : un simple fichier, sans serveur à installer ni à lancer.
- Gratuite, légère, disponible aussi sur Android.
- Une base serveur serait disproportionnée pour un seul utilisateur.

**Conséquences.**

- Le fichier `japonais.db` est cherché dans le dossier de lancement. Ailleurs, SQLite crée une base vide sans prévenir.
- Les clés étrangères doivent être activées à chaque connexion (`PRAGMA foreign_keys = ON`).
- Pas de PL/SQL : les scripts sont en SQL simple.
- Sur Android, SQLite s'utilise sans JDBC : le code d'accès (`dao`) devra être réécrit.
- *Question ouverte :* comment la base est créée chez le client, puisque les scripts utilisent des commandes du shell `sqlite3` que JDBC ne peut pas exécuter.

---

## ADR-003 : JavaFX pour l'interface

**Date :** novembre 2026 (spike T5) · **Statut :** Acceptée

**Contexte.** Il fallait choisir une bibliothèque graphique Java **pour ordinateur**. Les candidats étaient Swing et JavaFX. Le client demande une interface ergonomique, à dominante violette.

**Décision.** JavaFX.

**Pourquoi.** Plus récent, et meilleur rendu.

**Conséquences.**

- JavaFX n'est plus inclus dans le JDK : il faudra l'ajouter à la compilation et à l'exécution.
- *À compléter par Nobara :* comment la DA violette sera appliquée.

---

## ADR-004 : MVC + DAO, et découpage en tranches verticales

**Date :** 05/11/2026 · **Statut :** Acceptée

**Contexte.** Le premier découpage proposé donnait une couche MVC entière à chaque dev. Personne n'aurait pu livrer de fonctionnalité testable avant que les trois aient fini.

**Décision.**

- **Architecture** MVC, plus une couche DAO qui contient tout le SQL.
- **Répartition du travail** en tranches verticales : chaque dev livre une fonctionnalité complète, à travers les couches nécessaires.

**Pourquoi.**

- `model` ne contient ni SQL ni affichage : il est testable seul et réutilisable sur Android.
- Changer de base ne touche que `dao`.
- Chaque Sprint Review peut montrer une fonctionnalité utilisable.

**Conséquences.**

- Dépendances dans un seul sens : `view → controller → model`, `dao → model`. `model` n'utilise personne.
- Les devs doivent se mettre d'accord sur les **signatures** avant de coder (README, section *Classes disponibles*).

---

## ADR-005 : Une ligne par caractère dans la table `kana`

**Date :** 19/11/2026 · **Statut :** Acceptée

**Contexte.** あ et ア se lisent pareil. On aurait pu les ranger sur une seule ligne.

**Décision.** Une ligne par caractère : あ et ア sont deux lignes.

**Pourquoi.** Chacun doit avoir son propre niveau de maîtrise (US9) : on peut connaître あ sans connaître ア.

**Conséquences.** 208 lignes (104 par alphabet), et les romaji sont reliés deux fois.

---

## ADR-006 : Accent et combinaison en deux colonnes

**Date :** 19/11/2026 · **Statut :** Acceptée

**Contexte.** La première idée était une seule colonne « catégorie » : base, accentué ou combinaison. Mais ぎゃ est **à la fois** accentué et une combinaison, et US2 permet de choisir « avec combinaisons, sans accents ».

**Décision.** Deux colonnes indépendantes : `accent` (`aucun`, `dakuten`, `handakuten`) et `est_combinaison` (0 ou 1).

**Conséquences.** Filtrer « sans accent » exclut aussi ぎゃ, comme attendu.

---

## ADR-007 : Plusieurs romaji par kana, dont un principal

**Date :** 19/11/2026, complétée le 26/12/2026 · **Statut :** Acceptée

**Contexte.** Le client veut accepter toutes les romanisations courantes (*shi/si*, *ji/zi*, *sha/sya*…). Un romaji peut aussi servir à plusieurs kana (*ji* pour じ et ぢ). Il faut aussi savoir quelle réponse afficher quand l'utilisateur se trompe.

**Décision.**

- Une table `romaji` et une table de liaison `kana_romaji`, plusieurs-à-plusieurs.
- Une colonne `est_principal` : un seul romaji principal par kana.
- Un **index unique partiel** (`idx_kanaromaji_principal`) qui interdit d'en avoir deux.

**Pourquoi.** La règle « un seul principal » est garantie **par la base**, même si quelqu'un modifie les données à la main.

**Conséquences.**

- Le romaji principal fait **aussi** partie de la liste des romaji d'un kana : pour vérifier une réponse, il suffit de chercher dans la liste.
- Un test (`test/tests_contraintes.sql`) vérifie que l'index refuse un deuxième principal et accepte un romaji secondaire.

---

## ADR-008 : Chargement des kana par CSV métier et table de staging

**Date :** 26/12/2026 · **Statut :** Acceptée

**Contexte.** Il fallait insérer 208 kana et leurs romaji dans trois tables. Écrire les identifiants à la main, ou un CSV par table, rendait les erreurs presque impossibles à repérer à la relecture.

**Décision.**

- Un seul CSV lisible (`sql/insertion_kana.csv`), **une ligne par couple kana/romaji**.
- Import dans une table temporaire, puis répartition dans les vraies tables avec `INSERT … SELECT`. La base crée et retrouve les identifiants toute seule.
- Le tout dans une transaction, avec `.bail on`.

**Pourquoi.**

- Le fichier se relit d'un coup d'œil.
- La difficulté est dans le script, écrit **une fois**, et non dans les données, écrites 250 fois.

**Conséquences.**

- Le CSV doit être en **UTF-8**.
- Le script se lance depuis la racine du projet (chemin relatif dans `.import`), et ne peut pas être relancé sur une base déjà remplie.
- Le CSV est la **référence**. `res/liste_kana.md` n'est qu'une aide à la lecture.
- Des tests (`test/tests_insertions.sql`) vérifient les nombres de lignes et que chaque caractère est bien un kana.

---

## ADR-009 : Valeurs des enums en minuscules

**Date :** 28/12/2026 · **Statut :** Acceptée

**Contexte.** La convention Java met les constantes en MAJUSCULES. Mais la base stocke `'hiragana'`, `'dakuten'`…

**Décision.** `TypeKana` et `ListAccent` ont des valeurs en minuscules, identiques à celles de la base.

**Pourquoi.** `KanaDAO` convertit directement avec `valueOf(rs.getString(...))` et `name()`, sans table de correspondance.

**Conséquences.** Renommer une valeur d'enum oblige à modifier la base, et inversement.

---

## ADR-010 : `Kana` immuable, construit par `KanaDAO`

**Date :** 28/12/2026 · **Statut :** Acceptée

**Contexte.** La première version prévoyait un constructeur `Kana(int idKana)` qui allait chercher ses données dans la base.

**Décision.**

- C'est **`KanaDAO`** qui lit la base et crée les `Kana`. `Kana` reçoit toutes ses valeurs dans son constructeur, et ne connaît pas la base.
- `Kana` n'a pas de setters, et copie sa liste de romaji à l'entrée comme à la sortie.
- Le constructeur refuse un romaji principal absent de la liste.
- `idKana` est gardé, pour relier un kana à ses scores (US9).

**Pourquoi.** Pas de dépendance circulaire, un `Kana` peut être créé dans un test sans base de données, et `model` reste réutilisable sur Android.

**Conséquences.** Le constructeur a 7 paramètres. Un Builder a été envisagé, puis écartés.

---

## ADR-011 : `KanaFiltre` avec des ensembles et un Builder

**Date :** 29/12/2026 · **Statut :** Acceptée (package à confirmer)

**Contexte.** La première signature de `trouverKana` prenait **un** alphabet, **un** accent et **un** booléen. Pour « tout cocher » dans US2, il aurait fallu 6 appels.

**Décision.**

- Une classe `KanaFiltre` qui contient des **ensembles** (`Set`) : chaque critère dit ce qu'on **inclut**.
- Elle se construit avec un **Builder**, critère par critère, au fil des cases cochées.
- Un filtre avec un critère vide est refusé.
- `KanaDAO.trouverKana(KanaFiltre)` fait **une seule requête**, avec `IN (?, ?, …)` généré.

**Pourquoi.**

- Un appel unique, quelle que soit la sélection.
- Le critère d'US2 « impossible de lancer un exercice avec une sélection vide » est garanti.
- Le Builder est justifié ici : chaque critère peut avoir plusieurs valeurs, ajoutées une par une.

**Conséquences.**

- `KanaFiltre` est dans `dao`, mais ne contient pas de SQL. On le déplace dans `model`.
- Il recouvre une partie de T6 (`ParametresExercice`, Nobara).
- Les romaji sont encore chargés par une requête par kana. Acceptable pour 208 kana.

---

## ADR-012 : Réutilisation de `ModeleException`

**Date :** 28/12/2026 · **Statut :** Acceptée

**Contexte.** Une classe qui traduit les erreurs SQLite en messages lisibles existait déjà dans un autre projet, écrite par un camarade.

**Décision.** La réutiliser en l'adaptant au projet, en citant l'auteur d'origine et l'adaptation avec deux `@author`.

**Pourquoi.** Ne pas réécrire ce qui existe, tout en respectant le travail de son auteur.

**Conséquences.** Le code repris doit être compris et adapté : sa Javadoc ne doit plus parler de l'ancien projet.

---

## ADR-013 : GitHub Flow

**Date :** 17/11/2026 · **Statut :** Acceptée

**Contexte.** Trois devs travaillent sur le même dépôt GitHub, un par un.

**Décision.** GitHub Flow : `main` protégée, une branche par tâche, une pull request relue par un autre dev, commits préfixés (`feat:`, `fix:`, `docs:`, `test:`, `refactor:`).

**Pourquoi.** Simple, très répandu, et chaque modification est relue avant d'arriver sur `main`.

**Conséquences.**

- Avec un seul compte GitHub, l'approbation obligatoire est désactivée : la relecture se fait par commentaires.
- La protection de `main` doit être activée dans les réglages pour être vraiment appliquée.

## ADR-014 : Tests unitaires avec JUnit

**Date :** 29/12/2026 · **Statut :** Acceptée

**Contexte.** Le Readme utilisait un `main` de test, faute d'avoir vu JUnit en cours.
Mais JUnit est l'outil standard en entreprise, et le projet n'a encore que deux classes à tester.

**Décision.** Les règles métier sont testées avec JUnit. Les tests sont dans `test/`.

**Pourquoi.** Moins de code à écrire pour chaque test, des résultats lisibles,
l'intégration aux IDE, et une compétence attendue en stage.

**Conséquences.**
- Le JAR de JUnit est ajouté à `lib/`.
- La DoD est mise à jour.
- `TestDAO`, qui a besoin d'une base, reste un test d'intégration.
- Les premiers tests ont été écrits avec de l'aide et servent de modèle.

---

## Modèle

```
## ADR-0xx : Titre court de la décision

**Date :** jj/mm/aaaa · **Statut :** Proposée

**Contexte.** Quel problème fallait-il résoudre ? Quelles contraintes ?

**Décision.** Ce qui a été choisi.

**Pourquoi.** Les raisons, et les options écartées.

**Conséquences.** Ce que ça implique pour la suite, y compris les inconvénients.
```
