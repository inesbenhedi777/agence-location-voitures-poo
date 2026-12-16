# Agence de location de voitures

## 1. Présentation du projet

Ce projet consiste à créer une application en Java pour gérer une agence de location de voitures.

L'application permettra de gérer les véhicules, les clients, les locations et les factures.

Ce mini-projet est réalisé en binôme dans le cadre du cours de Programmation Orientée Objet (POO).

## 2. Objectifs du projet

L'objectif est de faciliter la gestion des locations de voitures et de calculer automatiquement le prix à payer selon la durée, la gamme du véhicule et les assurances choisies.

## 3. Fonctionnalités principales

L'application propose quatre fonctionnalités :

1. **Enregistrer un véhicule :** ajouter un véhicule avec ses informations.
2. **Louer un véhicule :** choisir un véhicule disponible et l'associer à un client.
3. **Restituer un véhicule :** enregistrer le retour du véhicule et le rendre disponible.
4. **Facturer une location :** calculer le prix total de la location selon la gamme, la durée et les assurances choisies.

## 4. Règles de tarification

### Tarifs des véhicules

| Gamme | Prix par jour | Réduction |
|---|---:|---|
| Économique | 40 DT | Aucune |
| Standard | 70 DT | 10 % à partir de 7 jours |
| Luxe | 150 DT | 15 % à partir de 5 jours |

### Options d'assurance

Les assurances sont facultatives. Elles peuvent être choisies ensemble et leur prix est calculé par jour.

| Assurance | Prix par jour |
|---|---:|
| Vol | 8 DT |
| Bris de glace | 4 DT |
| Tous risques | 15 DT |

## 5. Règles de gestion

- Chaque véhicule possède une immatriculation unique.
- Un véhicule déjà loué ne peut pas être loué une deuxième fois.
- Seuls les véhicules disponibles peuvent être loués.
- Après sa restitution, le véhicule redevient disponible.
- Le prix de la location dépend de la gamme et de la durée.
- Les assurances choisies sont ajoutées au prix total.

## 6. Technologies utilisées

- **Langage :** Java.
- **Version :** JDK 25.
- **Type d'application :** application console.
- **Stockage :** données conservées en mémoire.
- **Outil de gestion du code :** Git et GitHub.
- **Tests :** JUnit.

## 7. Organisation du projet

Le projet est réalisé en binôme et sera développé progressivement en suivant les différentes étapes du mini-projet.

Les principales classes prévues sont :

- `Vehicule`
- `Client`
- `Location`
- `Facture`
