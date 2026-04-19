package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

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
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Получить пользователя по email
    public User getUserByEmail(String mail) {
        return userRepository.findByMail(mail)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Создание пользователя через функцию БД
    public User createUser(String email,
                           String phone,
                           String password,
                           String lastName,
                           String firstName,
                           LocalDate birthDate) {

        // Предварительная проверка на существование почты
        if (userRepository.existsByMail(email)) {
            throw new RuntimeException("User with this email already exists");
        }

        /**
        // Предварительная проверка на существование телефона
        if (phone != null && userRepository.findByPhoneNumber(phone).isPresent()) {
            throw new RuntimeException("User with this phone already exists");
        }
        **/

        // Хэширование пароля
        String hashedPassword = hashPassword(password);

        // Вызов функции БД
        String newUserId = userRepository.addUser(
                email,
                phone,
                hashedPassword,
                lastName,
                firstName,
                birthDate
        );

        // Возвращение созданного пользователя
        return getUserById(newUserId);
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
                           String phone,
                           String password,
                           String email) {

        User user = getUserById(userCode);

        if (name != null) {
            user.setName(name);
        }

        if (surname != null) {
            user.setSurname(surname);
        }

        if (userRepository.existsByPhoneNumber(phone)) {
            throw new RuntimeException("User with this phone already exists");
        }

        if (phone != null) {
            user.setPhoneNumber(phone);
        }

        if (userRepository.existsByMail(email)) {
            throw new RuntimeException("User with this email already exists");
        }

        if (email != null) {
            user.setMail(email);
        }

        if (password != null && !password.isBlank()) {
            String hashedPassword = hashPassword(password);
            user.setPassword(hashedPassword);
        }

        return userRepository.save(user);
    }

    // Удаление пользователя
    public void deleteUser(String userCode) {
        if (!userRepository.existsById(userCode)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userCode);
    }

    // Деактивация пользователя
    public void deactivateUser(String userCode) {
        User user = getUserById(userCode);
        user.setActive(false);
        userRepository.save(user);
    }

    // Активация пользователя
    public void activateUser(String userCode) {
        User user = getUserById(userCode);
        user.setActive(true);
        userRepository.save(user);
    }

    // Функция для безопасного хэширования пароля
    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Загрузка фотографии пользователя
    public void uploadUserPhoto(String userId, MultipartFile file) {

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("File too large. Max allowed size is 2MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed");
        }

        try {
            User user = getUserById(userId);
            byte[] imageBytes = file.getBytes();
            user.setAvatar(imageBytes);
            userRepository.save(user);

        } catch (Exception e) {
            throw new RuntimeException("Failed to upload photo", e);
        }
    }

    // Удаление фотографии пользователя
    public void deleteUserPhoto(String userId) {
        User user = getUserById(userId);

        // Если аватар уже пустой, то ничего не происходит
        if (user.getAvatar() == null || user.getAvatar().length == 0) {
            throw new RuntimeException("Avatar already empty");
        }

        // Удаление фото
        user.setAvatar(null);
        userRepository.save(user);
    }
}
