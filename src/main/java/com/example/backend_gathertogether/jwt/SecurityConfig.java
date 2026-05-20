package com.example.backend_gathertogether.jwt;

import com.example.backend_gathertogether.jwt.JwtFilter;
import com.example.backend_gathertogether.jwt.JwtService;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Конфигурация безопасности приложения
 * Здесь настраивается:
 * - какие эндпоинты доступны без авторизации
 * - какие требуют JWT токен
 * - подключение JWT фильтра
 */
@Configuration
public class SecurityConfig {

    // Создание бина фильтра и передача в него сервиса
    @Bean
    public JwtFilter jwtFilter(JwtService jwtService) {
        return new JwtFilter(jwtService);
    }

    // Основная конфигурация
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtFilter jwtFilter) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(httpBasic -> httpBasic.disable()) // Отключение базовой конфигурации безопасности
                .authorizeHttpRequests(auth -> auth // Настройка доступа к эндпоинтам
                        .requestMatchers( // Разрешен доступ без токена
                                "/gather-together/users/login",
                                "/gather-together/users/register",
                                "/gather-together/users/check-email",
                                "/gather-together/users/refresh",
                                "/gather-together/email-auth/send-code",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Разрешение на обработку ошибок
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Остальные запросы требуют токена
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class) // Добавление созданного фильтра
                .build(); // Сбор конфигурации
    }
}
