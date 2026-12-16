# Journal de bord

Pour chaque choix : le problème rencontré, la solution, pourquoi, et ce que ça coûte.

## Étape 1 : modèle et enregistrement d'un véhicule

### Commit 2 : feat : Vehicule
- **Problème :** empêcher qu'un véhicule invalide existe (immatriculation vide, gamme absente)
- **Solution :** validation dans le constructeur, et champs final sauf disponible avec une petite méthode privée `exiger` pour ne pas répéter les if.
- **Pourquoi :** un Vehicule incohérent ne peut jamais être créé, donc aucune autre classe n'a besoin de re-vérifier. Seul l'état qui change vraiment (disponible) est modifiable.
  final signifie que la valeur ne pourra plus changer après sa première affectation (une voiture Clio restera Clio ne peut pas devenir BMW!)
- **Coût :** constructeur plus long et ``IllegalArgumentException`` à prévoir chez l'appelant.