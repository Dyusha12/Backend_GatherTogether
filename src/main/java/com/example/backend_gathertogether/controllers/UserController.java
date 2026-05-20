package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.jwt.JwtService;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gather-together/users")
@Tag(name = "Users", description = "Управление пользователями")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Получение всех пользователей
    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список всех пользователей"
    )
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Получение пользователя по ID
    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает пользователя по его уникальному коду"
    )
    @GetMapping("/{id}") //x4
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Проверка email
    @Operation(
            summary = "Проверить email",
            description = "Проверяет существует ли пользователь с таким email"
    )
    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) { //x2
        return ResponseEntity.ok(userService.emailExists(email));
    }

    // Регистрация пользователя
    @Operation(
            summary = "Регистрация пользователя",
            description = "Создаёт нового пользователя через функцию в БД"
    )
    @PostMapping("/register")
    public ResponseEntity<User> register( //x1
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String surname,
            @RequestParam String name,
            @RequestParam String birthDate
    ) {

        User user = userService.createUser(
                email,
                password,
                surname,
                name,
                LocalDate.parse(birthDate)
        );

        return ResponseEntity.ok(user);
    }

    // Авторизация
    @Operation(
            summary = "Авторизация пользователя",
            description = "Проверяет email и пароль пользователя"
    )
    @PostMapping("/login") //x2
    public ResponseEntity<Map<String, String>> login(
            @RequestParam String email,
            @RequestParam String password
    ) {

        boolean valid = userService.checkLogin(email, password);

        if (!valid) {
            throw new RuntimeException("Invalid email or password");
        }

        String userId = userService.getUserByEmail(email).getUserCode();

        String accessToken = jwtService.generateAccessToken(userId);
        String refreshToken = jwtService.generateRefreshToken(userId);

        Map<String, String> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);

        return ResponseEntity.ok(response);
    }

    // Обновление токена
    @Operation(
            summary = "Обновить access token",
            description = "Генерирует новый access token по refresh token"
    )
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestParam String refreshToken) { //x1

        if (!jwtService.isValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        if (!"refresh".equals(jwtService.extractType(refreshToken))) {
            throw new RuntimeException("Only refresh token allowed");
        }

        String userId = jwtService.extractUserId(refreshToken);

        String newAccess = jwtService.generateAccessToken(userId);

        return ResponseEntity.ok(newAccess);
    }

    // Обновление пользователя
    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя"
    )
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser( //x1
            @PathVariable String id,

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String surname,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password
    ) {

        return ResponseEntity.ok(
                userService.updateUser(id, name, surname, password, email)
        );
    }

    // Удаление пользователя
    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }

    // Поиск пользователя по почте
    @Operation(
            summary = "Получить пользователя по email",
            description = "Возвращает пользователя по его email"
    )
    @GetMapping("/by-email")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    // Загрузка фотографии пользователя
    @Operation(
            summary = "Загрузить фото профиля",
            description = "Сохраняет фотографию пользователя для профиля"
    )
    @PostMapping(value = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadPhoto( //x2
            @PathVariable String id,
            @RequestPart("file") MultipartFile file
    ){
        userService.uploadUserPhoto(id, file);
        return ResponseEntity.ok("Photo uploaded");
    }

    // Просмотр фотографии пользователя
    @Operation(
            summary = "Получение фото профиля",
            description = "Позволяет просмотреть текущую картинку профиля пользователя"
    )
    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getPhoto(@PathVariable String id) { //x7

        User user = userService.getUserById(id);

        if (user.getAvatar() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Content-Type", "image/jpeg")
                .body(user.getAvatar());
    }

    // Удаление фотографии пользователя
    @Operation(
            summary = "Удаление фото профиля",
            description = "Позволяет удалить текущую картинку профиля пользователя"
    )
    @DeleteMapping("/{id}/avatar")
    public ResponseEntity<String> deleteAvatar(@PathVariable String id) { //x1
        userService.deleteUserPhoto(id);
        return ResponseEntity.ok("Avatar deleted");
    }
}
