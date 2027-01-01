package tn.esprit.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentation Swagger / OpenAPI de l'API.
 * Interface : /swagger-ui/index.html    Description JSON : /v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gestionProjetsOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API Gestion des projets")
                .description("CRUD des entreprises, equipes, projets et projets detailles")
                .version("1.0.0")
                .contact(new Contact().name("Kmar Srarfi - 4SSA1")));
    }
}
