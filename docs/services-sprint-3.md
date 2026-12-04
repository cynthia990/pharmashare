# Sprint 3 — Interfaces et services à implémenter

Le contrat indique **ce que l’application doit faire**. La classe `Impl` indiquera **comment elle le fait**. Le contrôleur injecte l’interface ; Spring fournit son implémentation annotée `@Service`.

```text
rest/controller → domain/service/XxxService (interface)
                          ↑ implémenté par
                 domain/service/impl/XxxServiceImpl
                          ↓
                    repositories → base
```

## Répartition et méthodes

Tous les chemins ci-dessous sont dans le module `domain`, sous le package `be.profacile.pharmashare.domain`.

| Étudiant / ticket | Interface dans `service` | Classe dans `service.impl` | Méthodes à réaliser |
| --- | --- | --- | --- |
| Cynthia — PHARMA-15 | `MedicamentService` | `MedicamentServiceImpl` | `rechercher`, `consulter`, `creer` |
| Jordan — PHARMA-16 | `PharmacieService` | `PharmacieServiceImpl` | `rechercher`, `consulter`, `modifier` |
| Idriss — PHARMA-17 | `LotService` | `LotServiceImpl` | `creer`, `rechercherParPharmacie`, `consulter` |
| Florent — PHARMA-18 | `PartenaireService` | `PartenaireServiceImpl` | `rechercher`, `creer`, `modifierHabilitation` |

Chaque méthode d’implémentation contient des **TODO numérotés dans l’ordre du scénario**, puis une `UnsupportedOperationException`. Remplacer les TODO par son code et supprimer cette exception lorsque la méthode fonctionne. Une liste vide ou `null` retournés artificiellement ne constituent pas une implémentation.


## Retrouver l’analyse UML dans le code

Les consignes traduisent le périmètre des tickets et de [sprint-2.md](sprint-2.md). Les confronter aux diagrammes et scénarios du sprint 1 ; les intitulés d’étapes servent de grille de lecture et ne sont pas des numéros ou citations de diagrammes versionnés dans ce dépôt.

| Support d’analyse | Question à se poser | Traduction dans le service |
| --- | --- | --- |
| Cas d’utilisation et scénario nominal | Quel résultat l’acteur veut-il obtenir ? | Une méthode qui accomplit cette action |
| Diagramme d’activité | Quelles actions, décisions et branches alternatives ? | Ordre des contrôles et opérations dans les TODO |
| Diagramme de séquence | Qui appelle qui et avec quelles données ? | Contrôleur → service → repositories et entités |
| Diagramme d’états | Quel état initial ? Quelles transitions sont autorisées ? | État `A_COMPLETER` fixé par le serveur pour un nouveau lot ; opérations de transition à spécifier ensuite |
| Diagramme de classes | Quels attributs, relations et types ? | DTO, construction des entités et chargement de leurs références |
| Scénarios d’erreur | Que faire si l’acteur ou les données ne conviennent pas ? | Exceptions métier et tests de refus |

Il n’y a pas un service par diagramme. Une méthode réalise un cas d’utilisation ou une opération cohérente de celui-ci ; plusieurs documents peuvent décrire le même comportement.

### Exemple de lecture : création d’un lot

1. **Acteur et autorisation** : le compte connecté peut-il agir sur cette pharmacie ? Appeler `AutorisationPharmacie.verifier`.
2. **Préconditions** : retrouver la pharmacie et le médicament via leurs repositories. Refuser une référence absente.
3. **Décisions métier** : contrôler le numéro, la date renseignée, la quantité et les prix avant toute sauvegarde.
4. **Relations** : associer le lot aux entités chargées ; ne pas construire de fausses références à partir d’identifiants client.
5. **État initial** : fixer `EtatLot.A_COMPLETER` côté serveur.
6. **Persistance** : sauvegarder dans la transaction puis retourner l’entité à convertir en DTO.

Le seuil de durée restante avant péremption n’est pas encore spécifié. Une date future est nécessaire pour une proposition future ; la création actuelle correspond à un brouillon. Ne pas inventer un seuil de 30 jours ou d’un an dans cette méthode.

Autre convention explicite : la création d’un partenaire initialise `habilite=false`, l’habilitation ADMIN ayant sa propre méthode. Comparer cette convention au scénario d’analyse et signaler un éventuel désaccord à l’encadrant avant de coder autrement.

## Règles communes

- Injecter les dépendances par le constructeur : elles sont déjà déclarées dans les classes `Impl`.
- Garder les interfaces sans `@Service` ; l’annotation appartient aux implémentations.
- Conserver `@Transactional(readOnly = true)` sur les implémentations et `@Transactional` sur leurs méthodes d’écriture.
- Utiliser `CompteConnecte` provenant de `@AuthenticationPrincipal`. Ne jamais accepter un rôle ou une identité libre dans un DTO.
- Contrôler les droits dans le service, même si le filtre REST effectue déjà une partie des vérifications.
- Lever les exceptions métier partagées : accès interdit, ressource introuvable, conflit métier. Les entrées invalides peuvent lever `IllegalArgumentException`.
- Retourner une liste vide pour une recherche sans résultat, et une erreur pour la consultation d’une ressource précise absente.
- Conserver les contraintes SQL, même après un contrôle préalable dans le service.
- Mapper les résultats en DTO avant réponse HTTP ; ne pas sérialiser les entités JPA directement.
- Pour le PATCH d’une pharmacie, un champ absent ou `null` conserve sa valeur ; ne pas modifier la date de publication du stock.

## Services du socle déjà terminés

Pour appliquer la même séparation, les services existants sont aussi découpés sans supprimer leur logique :

| Contrat conservé | Implémentation opérationnelle |
| --- | --- |
| `domain.security.AuthentificationService` | `domain.service.impl.AuthentificationServiceImpl` |
| `domain.security.AutorisationPharmacie` | `domain.service.impl.AutorisationPharmacieImpl` |
| `bootstrap` : `security.JwtEmissionService` | `service.impl.JwtEmissionServiceImpl` |

Ces services restent fonctionnels et testés. Ne pas les remplacer par des TODO. Les consommateurs injectent toujours les contrats ; le port REST `EmissionJeton` reste compatible avec l’émission JWT.

## Comment vérifier son travail

1. Écrire un test unitaire du scénario nominal avec les repositories simulés.
2. Implémenter les étapes de la méthode correspondante.
3. Ajouter les variantes : référence absente, valeur invalide, doublon ou accès interdit selon le cas.
4. Vérifier qu’aucune sauvegarde n’a lieu lorsque l’action est refusée.
5. Réaliser ensuite DTO, mapper, contrôleur et tests HTTP de son ticket.
6. Exécuter `./mvnw.cmd verify`, puis ouvrir une PR vers `develop` depuis une branche `feature/PHARMA-XX-prenom-api`.

La compilation et les tests existants peuvent être verts alors que les quatre services métier contiennent encore leurs TODO : cela valide la non-régression du socle, pas l’achèvement des tickets étudiants. Les nouveaux tests métier doivent réellement appeler les méthodes à réaliser.

## Parcours simplifié : les DTO directement dans les services

`JSON → Request DTO → Mapper → Service → Repository`

Les DTO d’entrée se trouvent dans `domain.dto.request`. Ils sont partagés : le contrôleur reçoit ce même type avec `@RequestBody @Valid`, puis le transmet directement à la méthode du service. Il n’y a aucun objet d’entrée supplémentaire à construire.

Le mapper convertit les DTO en entités et les entités en DTO de réponse lorsque nécessaire. Il ne valide pas les droits et n’appelle pas les repositories. Dans une écriture, le service contrôle les droits, charge les références et utilise le mapper pour les champs autorisés avant de sauvegarder. La position du mapper dépend donc du sens de conversion ; le schéma ci-dessus présente les responsabilités, pas un appel supplémentaire obligatoire avant chaque service.

Le module `rest` dépend de `domain`. Les services utilisent `domain.dto.request`, jamais `rest.dto.request` : aucun cycle Maven ni nouveau module. Les DTO de réponse et les mappers REST existants restent dans `rest`. Les champs d’identité, rôles, états initiaux et horodatages serveur ne doivent pas être acceptés librement dans le DTO.

Pour compléter un service : recevoir le DTO, contrôler les règles décrites dans les TODO, mapper les champs autorisés vers l’entité, associer les références chargées, puis appeler le repository. Le mapper de sortie produit la réponse sans exposer le graphe JPA ni les secrets.
