# Scripts Flyway Oracle de la seconde base (datasource.secondary)

Executes par la configuration `SecondaryFlywayConfig` (`flyway.secondary.locations: classpath:db/migration-secondary/{vendor}`),
avec un historique propre a la seconde base.

- Nommage et regles identiques a `db/migration/oracle` : `V<version>__<description>.sql`, jamais de modification
  d'un script deja applique.
- Equivalent H2 obligatoire dans `form-infra-jpa/src/test/resources/db/migration-secondary/h2`.
- Les entites correspondantes sont mappees dans `META-INF/orm-secondary.xml`.
