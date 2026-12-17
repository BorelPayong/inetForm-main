package fr.inetum.form.infrastructure.persistence.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("infra-test")
class TechnicalDataSourceConfigIT {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void la_datasource_principale_vient_de_datasource_technical() {
        assertThat(dataSource).isInstanceOf(HikariDataSource.class);
        assertThat(((HikariDataSource) dataSource).getJdbcUrl()).startsWith("jdbc:h2:mem:infra");
        assertThat(jdbcTemplate.queryForObject("SELECT 1 FROM DUAL", Integer.class)).isEqualTo(1);
    }

    @Test
    void jpa_demarre_sur_la_datasource_technique() {
        assertThat(entityManagerFactory.isOpen()).isTrue();
    }
}
