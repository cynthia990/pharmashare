# PHARMA-19 — Socle REST et sécurité JWT

## Démarrer sur son poste

Prérequis : Git, accès au dépôt, JDK 25 et PowerShell. Le wrapper fournit Maven 3.9.16 ; le premier lancement télécharge les dépendances.

```powershell
git fetch origin
git switch codex/PHARMA-19-socle-jwt
$env:JAVA_HOME = 'C:\chemin\vers\jdk-25'
.\mvnw.cmd verify
.\scripts\start-local.ps1
```

La branche est proposée en pull request vers `develop`. Après fusion par l’encadrant, les étudiants mettront leur branche à jour depuis `develop` ; ne pas recopier tous ces fichiers dans chaque fonctionnalité.

Le script génère une clé de signature et trois mots de passe dans `.local/`, dossier ignoré par Git. Il démarre une base H2 persistante locale et l’API sur `http://127.0.0.1:8080`. Les secrets restent identiques aux redémarrages et les comptes existants ne sont pas réinitialisés.

| Compte fictif | Rôle | Mot de passe local |
| --- | --- | --- |
| `admin@example.invalid` | ADMIN | `.local/admin-password.txt` |
| `pharmacie1@example.invalid` | PHARMACIE, officine A | `.local/pharmacie1-password.txt` |
| `pharmacie2@example.invalid` | PHARMACIE, officine B | `.local/pharmacie2-password.txt` |

Chaque étudiant utilise ses propres fichiers locaux. Ne pas envoyer les mots de passe ou la clé JWT sur GitHub, Jira ou Teams. Le script peut aussi préparer les variables sans démarrer le serveur : `.\scripts\start-local.ps1 -PrepareOnly`.

## Connexion et identité

1. `GET /api/health` retourne `{"status":"UP"}` sans authentification.
2. `POST /api/auth/login` reçoit `email` et `motDePasse` ; la vérification utilise BCrypt.
3. La réponse contient `accessToken`, `tokenType: Bearer` et `expiresIn: 900` secondes.
4. Envoyer ensuite `Authorization: Bearer <accessToken>`.
5. `GET /api/auth/me` retourne l’identifiant du compte, l’email, le rôle et `pharmacieId`. Aucun hash de mot de passe n’est retourné.

Le JWT utilise HS256 avec une clé serveur d’au moins 32 octets aléatoires. Le serveur vérifie la signature, l’expiration, l’émetteur `pharmashare` et l’audience `pharmashare-api`. Son `sub` est un UUID immuable de compte. Les droits et la pharmacie sont relus en base à chaque requête ; un compte désactivé ne peut donc plus utiliser un ancien jeton. L’API est sans session et sans cookie d’authentification.

Le client ne choisit ni son rôle ni sa pharmacie dans la requête de connexion. Il n’existe pas d’endpoint d’inscription ou de création libre d’un compte ADMIN. Après expiration, se reconnecter ; aucun refresh token n’est fourni dans ce socle.

Pour une démonstration rapide avec PowerShell, sans copier les secrets dans l’historique des commandes :

```powershell
$connexion = @{
    email = 'pharmacie1@example.invalid'
    motDePasse = (Get-Content .local/pharmacie1-password.txt -Raw).Trim()
} | ConvertTo-Json
$sessionPharma = Invoke-RestMethod -Method Post `
    -Uri 'http://127.0.0.1:8080/api/auth/login' -ContentType 'application/json' -Body $connexion
$entetesPharma = @{ Authorization = "Bearer $($sessionPharma.accessToken)" }
Invoke-RestMethod -Uri 'http://127.0.0.1:8080/api/auth/me' -Headers $entetesPharma
```

Ne pas afficher ou partager `$sessionPharma` : il contient le jeton. Les [requêtes HTTP](sprint-3.http) fournissent les mêmes parcours pour IntelliJ ou un client HTTP.

## Contrat commun pour les étudiants

`domain` contient `Compte`, `CompteRepository`, `CompteConnecte`, `AuthentificationService` et `AutorisationPharmacie`. Il ne dépend ni de JWT ni de HTTP. `rest` contient DTO, mapper, contrôleurs et gestion d’erreurs. `bootstrap` fournit BCrypt, émission/vérification JWT, filtre Spring Security, migrations et données locales.

Le compte est une nouvelle entité technique du socle ; il ne remplace aucune des quatre entités métier. Un compte PHARMACIE référence obligatoirement une pharmacie. ADMIN n’est pas rattaché à une officine.

### Récupérer l’identité authentifiée

Dans un contrôleur REST :

```java
public PharmacieResponse modifier(
        @PathVariable Long id,
        @Valid @RequestBody PharmacieUpdateRequest request,
        @AuthenticationPrincipal CompteConnecte compte) {
    return mapper.toResponse(service.modifier(id, mapper.toCommande(request), compte));
}
```

`CompteConnecte` est construit par le serveur après vérification du JWT. Ne pas le recevoir dans le corps JSON.

### Contrôler le propriétaire dans le service métier

Injecter `AutorisationPharmacie`, puis appeler :

```java
autorisationPharmacie.verifier(compte, pharmacieId);
```

Cette méthode autorise le compte propriétaire ou ADMIN ; elle lève `AccesInterditException` sinon. Pour `GET /api/lots/{id}`, charger le lot puis vérifier **la pharmacie du lot**, et non un identifiant fourni librement par le client.

En complément, un contrôleur peut utiliser :

```java
@PreAuthorize("@accesPharmacie.autorise(authentication, #id)")
```

Le contrôle métier dans le service reste nécessaire si ce service peut être appelé autrement que par ce contrôleur. Aucun endpoint métier de modification de profil ou de lots n’est livré par le socle.

### Répartition des règles

| Ticket | À appliquer dans la fonctionnalité |
| --- | --- |
| PHARMA-15 — Cynthia | Recherche et lecture publiques des médicaments ; création réservée ADMIN, doublon CNK en 409 |
| PHARMA-16 — Jordan | Recherche et lecture publiques des profils d’officines ; modification du propriétaire ou ADMIN |
| PHARMA-17 — Idriss | Création et consultation des lots avec contrôle de la pharmacie ; contrôle du médicament, des prix, quantités et états |
| PHARMA-18 — Florent | Création et habilitation réservées ADMIN ; liste authentifiée dans ce socle |

Les règles de filtre restreignent déjà les créations de médicaments et partenaires à ADMIN. Les règles de propriété dépendent des ressources métier : chaque service doit appeler `AutorisationPharmacie`. La permission de lire un profil public de pharmacie ne rend pas sa liste de lots publique.

### Réponses d’erreur communes

| Code | Signification |
| --- | --- |
| 400 | DTO invalide, JSON incorrect, champ inconnu ou identifiant mal formé |
| 401 | Identifiants incorrects, JWT manquant/invalide/expiré ou compte désactivé |
| 403 | Authentification valide, mais rôle ou propriétaire incorrect |
| 404 | `RessourceIntrouvableException` dans une fonctionnalité livrée |
| 409 | `ConflitMetierException` ou contrainte d’intégrité SQL |

Les erreurs utilisent `application/problem+json`. Ne pas envoyer de hash, clé, jeton, exception SQL ou stacktrace au client. Les DTO de connexion et de jeton masquent leur contenu dans `toString()`.

## Base de données et migrations

La migration Flyway `V1__schema_initial.sql` crée les quatre tables métier et `compte` dans une base vide. Hibernate valide ensuite le schéma (`ddl-auto=validate`). Les migrations ne sont ni nettoyées ni réinitialisées au démarrage.

Le mode local utilise H2, sans installation de PostgreSQL. Pour une base PostgreSQL **vide dédiée à ce prototype**, configurer `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` et `JWT_SECRET_BASE64`, puis démarrer sans le profil `local`. Les données fictives ne sont créées qu’avec ce profil. Une base existante non gérée par Flyway doit être examinée avant adoption ; ne pas activer automatiquement une baseline ni effacer ses tables.

Avant la recette, vérifier aussi les migrations sur PostgreSQL. Les tests H2 du socle ne remplacent pas cette validation.

## Tests et état de livraison

```powershell
.\mvnw.cmd verify
```

Les tests du sprint 2 restent inchangés. Les tests supplémentaires vérifient la connexion réelle, BCrypt, les JWT signés, l’émetteur/audience/expiration, la désactivation, les rôles et les accès à une autre pharmacie. Les migrations tournent aussi dans les tests HTTP ; les clés sont générées en mémoire. Les contrôleurs métier présents dans les tests sont des sondes de sécurité **uniquement sous `src/test`**, pas des implémentations des tickets étudiants.

Vérification du 4 décembre 2026 : `mvnw.cmd verify` réussit avec **31 tests, aucun échec ni erreur**. Le script local a également été exécuté : serveur HTTP disponible, connexion ADMIN et PHARMACIE réussie, identité relue avec le JWT émis et réponse 401 sans jeton. La validation PostgreSQL et la recette des quatre fonctionnalités restent à effectuer.

PHARMA-19 est proposé à la revue. PHARMA-20 doit rester ouvert jusqu’à intégration et vérification des quatre fonctionnalités ; utiliser [la checklist de recette](recette-sprint-3.md).

Références : [Spring Security Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), [initialisation et migrations Spring Boot](https://docs.spring.io/spring-boot/how-to/data-initialization.html).
