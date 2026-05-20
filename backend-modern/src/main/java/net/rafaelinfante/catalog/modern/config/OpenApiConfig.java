package net.rafaelinfante.catalog.modern.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Catalog API")
                .version("1.0.0")
                .description("Product-catalog service, modernized to Spring Boot 3 and Spring Data JPA."));
    }
}
