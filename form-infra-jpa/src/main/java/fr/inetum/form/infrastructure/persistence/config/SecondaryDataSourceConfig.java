package fr.inetum.form.infrastructure.persistence.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;

/**
 * Seconde datasource Oracle, avec sa propre configuration JPA.
 * <ul>
 *     <li>connexion : {@code datasource.secondary.*} (pool : {@code datasource.secondary.hikari.*}) ;</li>
 *     <li>EntityManagerFactory dediee, mapping META-INF/orm-secondary.xml,
 *     proprietes Hibernate {@code jpa.secondary.properties.*} ;</li>
 *     <li>repositories Spring Data du package {@code persistence.secondary}, transactions via
 *     {@value #TRANSACTION_MANAGER}.</li>
 * </ul>
 * Les beans sont declares {@code defaultCandidate = false} : ils ne sont injectables qu'avec le qualifier
 * {@link #SECONDARY} (ou par leur nom). La datasource technique reste ainsi celle utilisee par defaut par
 * Spring Boot (JPA principal, Flyway, Spring Batch).
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaRepositories(
        basePackages = "fr.inetum.form.infrastructure.persistence.secondary",
        entityManagerFactoryRef = SecondaryDataSourceConfig.ENTITY_MANAGER_FACTORY,
        transactionManagerRef = SecondaryDataSourceConfig.TRANSACTION_MANAGER)
public class SecondaryDataSourceConfig {

    public static final String SECONDARY = "secondary";

    public static final String ENTITY_MANAGER_FACTORY = "secondaryEntityManagerFactory";

    public static final String TRANSACTION_MANAGER = "secondaryTransactionManager";

    static final String MAPPING_SECONDARY = "META-INF/orm-secondary.xml";

    @Bean(defaultCandidate = false)
    @Qualifier(SECONDARY)
    @ConfigurationProperties("datasource.secondary")
    public DataSourceProperties secondaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(defaultCandidate = false)
    @Qualifier(SECONDARY)
    @ConfigurationProperties("datasource.secondary.hikari")
    public HikariDataSource secondaryDataSource(@Qualifier(SECONDARY) final DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(defaultCandidate = false)
    @Qualifier(SECONDARY)
    @ConfigurationProperties("jpa.secondary")
    public JpaProperties secondaryJpaProperties() {
        return new JpaProperties();
    }

    @Bean(name = ENTITY_MANAGER_FACTORY, defaultCandidate = false)
    @Qualifier(SECONDARY)
    public LocalContainerEntityManagerFactoryBean secondaryEntityManagerFactory(
            @Qualifier(SECONDARY) final DataSource dataSource, @Qualifier(SECONDARY) final JpaProperties jpaProperties) {
        final LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setPersistenceUnitName(SECONDARY);
        factory.setDataSource(dataSource);
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        // Mapping explicite : seul orm-secondary.xml est charge, pas le META-INF/orm.xml de la base technique
        factory.setMappingResources(MAPPING_SECONDARY);
        factory.setJpaPropertyMap(jpaProperties.getProperties());
        return factory;
    }

    @Bean(name = TRANSACTION_MANAGER, defaultCandidate = false)
    @Qualifier(SECONDARY)
    public JpaTransactionManager secondaryTransactionManager(
            @Qualifier(SECONDARY) final EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
