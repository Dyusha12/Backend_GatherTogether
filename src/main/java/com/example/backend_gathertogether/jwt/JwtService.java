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

    // Конструктор, в который автоматически подставляются значения из properties
    public JwtService(@Value("${jwt.secret}") String secret) {
        // Преобразование строкового секрета в криптографический ключ
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Генерация Access токена
    public String generateAccessToken(String userId) {
        return Jwts.builder()
                .setSubject(userId) // Установка идентификатора
                .claim("type", "access")
                .setIssuedAt(new Date()) // Время создания токена
                .setExpiration(new Date(System.currentTimeMillis() + 30L * 60 * 1000)) // Время истечения токена
                .signWith(key, SignatureAlgorithm.HS256) // Подпись токена с помощью секретного ключа и алгоритма HS256
                .compact(); // Собирание все в строку jwt
    }

    // Генерация Refresh токена
    public String generateRefreshToken(String userId) {
        return Jwts.builder()
                .setSubject(userId) // Установка идентификатора
                .claim("type", "refresh")
                .setIssuedAt(new Date()) // Время создания токена
                .setExpiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000)) // Время истечения токена
                .signWith(key, SignatureAlgorithm.HS256) // Подпись токена с помощью секретного ключа и алгоритма HS256
                .compact(); // Собирание все в строку jwt
    }

    // Получение идентификатора пользователя из токена
    public String extractUserId(String token) {
        return getClaims(token).getSubject();
    }

    // Получение типа токена
    public String extractType(String token) {
        return getClaims(token).get("type", String.class);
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
