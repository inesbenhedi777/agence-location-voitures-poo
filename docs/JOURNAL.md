# Journal de bord

Pour chaque choix, on explique : le problème rencontré, la solution choisie, pourquoi on l'a choisie et ce que cela coûte.

## Étape 1 : Modèle et enregistrement d'un véhicule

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