# Journal de bord

Pour chaque choix, on explique : le problème rencontré, la solution choisie, pourquoi on l'a choisie et ce que cela coûte.

## Étape 1 : Modèle méteier et enregistrement d'un véhicule dans l'Agence

### Commit 3 : feat : Vehicule avec validation et tests

- **Problème :** empêcher la création d'un véhicule avec des informations obligatoires manquantes, comme une immatriculation vide, une marque absente, un modèle vide ou une gamme inexistante.

- **Solution :** ajouter des vérifications dans le constructeur. Pour éviter de répéter plusieurs fois les mêmes conditions `if`, on a créé une méthode `exiger()` qui vérifie qu'une information n'est ni vide ni `null`.

- **Explication de la méthode `exiger()` :**
  - Elle reçoit deux informations : la valeur à vérifier et le nom du champ.
  - Si la valeur est vide ou `null`, elle déclenche une erreur (`IllegalArgumentException`). Sinon, elle retourne la valeur.

  Exemple : `exiger(marque, "La marque")` vérifie que la marque est bien renseignée.

- **Pourquoi ?**
  - Pour empêcher la création de véhicules avec des informations incorrectes.
  - Pour éviter de répéter les mêmes vérifications dans le code.
  - Les attributs `immatriculation`, `marque`, `modele` et `gamme` sont déclarés `final`, car leurs valeurs ne doivent pas changer après la création du véhicule. Par exemple, une Renault Clio ne devient pas une BMW après sa création.
  - En revanche, `disponible` n'est pas `final`, car sa valeur change lorsqu'un véhicule est loué ou rendu.

- **Coût :** le constructeur contient plus de vérifications et le programme peut déclencher une `IllegalArgumentException` si les informations fournies sont incorrectes. La classe qui crée le véhicule doit donc prévoir la gestion de cette erreur.

### Commit 6 : feat : classe Client avec tests
- **Problème :** un client doit toujours avoir un nom valide, et ne change pas dans notre périmètre.
- **Solution :** une classe simple, avec des champs `private final` et une validation du nom dans le constructeur.
- **Pourquoi :** même principe que `Vehicule` (un objet invalide ne peut pas exister), avec uniquement ce qui a été vu en cours. Pas de setter, car aucun de nos 4 cas d'usage ne modifie un client.
- **Coût :** il faut écrire les getters à la main. Si la modification d'un client devenait un besoin, on ajouterait un setter validé (changement local à `Client`).

### Commit 7 : feat : exception VehiculeDejaEnregistreException
- **Problème :** comment signaler qu'une immatriculation existe déjà ?
- **Solution :** une exception métier vérifiée plutôt que `return false`.
- **Pourquoi :** le message est clair, et le compilateur oblige l'appelant à la traiter, alors qu'un `false` peut être ignoré sans que rien ne se passe.
- **Coût :** il faut écrire `throws` ou un `try/catch` chez l'appelant.

### Commit 8 : feat : enregistrer un vehicule avec tests
- **Problème :** détecter vite un doublon et retrouver un véhicule par son immatriculation.
- **Solution :** une `Map` dont la clé est l'immatriculation, déclarée par son interface.
- **Pourquoi :** `containsKey` est immédiat et le code reste très simple. Les deux tests prouvent l'ajout et le refus du doublon (le second vérifie aussi que l'état n'a pas changé).
- **Coût :** données en mémoire seulement. 

## Étape 2 : Louer et restituer

### Commit 9 : feat : exceptions de la location
- **Problème :** louer ou restituer peut échouer de trois façons différentes : le véhicule n'existe pas, il est déjà loué, ou il n'est pas en cours de location (on le restitue alors qu'il est déjà disponible).
- **Solution :** trois exceptions métier vérifiées : `VehiculeIntrouvableException`, `VehiculeIndisponibleException` et `VehiculeNonLoueException`, sur le même modèle que `VehiculeDejaEnregistreException`.
- **Pourquoi :** chaque erreur a son propre type et son propre message. L'appelant peut réagir différemment à chacune (par exemple proposer un autre véhicule si le premier est indisponible). Même raisonnement qu'à l'étape 1 : impossible d'ignorer l'erreur, contrairement à un `false`.
- **Coût :** trois petites classes de plus, et des `throws` dans les signatures de `louer` et `restituer`.

### Commit 10 : enum OptionAssurance
- **Problème :** représenter les options d'assurance choisies pour une location, sans risque de faute de frappe.
- **Solution :** une énumération (même raisonnement que `Gamme`).
- **Pourquoi :** les valeurs sont fixes et vérifiées à la compilation, et une location pourra en cumuler plusieurs.
- **Coût :** ajouter une assurance demande de modifier l'énumération, et aussi le calcul du prix (voir commit 13).

### Commit 11 : classe Location avec validation et tests
- **Problème :** une location relie un client, un véhicule, une date, une durée et des assurances, et ne doit jamais exister avec des données invalides.
- **Solution :** une classe immuable, avec validation dans le constructeur (même principe que `Vehicule`) et copie défensive du `Set` d'options.
- **Pourquoi :** une `Location` invalide ne peut pas exister, et personne ne peut modifier ses options de l'extérieur (la copie protège l'objet).
- **Coût :** un constructeur à **6 paramètres**, pénible à écrire et facile à mélanger (l'ordre `client, vehicule` compte)


### Commit 12 : louer un vehicule 
- **Problème :** louer un véhicule seulement s'il existe et s'il est disponible, sans jamais le bloquer par erreur.
- **Solution :** `louer` cherche le véhicule (exception `VehiculeIntrouvable`), vérifie la disponibilité (exception `VehiculeIndisponible`), crée la `Location` **avant** de marquer le véhicule loué.
- **Pourquoi :** si les données sont invalides (durée de 0 jour), la création de la `Location` échoue et le véhicule reste disponible. Un test le prouve. Les locations en cours sont rangées par immatriculation dans une `Map`.
- **Coût :** `Agence` fait de plus en plus de choses (enregistrer, louer, bientôt facturer). 


## Étape 3 : Utilisation du pattern Strategy pour calculer les tarifs par gamme et par durée

### Commit 13 : feat : interface PolitiqueTarif et TarifEconomique

- **Problème :** le calcul du prix nécessite un `switch` ou plusieurs `if/else` selon la gamme dans `Facturation`. Chaque nouvelle gamme oblige à modifier ce code, ce qui va à l'encontre du principe OCP.
- **Solution :** création d'une interface `PolitiqueTarif` avec une seule méthode `calculer(int nbJours)`, ainsi qu'une première classe `TarifEconomique` qui l'implémente (40 par jour, sans réduction).
- **Pourquoi :** c'est le pattern **Strategy** : chaque règle de calcul devient un objet interchangeable derrière la même interface. On sépare ce qui change (la règle de prix) de ce qui ne change pas (louer, restituer et facturer).
- **Bonnes pratiques :** ségrégation des interfaces (ISP), inversion des dépendances (DIP) et ouverture à l'extension sans modification du code existant (OCP). L'annotation `@FunctionalInterface` permet également d'utiliser des expressions lambda pour les tests.
- **Coût :** une interface et une classe par variante de tarif, au lieu d'un `switch` ou de plusieurs `if/else`.

### Commit 14 : feat : TarifStandard et TarifLuxe avec tests
- **Problème :** les deux autres gammes ont une réduction qui dépend de la durée (Standard : −10 % dès 7 jours ; Luxe : −15 % dès 5 jours).
- **Solution :** deux classes, `TarifStandard` et `TarifLuxe`, qui implémentent `PolitiqueTarif`. Le prix par jour, le seuil et le coefficient de réduction sont des constantes `private static final` de chaque classe. Les trois tests demandés (120, 441, 637,5) sont complétés par deux tests aux limites : Standard à 6 jours (420, pas de réduction) et Luxe à 4 jours (600).
- **Pourquoi :** les tests aux limites vérifient le « dès 7 jours » et le « dès 5 jours » : une erreur `>` au lieu de `>=` serait détectée. Chaque règle de prix est maintenant isolée et testable sans aucune `Agence`, aucun `Client`, aucun `Vehicule`.
- **Coût :** les classes `TarifStandard` et `TarifLuxe` se ressemblent (même structure, seules les constantes changent). On accepte cette petite duplication pour garder deux classes très simples. Une classe mère commune serait possible, mais ajouterait de l'héritage pour peu de gain.

### Commit 15 : refactor : Facturation utilise les politiques de tarif (suppression du switch)
- **Problème :** `Facturation` contient encore le `switch` et les prix en dur.
- **Solution :** `Facturation` reçoit dans son constructeur une `Map<Gamme, PolitiqueTarif>` et demande le prix de base à la politique de la gamme du véhicule. Le `switch` disparaît. Si une gamme n'a pas de politique, on lève une `IllegalStateException` avec un message clair (un test le vérifie). Les quatre tests de facturation de l'étape 2 sont conservés tels quels : seule la création de `Facturation` change.
- **Pourquoi :** c'est un vrai refactoring : le comportement ne change pas, seule la structure change. Les tests de l'étape 2, restés verts, le prouvent. `Map.copyOf` fait une copie non modifiable : personne ne peut changer les tarifs de l'extérieur après la construction. `Facturation` ne connaît que l'interface `PolitiqueTarif`, jamais `TarifLuxe` ni les autres classes concrètes.
- **Gain :** ajouter une gamme (par exemple Utilitaire) = une nouvelle classe de tarif et une ligne dans l'assemblage. Aucune modification de `Facturation`.
- **Coût :** il faut penser à déclarer chaque gamme dans l'assemblage : si on l'oublie, l'erreur n'arrive qu'à l'exécution (d'où l'exception et son test). Les `if` des assurances sont toujours là : c'est l'objet de l'étape 4.

### Commit 16 : feat : Main assemble les tarifs
- **Problème :** quelqu'un doit décider quelle politique correspond à quelle gamme, sans que ce soit `Facturation`.
- **Solution :** une classe `Main` qui construit la `Map<Gamme, PolitiqueTarif>` (une `EnumMap`), crée `Facturation` et `Agence`, puis déroule une petite démonstration : enregistrer, louer, restituer, afficher le montant.
- **Pourquoi :** tous les `new` des classes concrètes sont regroupés dans un seul endroit, `Main`. Le reste du code ne dépend que d'interfaces et reste donc facile à tester et à modifier. Une `EnumMap` est une `Map` spécialisée pour les énumérations (rapide, ordre des gammes respecté).
- **Coût :** un assemblage à maintenir à la main. Chaque nouvelle gamme demande une ligne ici. C'est un coût assumé : une seule ligne, dans un seul fichier.

## Étape 4 : Decorator, assurances cumulables au jour

### Commit 17 : feat : interface Facturable et LocationDeBase
- **Problème :** il faut un point de départ commun pour « quelque chose qui a un montant », afin que les assurances puissent venir s'ajouter dessus l'une après l'autre.
- **Solution :** une interface `Facturable` avec deux méthodes, `montant()` et `nbJours()`, et une classe `LocationDeBase` qui calcule le montant avec une `PolitiqueTarif` (sans aucune assurance). `nbJours()` est dans l'interface car chaque assurance facture « par jour » : elle doit pouvoir lire la durée de l'objet qu'elle enveloppe.
- **Pourquoi :** c'est la base du pattern **Decorator** : l'objet de base et les décorateurs (étape suivante) partagent la même interface, donc on peut les empiler sans que le code appelant s'en préoccupe. Le test avec une lambda (`nbJours -> 10.0 * nbJours`) montre au passage la souplesse de `Strategy`.
- **Coût :** une interface et une classe de plus. Pour l'instant `LocationDeBase` n'est pas encore utilisée par `Facturation`.

### Commit 18 : feat : assurances Vol, Bris de glace et Tous risques (Decorator)
- **Problème :** les assurances sont facultatives et cumulables. Par héritage, il faudrait une sous-classe par combinaison : avec 3 assurances, 8 combinaisons (aucune, Vol, Bris, Tous risques, Vol + Bris, Vol + Tous risques, Bris + Tous risques, les trois). Une 4e assurance doublerait ce nombre (16).
- **Solution :** une classe abstraite `Assurance` qui implémente `Facturable` et contient un autre `Facturable` (l'objet qu'elle enveloppe). Son `montant()` est celui de l'objet enveloppé plus `prixParJour() × nbJours()`. Les trois classes `AssuranceVol` (8), `AssuranceBrisDeGlace` (4) et `AssuranceTousRisques` (15) ne redéfinissent que `prixParJour()`. Cinq tests : une assurance (144), cumul Vol + Bris de glace (156), ordre sans importance, les trois assurances (201), refus d'un élément absent.
- **Pourquoi :** c'est le pattern **Decorator** : chaque assurance « enveloppe » le calcul précédent et ajoute le sien. Pour 3 assurances, il y a 3 classes au lieu de 8, et n'importe quelle combinaison se compose à l'exécution : `new AssuranceTousRisques(new AssuranceVol(base))`. La classe abstraite évite de recopier trois fois la même logique : seul le prix change.
- **Coût :** une chaîne d'objets est plus difficile à déboguer qu'un calcul dans une seule méthode : pour comprendre un montant, il faut suivre les appels d'enveloppe en enveloppe. Il y a aussi un niveau d'héritage de plus (`Assurance`).

### Commit 19 : refactor : Facturation compose les assurances avec les decorateurs
- **Problème :** les classes `Assurance...` existent mais `Facturation` ajoute toujours les prix avec trois `if` et des nombres en dur (8, 4, 15).
- **Solution :** `Facturation` crée une `LocationDeBase` avec la politique de la gamme, puis l'enveloppe avec `AssuranceVol`, `AssuranceBrisDeGlace` ou `AssuranceTousRisques` selon les choix de la `Location`. Elle renvoie `facturable.montant()`. Les prix des assurances ne sont plus dans `Facturation`, mais dans chaque classe d'assurance. Un test de plus : Standard 7 jours avec les trois assurances (630). `Main` affiche maintenant deux locations (156 et 546) : c'est la démo de 2 minutes.
- **Pourquoi :** le refactoring ne change aucun résultat. Les cinq tests de facturation écrits plus tôt le prouvent, et le montant des assurances est maintenant testé en un seul endroit.
- **Coût / limite restante :** il reste trois `if` dans `Facturation`, car `Location` mémorise toujours trois booléens. Ajouter une assurance demande donc encore de toucher `Location`, `Agence.louer` et `Facturation`. On règle ce point à l'étape 5 : `Location` mémorisera directement la liste des assurances choisies.

## Corrections après la fusion des branches
### Commit 20 : restituer un vehicule
- **Problème :** `restituer` était annoncée par le README et appelée par `Main`, mais on a oublié de l'écrire.
- **Solution :** `restituer(immatriculation)` retire la location en cours, libère le véhicule et la renvoie pour la facturation.
- **Pourquoi :** si le véhicule est inconnu ou n'est pas loué, on lève une exception avant toute modification (un `remove` sur une clé absente ne change rien), donc l'état reste cohérent.
- **Coût :** `Agence` ne fa cture pas : c'est `Facturation` qui calcule le prix, à partir de la location renvoyée.
- **Bonnes pratiques :** responsabilité unique (`Agence` gère l'état, `Facturation` gère les prix), une exception distincte par cause.

### Commit 21 : Facturation et Main utilisent la Location de reference
- **Problème :** après la fusion, deux modèles de `Location` coexistaient : le dépôt avait la durée et un `Set` d'options, mais `Facturation` et `Main` attendaient des booléens (`avecVol()`...). Le projet ne compilait plus.
- **Solution :** on garde un seul modèle, celui de `Location` (durée et `Set<OptionAssurance>`), et on adapte `Facturation` et `Main`.
- **Pourquoi :** avec un `Set`, ajouter une assurance n'oblige plus à ajouter une méthode `avecX()` dans `Location`. Il y a une seule source de vérité.
- **Coût :** `Facturation` garde un `if` par assurance. On les remplacera lors du refactoring du Decorator.
- **Bonnes pratiques :** un seul modèle de données (pas de doublon), `Location` n'a plus une méthode par assurance (OCP).

### Commit 22 : suppression des exceptions dupliquees
- **Problème :** trois exceptions existaient à la fois dans `src/main` et dans `src/test` (ajoutées par erreur dans les tests), avec même un message différent pour `VehiculeIndisponibleException`. Résultat : erreur « duplicate class » à la compilation.
- **Solution :** on supprime les copies de `src/test`.
- **Pourquoi :** une classe de production ne doit être définie qu'une seule fois, et le code de test ne redéfinit pas celui de production.
- **Bonnes pratiques :** pas de duplication, séparation entre code de production et code de test.

### Commit 23 : tests de louer et restituer
- **Problème :** `louer` n'avait aucun test, et `restituer` n'existait pas.
- **Solution :** 7 tests : location réussie, véhicule inconnu, véhicule déjà loué, durée invalide, restitution réussie, véhicule non loué, véhicule inconnu à la restitution.
- **Pourquoi :** le test « durée invalide » prouve qu'une demande erronée ne bloque pas le véhicule (la `Location` est créée avant de marquer le véhicule loué). Le test de restitution prouve que le véhicule redevient louable.
- **Bonnes pratiques :** un comportement par test, tests indépendants (`@BeforeEach`), chaque exception métier testée.

## Étape 5 : Builder, construction de Location

### Commit 24 : Location.Builder avec tests
- **Problème :** le constructeur de `Location` a 6 paramètres de types proches (`client`, `vehicule`, `dateDebut`, `dureeJours`...). Il est facile de mélanger l'ordre et il faut toujours passer `Set.of()` quand il n'y a pas d'assurance.
- **Solution :** une classe interne `Location.Builder` avec une méthode par champ (chaque méthode renvoie le builder, pour enchaîner les appels) et une méthode `build()`. Sans options, la location n'a aucune assurance par défaut.
- **Pourquoi :** l'appel nomme chaque valeur (`.dureeJours(3)`), on ne peut plus inverser deux paramètres sans le voir. La validation reste dans le constructeur de `Location` : `build()` la déclenche, donc il n'y a qu'un seul endroit où les règles sont écrites.
- **Coût :** une classe interne de plus (une quarantaine de lignes) pour construire un seul objet.
- **Bonnes pratiques :** interface fluide (lisibilité), valeur par défaut sûre (aucune assurance), validation centralisée (une seule source de vérité).

### Commit 25 : Agence.louer utilise le Builder
- **Problème :** `Agence.louer` appelait le constructeur à 6 paramètres.
- **Solution :** elle construit la `Location` avec le Builder, une valeur nommée par ligne.
- **Pourquoi :** l'ordre des paramètres ne compte plus, et le code se lit comme une phrase. Les 7 tests de `louer` et `restituer` passent sans modification : le comportement est identique.
- **Coût :** le code est plus long (7 lignes au lieu d'une), mais plus clair.
- **Bonnes pratiques :** refactoring sans changer le comportement.

### Commit 26 : les tests creent les Location avec le Builder
- **Problème :** `LocationTest` répétait le constructeur à 6 paramètres dans 7 appels, avec des `null` ou des valeurs en dur difficiles à relire.
- **Solution :** une méthode d'aide `locationValide()` renvoie un builder déjà rempli avec des valeurs correctes. Chaque test ne modifie que le champ qu'il vérifie (`.dureeJours(0)`, `.client(null)`).

### Commit 27 : constructeur de Location prive
- **Problème :** tant que le constructeur est public, rien n'empêche de contourner le Builder, et les deux manières de créer une `Location` coexistent.
- **Solution :** le constructeur devient `private`. Seul le Builder (classe interne) peut l'appeler.
- **Pourquoi :** il n'y a plus qu'une seule façon de créer une location, donc une seule façon lisible. Une `Location` reste forcément valide, car la validation est dans ce constructeur.
- **Coût :** on ne peut plus écrire `new Location(...)` : il faut passer par `Location.builder()`.
- **Bonnes pratiques :** encapsulation (le constructeur n'est plus exposé), une seule façon de faire les choses, immutabilité conservée (champs `final`).


## Étape 6 : Facade et console

### Commit 28 : AgenceException, classe mere des erreurs metier
- **Problème :** quatre exceptions métier indépendantes. La console devrait écrire quatre `catch` pour afficher un simple message d'erreur.
- **Solution :** une classe mère abstraite `AgenceException`, dont héritent les quatre exceptions.
- **Pourquoi :** la console attrape `AgenceException` d'un seul coup, mais le code qui veut distinguer une cause (véhicule introuvable, déjà loué...) peut toujours attraper l'exception précise. La classe est abstraite : on ne crée jamais une erreur « générique ».
- **Coût :** une classe de plus, et un lien d'héritage à connaître.
- **Bonnes pratiques :** substitution de Liskov (chaque exception peut remplacer sa mère), hiérarchie d'exceptions cohérente, pas de répétition de `catch`.

### Commit 29 : AgenceFacade et Facture
- **Problème :** pour restituer et facturer, le code appelant doit connaître deux classes (`Agence` puis `Facturation`) et les enchaîner dans le bon ordre. `Main` le faisait à la main, et la console aurait dû le refaire.
- **Solution :** une Facade `AgenceFacade` offre trois opérations simples (enregistrer, louer, restituer). `restituer` libère le véhicule, demande le prix à `Facturation` et renvoie une `Facture` (la location et le montant).
- **Pourquoi :** la console ne dépend que d'une classe, et l'enchaînement `restituer` puis `calculerMontant` est écrit une seule fois. La Facade ne contient aucune règle métier : elle délègue. `Agence` et `Facturation` restent indépendantes l'une de l'autre.
- **Coût :** une couche de plus, avec des méthodes qui se contentent de déléguer. Elle ne doit pas devenir un fourre-tout (on n'y met aucun calcul).
- **Décision de conception mise à jour :** la classe `Facture` revient (deux champs). Elle permet à la console d'afficher le détail de la facturation sans connaître `Facturation`.
- **Bonnes pratiques :** SRP (la Facade orchestre, elle ne calcule pas), inversion des dépendances (`Agence` et `Facturation` lui sont données par le constructeur), validation des dépendances (échec si une est absente), objet `Facture` immuable.


### Commit 30 : feat : interface graphique avec Swing
- **Problème :** l'application ne s'utilisait qu'à travers le code de `Main`, ce qui ne permet pas de montrer facilement les fonctionnalités.
- **Solution :** une classe `AgenceGUI` en Swing qui affiche la flotte et permet d'ajouter, louer, restituer et facturer un véhicule.
- **Pourquoi :** Swing est inclus dans le JDK, donc aucune dfeat : interface graphique avec Swingépendance à ajouter. L'interface passe par `AgenceFacade` pour les opérations et par `Facturation` pour les prix, sans modifier les classes existantes.
- **Coût :** l'interface garde sa propre liste des véhicules et des locations en cours, car `Agence` ne les fournit pas. Les noms et prix des assurances sont répétés dans les libellés. Pas de tests automatiques pour l'interface, et les données sont perdues à la fermeture.
