package com.example.backend_gathertogether.jwt;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация Swagger для поддержки JWT авторизации
 * Добавляет кнопку "Authorize" в Swagger
 */
@Configuration
public class OpenConfig {

    // Настройка OpenAPI
    @Bean
    public OpenAPI OpenAPI() {
        return new OpenAPI()

                // Ко всем запросам может применяться безопасность с использованием схемы "bearerAuth"
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))

                // Описание схемы безопасности
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .name("Authorization") // Имя заголовка
                                        .type(SecurityScheme.Type.HTTP) // Тип аутентификации
                                        .scheme("bearer") // Схема
                                        .bearerFormat("JWT") // Формат токена
                        )
                );
    }
}
