# formInetum

Socle d'application Spring Boot en architecture DDD / hexagonale : une API REST et des batchs
Spring Batch sur deux bases Oracle.

- Java 25, Spring Boot 4.1, Spring Batch 6, Hibernate 7
- Couverture de tests controlee : le build echoue sous 80 % (JaCoCo)

## Modules

| Module | Package | Role |
|---|---|---|
| `form-domain` | `fr.inetum.form.domain` | Modele metier pur (builders, regles, ports), aucune dependance technique |
| `form-application` | `fr.inetum.form.application` | Cas d'usage transactionnels |
| `form-infra-jpa` | `fr.inetum.form.infrastructure` | Persistance : 2 datasources Oracle, mapping `orm.xml`, Spring Data, Flyway |
| `form-infra-cos` / `form-infra-http` | | Adaptateurs a venir |
| `form-batch` | `fr.inetum.form.batch` | Jobs Spring Batch |
| `form-exposition` | `fr.inetum.form.exposition` | API REST, Swagger, Actuator |
| `jacoco-report` | | Rapport de couverture agrege |

## Compiler

Adapter `JAVA_HOME` et `MAVEN_HOME` en tete de `build.bat`, puis :

```bat
build.bat           :: compile + tests + controle de couverture
build.bat rapide    :: compile sans tests
```

Les tests n'ont besoin d'aucune base ni de Docker (H2 en mode Oracle).

## Lancer en local (H2, sans Oracle)

Adapter `JAVA_HOME` et `MAVEN_HOME` en tete de `run.bat`, lancer `build.bat` une premiere fois, puis :

- **double-clic** sur `run.bat` : menu `1 - API REST` ou `2 - Batch` (le nom du job est demande) ;
- **ligne de commande** :

```bat
run.bat api                 :: API REST
run.bat batch nomDuJob      :: un job Spring Batch
```

L'API et le batch partagent deux bases H2 (mode Oracle) stockees dans `target\h2` : les donnees sont conservees d'un
lancement a l'autre et remises a zero par `build.bat`.

- API : `http://localhost:8080/swagger-ui.html`, sante : `http://localhost:8080/actuator/health`
- Console H2 : `http://localhost:8080/h2-console` (utilisateur `sa`, mot de passe vide, URL JDBC indiquee dans
  `form-exposition/src/test/resources/application-local.yml`)

Ce mode passe par `mvn spring-boot:test-run` avec le profil `local` : H2 et sa configuration restent dans `src/test`
et ne sont jamais embarques dans les jars livres. Les scripts attendent une touche avant de fermer la fenetre ;
definir `NO_PAUSE=1` pour un lancement automatique.

## Lancer sur Oracle (recette, production)

Les jars produits par `build.bat` se lancent directement, la configuration passant par des variables d'environnement :

```bat
java -jar form-exposition\target\form-exposition-1.0.0-SNAPSHOT.jar
java -jar form-batch\target\form-batch-1.0.0-SNAPSHOT.jar --spring.batch.job.name=nomDuJob
```

| Variable | Role |
|---|---|
| `ORACLE_URL`, `ORACLE_USERNAME`, `ORACLE_PASSWORD` | Base technique (`datasource.technical`) : JPA, Flyway, tables `BATCH_*` |
| `ORACLE_SECONDARY_URL`, `ORACLE_SECONDARY_USERNAME`, `ORACLE_SECONDARY_PASSWORD` | Seconde base (`datasource.secondary`) |
| `SPRING_PROFILES_ACTIVE` | Profils Spring optionnels |
| `SWAGGER_ENABLED` | `false` pour masquer Swagger (production) |

## Base de donnees (Flyway)

| Base | Scripts Oracle (`src/main`) | Scripts H2 de test (`src/test`) | Configuration |
|---|---|---|---|
| Technique | `form-infra-jpa/.../db/migration/oracle` | `.../db/migration/h2` | `spring.flyway.*` |
| Seconde | `form-infra-jpa/.../db/migration-secondary/oracle` | `.../db/migration-secondary/h2` | `flyway.secondary.*` |

Chaque base a sa table d'historique `FLYWAY_SCHEMA_HISTORY_FORM`, distincte d'un eventuel historique existant.

## Exemple de reference : Utilisateur

A reproduire pour chaque nouvelle fonctionnalite :

1. `form-domain` : `Utilisateur` (builder, regles de validite) et le port `UtilisateurRepository`
2. `form-application` : `UtilisateurService` (transactions, regles d'unicite)
3. `form-infra-jpa` : mapping dans `orm.xml`, script Flyway, `SpringDataUtilisateurRepository` (`JpaRepository`)
   enveloppe par l'adaptateur `JpaUtilisateurRepository`
4. `form-exposition` : `UtilisateurController` (`/api/v1/utilisateurs`), DTO `record` valides, erreurs
   `application/problem+json`
