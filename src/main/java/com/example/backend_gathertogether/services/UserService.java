package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    // Максимальный размер загружаемого файла
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Получить всех пользователей
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Получить пользователя по ID
    public User getUserById(String userCode) {
        return userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    // Получить пользователя по email
    public User getUserByEmail(String mail) {
        return userRepository.findByMail(mail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    // Проверка существования email
    public boolean emailExists(String email) {
        return userRepository.existsByMail(email);
    }

    // Создание пользователя через функцию БД
    public User createUser(String email,
                           String password,
                           String lastName,
                           String firstName,
                           LocalDate birthDate) {

        // Предварительная проверка на существование почты
        if (userRepository.existsByMail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User with this email already exists");
        }

        // Хэширование пароля
        String hashedPassword = hashPassword(password);

        try {
            // Формирование нового идентификатора пользователя
            String userCode = "USR_" + UUID.randomUUID()
                    .toString()
                    .replace("-", "");

            // Создание нового пользователя
            User user = new User();

            user.setUserCode(userCode);
            user.setMail(email);
            user.setPassword(hashedPassword);
            user.setSurname(lastName);
            user.setName(firstName);
            user.setDateBirth(birthDate);
            user.setRating(0);
            user.setDateCreation(LocalDateTime.now(ZoneId.of("Europe/Moscow")));

            // Сохранение пользователя
            userRepository.save(user);

            // Возвращение созданного пользователя
            return user;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create user", ex);
        }
    }

    // Проверка пароля перед входом
    public boolean checkLogin(String email, String password) {

        // Получение пользователя из БД по почте
        User user = userRepository.findByMail(email)
                .orElse(null); // Если пользователя нет, возвращаем false

        if (user == null) {
            return false;
        }

        // Проверка пароль через BCrypt
        return BCrypt.checkpw(password, user.getPassword());
    }

    // Обновление данных
    public User updateUser(String userCode,
                           String name,
                           String surname,
                           String password,
                           String email) {

        // Получение пользователя
        User user = getUserById(userCode);

        // Обновление имени
        if (name != null) {
            user.setName(name);
        }

        // Обновление фамилии
        if (surname != null) {
            user.setSurname(surname);
        }

        // Проверка email на уникальность
        if (email != null && userRepository.existsByMail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User with this email already exists");
        }

        // Обновление email
        if (email != null) {
            user.setMail(email);
        }

        // Обновление пароля
        if (password != null && !password.isBlank()) {
            String hashedPassword = hashPassword(password);
            user.setPassword(hashedPassword);
        }

        try {
            return userRepository.save(user);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update user", ex);
        }
    }

    // Удаление пользователя
    public void deleteUser(String userCode) {
        // Проверка существования пользователя
        if (!userRepository.existsById(userCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(userCode);
    }

    // Функция для безопасного хэширования пароля
    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Загрузка фотографии пользователя
    public void uploadUserPhoto(String userId, MultipartFile file) {
        // Проверка наличия файла
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        // Проверка размера файла
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File too large. Max allowed size is 2MB");
        }

        String contentType = file.getContentType();

        // Проверка типа файла
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
        }

        try {
            User user = getUserById(userId);

            // Сохранение изображения
            byte[] imageBytes = file.getBytes();
            user.setAvatar(imageBytes);
            userRepository.save(user);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload photo");
        }
    }

    // Удаление фотографии пользователя
    public void deleteUserPhoto(String userId) {
        User user = getUserById(userId);

        // Проверка наличия аватара
        if (user.getAvatar() == null || user.getAvatar().length == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Avatar already empty");
        }

        // Удаление фото
        user.setAvatar(null);
        userRepository.save(user);
    }
}
