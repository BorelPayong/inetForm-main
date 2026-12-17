package fr.inetum.form;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication(scanBasePackages = { "fr.inetum.form" })
@EnableResilientMethods
public class FormBatchApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(FormBatchApplication.class);

    public static void main(final String[] args) {
        // Spring Boot lance le job designe par la propriete spring.batch.job.name
        final ConfigurableApplicationContext context = SpringApplication.run(FormBatchApplication.class, args);

        // Agrege les ExitCodeGenerator (dont celui de Spring Batch) et ferme le contexte
        final int exitCode = SpringApplication.exit(context);

        LOGGER.info("Exit code {}", exitCode);
        // Code retour : 0 = execution correcte, different de 0 = erreur necessitant une intervention
        System.exit(exitCode);
    }
}
