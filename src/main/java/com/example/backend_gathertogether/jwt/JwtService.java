package com.example.backend_gathertogether.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    // Секретный ключ
    private final Key key;

    // Время жизни токена
    private final long expiration;

    // Конструктор, в который автоматически подставляются значения из properties
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration
    ) {
        // Преобразование строкового секрета в криптографический ключ
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expiration = expiration;
    }

    // Генерация токена
    public String generateToken(String userId) {
        return Jwts.builder()
                .setSubject(userId) // Установка идентификатора
                .setIssuedAt(new Date()) // Время создания токена
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // Время истечения токена
                .signWith(key, SignatureAlgorithm.HS256) // Подпись токена с помощью секретного ключа и алгоритма HS256
                .compact(); // Собирание все в строку jwt
    }

    // Получение идентификатора пользователя из токена
    public String extractUserId(String token) {
        return getClaims(token).getSubject();
    }

    // Проверка валидности токена
    public boolean isValid(String token) {
        try {
            // Если токен корректный
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Парсинг токена
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key) // Установка секретного ключа для проверки подписи
                .build() // Создаем парсер
                .parseClaimsJws(token) // Парсинг токена и его проверка
                .getBody(); // Получение данных токена внутри него
    }
}
