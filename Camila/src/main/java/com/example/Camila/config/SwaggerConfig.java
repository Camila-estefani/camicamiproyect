package com.example.Camila.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger / OpenAPI 3.
 * UI disponible en: http://localhost:8080/swagger-ui/index.html
 * JSON spec  en:    http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Matrículas Universitarias — API REST")
                        .version("1.0.0")
                        .description("API del backend Spring Boot para gestión de estudiantes, " +
                                "matrículas, carreras, cursos, profesores y promotores.")
                        .contact(new Contact()
                                .name("Camila")
                                .email("camila@uni.edu"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Desarrollo local"),
                        new Server().url("http://backend:8080").description("Docker / AWS EC2 Backend")
                ));
    }
}
