# PHARMA-20 — Recette et livraison avant le 18 décembre 2026

Responsable de recette : encadrant. Chaque étudiant démontre sa contribution. Le socle PHARMA-19 fournit la connexion et les contrôles partagés ; il ne termine pas les quatre tickets métier.

## Avant la démonstration

- [ ] Fusionner la PR du socle après revue, puis actualiser les branches depuis `develop`.
- [ ] Intégrer PHARMA-15, 16, 17 et 18 après validation individuelle.
- [ ] Exécuter `./mvnw.cmd verify` sur le commit intégré et conserver son identifiant et les rapports.
- [ ] Vérifier Flyway et le démarrage sur une base PostgreSQL de recette vide et dédiée.
- [ ] Vérifier qu’aucun secret ou fichier `.local` n’est suivi par Git.

## Démonstration du socle par l’encadrant

- [ ] Démarrer via `scripts/start-local.ps1` et consulter `/api/health`.
- [ ] Se connecter comme pharmacie et appeler `/api/auth/me`.
- [ ] Montrer un refus 401 sans JWT, puis un refus 403 sur une opération ADMIN avec le compte pharmacie.
- [ ] Montrer qu’une pharmacie ne peut pas modifier le profil ou les lots de l’autre.
- [ ] Redémarrer : les comptes et données locales sont conservés.

## Parcours métier à valider après les livraisons

| Étudiant | Démonstration attendue | État au démarrage du socle |
| --- | --- | --- |
| Cynthia | Créer un médicament en ADMIN ; rechercher son CNK ; refuser un doublon et une création non autorisée | À vérifier après intégration |
| Jordan | Rechercher une pharmacie ; modifier uniquement son profil ; conserver les champs absents du PATCH | À vérifier après intégration |
| Idriss | Créer un lot pour sa pharmacie ; le relire ; refuser quantité/prix invalides et accès à une autre pharmacie | À vérifier après intégration |
| Florent | Créer et habiliter un partenaire en ADMIN ; filtrer les habilités ; refuser le compte pharmacie | À vérifier après intégration |

- [ ] Confirmer que les modifications sont persistées, pas seulement présentes dans la réponse HTTP.
- [ ] Mettre à jour la collection HTTP/Postman avec tous les parcours, sans secrets.
- [ ] Documenter les anomalies restantes dans Jira avant de déclarer la recette terminée.

## Compte rendu

Date : …  
Commit testé : …  
Base utilisée : …  
Tests automatisés : …  
Parcours validés : …  
Anomalies / tickets restants : …  
Décision de l’encadrant : …
