package fr.inetum.form.infrastructure.persistence.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Datasource principale (Oracle), configuree par {@code datasource.technical.*} au lieu de {@code spring.datasource.*}.
 * <p>
 * Spring Boot n'auto-configure plus de datasource des qu'un bean {@code DataSource} existe : JPA
 * ({@code spring.jpa.*}, mapping META-INF/orm.xml), Flyway et Spring Batch utilisent alors celle-ci.
 * Les repositories Spring Data du package {@code persistence.technical} y sont rattaches ; la declaration explicite
 * est necessaire car la presence d'un second {@code @EnableJpaRepositories} desactive leur auto-configuration.
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaRepositories(
        basePackages = "fr.inetum.form.infrastructure.persistence.technical",
        entityManagerFactoryRef = "entityManagerFactory",
        transactionManagerRef = "transactionManager")
public class TechnicalDataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("datasource.technical")
    public DataSourceProperties technicalDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @ConfigurationProperties("datasource.technical.hikari")
    public HikariDataSource dataSource(final DataSourceProperties technicalDataSourceProperties) {
        return technicalDataSourceProperties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }
}
