package com.example.backend_gathertogether.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT фильтр, который перехватывает каждый HTTP-запрос
 * и проверяет наличие и валидность JWT токена
 */
public class JwtFilter extends OncePerRequestFilter {

    // Сервис для работы с JWT
    private final JwtService jwtService;

    // Конструктор с внедрением зависимости
    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    //Основной метод фильтра, который выполняется для каждого запроса
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Получение заголовка Authorization из запроса
        String header = request.getHeader("Authorization");

        // Проверка, есть ли заголовок и начинается ли он с "Bearer "
        if (header != null && header.startsWith("Bearer ")) {

            // Извлекание самого токена
            String token = header.substring(7);

            // Проверка валидности токена
            if (jwtService.isValid(token)) {

                String type = jwtService.extractType(token);

                if ("access".equals(type)) {
                    // Извлечение идентификатора пользователя из токена
                    String userId = jwtService.extractUserId(token);

                    // Создание объекта аутентификации
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    userId,
                                    null,
                                    Collections.emptyList()
                            );

                    // Сохранение пользователя в Security Context
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
            else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid token");
                return;
            }
        }

        // Передача запроса дальше по цепочке фильтров
        filterChain.doFilter(request, response);
    }
}
