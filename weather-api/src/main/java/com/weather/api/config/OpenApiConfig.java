package com.weather.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures SpringDoc / Swagger UI.
 * Swagger UI is available at: http://localhost:8080/swagger-ui.html
 * OpenAPI JSON spec at:       http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI weatherOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Delhi Weather API")
                        .description("""
                                REST API providing access to nearly **two decades** of hourly weather
                                observations for Delhi (1996–2017).

                                **Key capabilities:**
                                - Retrieve weather conditions, temperature, humidity and pressure
                                  for any date or month across the full dataset.
                                - Analyse high / median / minimum temperatures per month for any year.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Weather API")
                                .email("api@weatherdelhi.example.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local development server")
                ));
    }
}
