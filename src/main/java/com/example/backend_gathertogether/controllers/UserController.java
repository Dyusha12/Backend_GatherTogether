package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.jwt.JwtService;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.services.UserService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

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
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Регистрация
    @Operation(
            summary = "Регистрация пользователя",
            description = "Создаёт нового пользователя через функцию в БД"
    )
    @PostMapping("/register")
    public ResponseEntity<User> register(
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String password,
            @RequestParam String surname,
            @RequestParam String name,
            @RequestParam String birthDate
    ) {

        User user = userService.createUser(
                email,
                phone,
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
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestParam String email,
            @RequestParam String password
    ) {

        boolean valid = userService.checkLogin(email, password);

        if (!valid) {
            throw new RuntimeException("Invalid email or password");
        }

        String userId = userService.getUserByEmail(email).getUserCode();

        String token = jwtService.generateToken(userId);

        return ResponseEntity.ok(token);
    }

    // Обновление пользователя
    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя"
    )
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable String id,

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String surname,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String password
    ) {

        return ResponseEntity.ok(
                userService.updateUser(id, name, surname, phone, password, email)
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

    // Деактивация пользователя
    @Operation(
            summary = "Деактивировать пользователя",
            description = "Отключает пользователя (active = false)"
    )
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable String id) {

        userService.deactivateUser(id);

        return ResponseEntity.ok("User deactivated successfully");
    }

    // Активация пользователя
    @Operation(
            summary = "Активировать пользователя",
            description = "Активирует пользователя (active = true)"
    )
    @PutMapping("/{id}/activate")
    public ResponseEntity<String> activateUser(@PathVariable String id) {

        userService.activateUser(id);

        return ResponseEntity.ok("User activated successfully");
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
    public ResponseEntity<String> uploadPhoto(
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
    public ResponseEntity<byte[]> getPhoto(@PathVariable String id) {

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
    public ResponseEntity<String> deleteAvatar(@PathVariable String id) {
        userService.deleteUserPhoto(id);
        return ResponseEntity.ok("Avatar deleted");
    }
}
