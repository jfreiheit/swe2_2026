package htw.freiheit.uebung.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI uebungOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Nutzerverwaltung")
                        .version("1.0")
                        .description("REST-API der Übungen in SWE2: Nutzer registrieren und anmelden, Rollen verwalten."));
    }
}
