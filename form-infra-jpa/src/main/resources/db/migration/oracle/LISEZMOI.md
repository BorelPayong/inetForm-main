# Scripts Flyway Oracle

Scripts officiels executes en dev, recette et production (`spring.flyway.locations: classpath:db/migration/{vendor}`).

- Nommage : `V<version>__<description>.sql`, par exemple `V1__creation_table_MA_TABLE.sql`.
- Un script deja applique ne se modifie jamais : on ajoute un nouveau script.
- Chaque script doit avoir son equivalent H2 dans `form-infra-jpa/src/test/resources/db/migration/h2`
  (meme version, memes tables et colonnes, sans les clauses physiques Oracle : STORAGE, TABLESPACE, PCTFREE...).
