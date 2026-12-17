package fr.inetum.form.infrastructure.persistence.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("infra-test")
class SecondaryDataSourceConfigIT {

    @Autowired
    private DataSource datasourceParDefaut;

    @Autowired
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    private DataSource secondaryDataSource;

    @Autowired
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    private EntityManagerFactory secondaryEntityManagerFactory;

    @Autowired
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    private JpaTransactionManager secondaryTransactionManager;

    @Test
    void la_seconde_datasource_vient_de_datasource_secondary() {
        assertThat(((HikariDataSource) secondaryDataSource).getJdbcUrl()).startsWith("jdbc:h2:mem:infra-secondary");
    }

    @Test
    void la_datasource_injectee_par_defaut_reste_la_technique() {
        assertThat(((HikariDataSource) datasourceParDefaut).getJdbcUrl()).startsWith("jdbc:h2:mem:infra;");
    }

    @Test
    void la_seconde_base_a_sa_propre_configuration_jpa() {
        assertThat(secondaryEntityManagerFactory.isOpen()).isTrue();
        // Le transaction manager deduit sa datasource de l'EntityManagerFactory : c'est bien la seconde base
        assertThat(secondaryTransactionManager.getDataSource()).isSameAs(secondaryDataSource);
    }

    @Test
    void les_transactions_de_la_seconde_base_sont_isolees_de_la_technique() {
        final JdbcTemplate secondaryJdbc = new JdbcTemplate(secondaryDataSource);
        final JdbcTemplate technicalJdbc = new JdbcTemplate(datasourceParDefaut);
        secondaryJdbc.execute("CREATE TABLE IF NOT EXISTS SEULEMENT_SECONDAIRE (ID NUMBER(10))");

        new TransactionTemplate(secondaryTransactionManager).executeWithoutResult(
                statut -> secondaryJdbc.update("INSERT INTO SEULEMENT_SECONDAIRE (ID) VALUES (1)"));

        assertThat(secondaryJdbc.queryForObject("SELECT COUNT(*) FROM SEULEMENT_SECONDAIRE", Integer.class))
                .isPositive();
        assertThat(technicalJdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'SEULEMENT_SECONDAIRE'", Integer.class))
                .isZero();
    }
}
