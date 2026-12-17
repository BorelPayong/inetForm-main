package fr.inetum.form.infrastructure.persistence.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("infra-test")
class SecondaryFlywayConfigIT {

    private static final String COMPTE_TABLE =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?";

    @Autowired
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    private Flyway secondaryFlyway;

    @Autowired
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    private DataSource secondaryDataSource;

    @Autowired
    private DataSource technicalDataSource;

    @Test
    void le_dossier_vendor_est_resolu_selon_la_base() {
        assertThat(secondaryFlyway.getConfiguration().getLocations())
                .extracting(Object::toString)
                .contains("classpath:db/migration-secondary/h2");
    }

    @Test
    void les_scripts_secondaires_sont_appliques_sur_la_seconde_base_uniquement() {
        final JdbcTemplate secondaire = new JdbcTemplate(secondaryDataSource);
        final JdbcTemplate technique = new JdbcTemplate(technicalDataSource);

        assertThat(secondaire.queryForObject(COMPTE_TABLE, Integer.class, "TEST_SECONDAIRE")).isEqualTo(1);
        assertThat(technique.queryForObject(COMPTE_TABLE, Integer.class, "TEST_SECONDAIRE")).isZero();
        assertThat(secondaire.queryForObject(COMPTE_TABLE, Integer.class, "UTILISATEUR")).isZero();
    }

    @Test
    void chaque_base_a_son_propre_historique_flyway() {
        assertThat(secondaryFlyway.getConfiguration().getTable()).isEqualTo("FLYWAY_SCHEMA_HISTORY_FORM");
        assertThat(secondaryFlyway.info().current().getVersion().getVersion()).isEqualTo("1");
        assertThat(secondaryFlyway.info().current().getDescription()).isEqualTo("table de test secondaire");
    }
}
