# Scripts Flyway H2 (tests uniquement)

Equivalents H2 des scripts de `src/main/resources/db/migration/oracle`, utilises par tous les tests
(H2 en `MODE=Oracle`). Publies dans le test-jar de `form-infra-jpa` pour les modules batch et exposition.

Meme version et memes noms de tables/colonnes que le script Oracle, sans les clauses physiques.
