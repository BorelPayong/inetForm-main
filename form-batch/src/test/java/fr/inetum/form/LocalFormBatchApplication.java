package fr.inetum.form;

import org.springframework.boot.SpringApplication;

/**
 * Lancement local d'un job sur des bases H2, sans Oracle (option 2 de run.bat) :
 * {@code mvn -pl form-batch spring-boot:test-run -Dspring-boot.run.arguments=--spring.batch.job.name=monJob}
 * <p>
 * Place dans src/test : H2, les scripts Flyway H2 et application-local.yml restent hors du jar livre.
 * Le code retour du job est transmis comme en production (0 = succes).
 */
public final class LocalFormBatchApplication {

    private LocalFormBatchApplication() {
    }

    public static void main(final String[] args) {
        SpringApplication.from(FormBatchApplication::main)
                .withAdditionalProfiles("local")
                .run(args);
    }
}
