package tn.esprim.gestionfoyer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    // Swagger UI : http://localhost:8089/tpfoyer/swagger-ui/index.html
    @Bean
    public OpenAPI tpFoyerOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("TP Foyer - Gestion des Foyers")
                .description("Web services CRUD : Bloc, Chambre, Etudiant, Foyer, Reservation, Universite")
                .version("1.0"));
    }
}
