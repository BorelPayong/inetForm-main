package fr.inetum.form.infrastructure.persistence.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationInitializer;
import org.springframework.boot.flyway.autoconfigure.FlywayProperties;
import org.springframework.boot.jdbc.DatabaseDriver;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jpa.autoconfigure.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;

/**
 * Migrations Flyway de la seconde base ({@code flyway.secondary.*}), independantes de celles de la base technique
 * ({@code spring.flyway.*}, gerees par Spring Boot).
 * <ul>
 *     <li>scripts : {@code db/migration-secondary/{vendor}} ({@code oracle} dans src/main, {@code h2} dans src/test) ;</li>
 *     <li>historique dans la seconde base, table {@code FLYWAY_SCHEMA_HISTORY_FORM} par defaut ;</li>
 *     <li>migrations executees au demarrage, avant l'initialisation des EntityManagerFactory ;</li>
 *     <li>desactivable par {@code flyway.secondary.enabled=false}.</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnBooleanProperty(name = "flyway.secondary.enabled", matchIfMissing = true)
public class SecondaryFlywayConfig {

    public static final String FLYWAY = "secondaryFlyway";

    public static final String INITIALIZER = "secondaryFlywayInitializer";

    static final String VENDOR = "{vendor}";

    static final String LOCATION_PAR_DEFAUT = "classpath:db/migration-secondary/" + VENDOR;

    @Bean(defaultCandidate = false)
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    @ConfigurationProperties("flyway.secondary")
    public FlywayProperties secondaryFlywayProperties() {
        final FlywayProperties properties = new FlywayProperties();
        // Valeurs par defaut differentes de spring.flyway : ne jamais rejouer par erreur les scripts de la base technique
        properties.setLocations(List.of(LOCATION_PAR_DEFAUT));
        properties.setTable("FLYWAY_SCHEMA_HISTORY_FORM");
        return properties;
    }

    @Bean(name = FLYWAY, defaultCandidate = false)
    @Qualifier(SecondaryDataSourceConfig.SECONDARY)
    public Flyway secondaryFlyway(@Qualifier(SecondaryDataSourceConfig.SECONDARY) final DataSource dataSource,
                                  @Qualifier(SecondaryDataSourceConfig.SECONDARY) final DataSourceProperties dataSourceProperties,
                                  @Qualifier(SecondaryDataSourceConfig.SECONDARY) final FlywayProperties properties) {
        final String vendor = DatabaseDriver.fromJdbcUrl(dataSourceProperties.determineUrl()).getId();
        final String[] locations = properties.getLocations().stream()
                .map(location -> location.replace(VENDOR, vendor))
                .toArray(String[]::new);
        return Flyway.configure()
                .dataSource(dataSource)
                .locations(locations)
                .table(properties.getTable())
                .baselineOnMigrate(properties.isBaselineOnMigrate())
                .baselineVersion(properties.getBaselineVersion())
                .failOnMissingLocations(properties.isFailOnMissingLocations())
                .load();
    }

    @Bean(name = INITIALIZER, defaultCandidate = false)
    public FlywayMigrationInitializer secondaryFlywayInitializer(
            @Qualifier(SecondaryDataSourceConfig.SECONDARY) final Flyway secondaryFlyway) {
        return new FlywayMigrationInitializer(secondaryFlyway);
    }

    /**
     * Les EntityManagerFactory ne sont creees qu'apres les migrations (utile notamment avec ddl-auto=validate).
     */
    @Bean
    public static EntityManagerFactoryDependsOnPostProcessor secondaryFlywayAvantJpa() {
        return new EntityManagerFactoryDependsOnPostProcessor(INITIALIZER);
    }
}
