package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {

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

        // Предварительная проверка на существование телефона
        if (phone != null && userRepository.findByPhoneNumber(phone).isPresent()) {
            throw new RuntimeException("User with this phone already exists");
        }

        // Вызов функции БД
        String newUserId = userRepository.addUser(
                email,
                phone,
                password,
                lastName,
                firstName,
                birthDate
        );

        // Возвращение созданного пользователя
        return getUserById(newUserId);
    }

    // Проверка пароля перед входом
    public boolean checkLogin(String email, String password) {

        Boolean result = userRepository.checkPassword(email, password);

        return result != null && result;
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

        if (phone != null) {
            user.setPhoneNumber(phone);
        }

        if (email != null) {
            user.setMail(email);
        }

        if (password != null && !password.isBlank()) {
            user.setPassword(password);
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
}
