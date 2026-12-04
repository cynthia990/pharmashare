# PharmaShare

Backend pédagogique de PharmaFacile, PROFACILE SRL. Java 25, Spring Boot 4.1.2, Maven Wrapper 3.9.16.

## Sprint 3 : socle prêt pour les étudiants

Les quatre [services métier guidés](docs/services-sprint-3.md) sont définis par des interfaces dans `domain.service` et des classes `Impl` dans `domain.service.impl`. Chaque méthode contient des TODO numérotés reliant le scénario UML aux opérations à implémenter. Les DTO d’entrée sont dans `rest.dto.request`.

Le [guide PHARMA-19](docs/sprint-3-socle.md) explique le démarrage local, la connexion JWT, les comptes fictifs, les rôles et les contrôles de propriété à utiliser dans les services. Le [fichier HTTP](docs/sprint-3.http) permet de tester le socle. La [checklist PHARMA-20](docs/recette-sprint-3.md) prépare la recette collective du 18 décembre.

```powershell
.\mvnw.cmd verify
.\scripts\start-local.ps1
```

Configurer `JAVA_HOME` vers un JDK 25. Le mode local génère ses secrets dans `.local/`, ignoré par Git, et utilise une base H2 persistante. L’API démarre sur `http://127.0.0.1:8080`. Les endpoints métier des quatre étudiants restent à implémenter ; le socle fournit `/api/health`, `/api/auth/login` et `/api/auth/me`.

## Organisation

```text
domain/
  src/main/java/be/profacile/pharmashare/domain/
    model/          entités JPA et énumérations du sprint 2
    repository/     interfaces Spring Data et comptes du socle
    service/        services métier à compléter au sprint 3
    security/       identité et autorisations partagées
  src/test/java/be/profacile/pharmashare/domain/
    repository/     tests complets fournis aux étudiants
    support/        infrastructure de test fournie
rest/
  src/main/java/be/profacile/pharmashare/rest/dto/
    request/        DTO de requête métier à compléter
    response/       DTO de réponse métier à compléter
  auth/             connexion, identité et DTO du socle
bootstrap/          démarrage HTTP, JWT, migrations et données locales
docs/sprint-2.md    consignes détaillées et contrat des champs
```

Le module bootstrap dépend de rest, qui dépend de domain. Cette organisation suit le choix pédagogique de placer les entités JPA et les repositories Spring Data dans domain. La séparation entre modèle métier pur et entités de persistance pourra être étudiée ensuite lors du travail sur les ports et adaptateurs de l'architecture hexagonale.

## Exécuter les exercices

Installer un JDK 25 et sélectionner ce JDK dans IntelliJ pour le projet, Maven et les tests. Importer le pom.xml racine comme projet Maven.

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean test-compile
.\mvnw.cmd -pl domain test -Dtest=MedicamentRepositoryTest
.\mvnw.cmd verify
```

Sous Linux et macOS, utiliser `sh mvnw`.

Les quatre contributions JPA du sprint 2 sont réunies sur cette branche. Les tests fournis inspectent les champs et annotations au moment de l'exécution et restent inchangés. Le bouton Play dans IntelliJ permet de les exécuter individuellement.

Les tests vérifient ensuite les annotations JPA, les types, les accesseurs, l'héritage des repositories, la sauvegarde et la relecture sur H2 ainsi que les méthodes de recherche. La base de test est créée et détruite pour chaque exercice. H2 ne remplace pas une validation PostgreSQL avant déploiement.

Les étudiants implémentent les fichiers de leur mission et conservent les tests fournis. Une modification des critères de test nécessite la revue du dirigeant.

## Répartition du sprint

| Étudiant | Entité et repository | Test à exécuter |
| --- | --- | --- |
| Cynthia | Medicament, MedicamentRepository | MedicamentRepositoryTest |
| Jordan | Pharmacie, PharmacieRepository | PharmacieRepositoryTest |
| Idriss | Lot, EtatLot, LotRepository | LotRepositoryTest |
| Florent | Partenaire, PartenaireRepository | PartenaireRepositoryTest |

Les [contrats détaillés](docs/sprint-2.md) précisent tous les champs, les annotations attendues, les recherches et les critères de livraison. Le périmètre de ce sprint porte sur quatre entités principales issues des diagrammes. Les autres entités seront ajoutées avec leurs propres exercices.

## Validation et livraison

Chaque étudiant crée une branche `feature/<prenom>-jpa` depuis `develop`, exécute son test puis ouvre une pull request vers `develop`. Les contributions sont intégrées progressivement dans `develop`. La branche `main` contient la base fournie pour ce sprint. Le dirigeant relit avant fusion. Le test de persistance du lot nécessite les entités Medicament et Pharmacie complétées. Les trois autres exercices peuvent être validés indépendamment.

La CI distingue « Squelette technique » et « Exercices métier ». Le premier vérifie la compilation et le démarrage Spring Boot. Le second reste rouge tant que les exercices sont incomplets. Les rapports sont conservés sept jours.

Le fichier CODEOWNERS désigne le compte profacile pour la revue des tests et des fichiers de configuration. Une protection bloquante de main reste à configurer dans GitHub.

Pour vérifier uniquement le squelette technique

```powershell
.\mvnw.cmd -pl bootstrap -am test -Dtest=PharmaShareApplicationTest "-Dsurefire.failIfNoSpecifiedTests=false"
```

Le bootstrap utilise actuellement le mode sans serveur HTTP. Les contrôleurs, DTO, services et la configuration PostgreSQL seront réalisés dans les exercices suivants.

Sources de versions consultées le 19 novembre 2026

- [Spring Boot](https://spring.io/projects/spring-boot/)
- [Compatibilité Java et Maven](https://docs.spring.io/spring-boot/system-requirements.html)
- [Maven](https://maven.apache.org/download.cgi)
- [Java et support](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)

Les DTO et mappers sont dans `rest`. Lire [le guide services et tests](docs/services-sprint-3.md) : le build standard valide la référence ; `-Pexercices-services` active les contrats métier à faire passer avant de terminer son ticket.
