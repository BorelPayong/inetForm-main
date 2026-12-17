package fr.inetum.form;

import org.springframework.boot.SpringApplication;

/**
 * Lancement local de l'API sur des bases H2, sans Oracle : {@code mvn -pl form-exposition spring-boot:test-run}
 * (ou option 3 de run.bat).
 * <p>
 * Place dans src/test : H2, la console H2, les scripts Flyway H2 et application-local.yml restent hors du jar livre.
 */
public final class LocalFormExpositionApplication {

    private LocalFormExpositionApplication() {
    }

    public static void main(final String[] args) {
        SpringApplication.from(FormExpositionApplication::main)
                .withAdditionalProfiles("local")
                .run(args);
    }
}
