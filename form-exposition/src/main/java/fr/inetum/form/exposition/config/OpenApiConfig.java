package fr.inetum.form.exposition.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Description OpenAPI de l'API : /v3/api-docs (JSON) et /swagger-ui.html (interface).
 * Les operations sont documentees directement sur les controleurs ({@code @Operation}, {@code @ApiResponse}).
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    public OpenAPI formOpenApi(@Value("${form.api.titre}") final String titre,
                               @Value("${form.api.version}") final String version,
                               @Value("${form.api.contact}") final String contact) {
        return new OpenAPI().info(new Info()
                .title(titre)
                .version(version)
                .description("API d'exposition du projet formInetum. "
                        + "Les erreurs sont renvoyees au format application/problem+json (RFC 9457).")
                .contact(new Contact().name(contact)));
    }
}
