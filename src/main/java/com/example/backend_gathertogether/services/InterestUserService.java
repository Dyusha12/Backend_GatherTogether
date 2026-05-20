package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestUser;
import com.example.backend_gathertogether.models.InterestUserId;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.InterestRepository;
import com.example.backend_gathertogether.repositories.InterestUserRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InterestUserService {

    private final InterestUserRepository interestUserRepository;
    private final UserRepository userRepository;
    private final InterestRepository interestRepository;

    public InterestUserService(InterestUserRepository interestUserRepository,
                               UserRepository userRepository,
                               InterestRepository interestRepository) {
        this.interestUserRepository = interestUserRepository;
        this.userRepository = userRepository;
        this.interestRepository = interestRepository;
    }

    // Добавление интереса пользователю
    public InterestUser addInterestToUser(String userCode, String interestCode) {

        // Получение пользователя по идентификатору
        User user = getUser(userCode);

        // Получение интереса по идентификатору
        Interest interest = getInterest(interestCode);

        // Проверка существования связи пользователя и интереса
        if (interestUserRepository.existsByUserAndInterest(user, interest)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Interest already added to user");
        }

        // Создание новой связи пользователя и интереса
        InterestUser interestUser = new InterestUser();

        // Формирование составного идентификатора
        InterestUserId id = new InterestUserId();
        id.setUserCode(userCode);
        id.setCodeInterest(interestCode);

        interestUser.setId(id);
        interestUser.setUser(user);
        interestUser.setInterest(interest);

        try {
            return interestUserRepository.save(interestUser);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to add interest for user", ex);
        }
    }

    // Удаление интереса у пользователя
    public void removeInterestFromUser(String userCode, String interestCode) {
        // Получение пользователя по идентификатору
        User user = getUser(userCode);

        // Получение интереса по идентификатору
        Interest interest = getInterest(interestCode);

        // Проверка существования связи пользователя и интереса
        if (!interestUserRepository.existsByUserAndInterest(user, interest)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Interest not found for user");
        }

        // Удаление связи
        interestUserRepository.deleteByUserAndInterest(user, interest);
    }

    // Получение интереса пользователя
    public List<Interest> getUserInterests(String userCode) {

        // Получение пользователя по идентификатору
        User user = getUser(userCode);

        // Получение списка связей пользователя и интересов
        List<InterestUser> relations = interestUserRepository.findByUser(user);

        // Преобразование связей в список интересов
        return relations.stream()
                .map(InterestUser::getInterest)
                .toList();
    }

    // Получение пользователей по интересу
    public List<User> getUsersByInterest(String interestCode) {

        // Получение интереса по идентификатору
        Interest interest = getInterest(interestCode);

        // Получение списка связей интереса и пользователей
        List<InterestUser> relations = interestUserRepository.findByInterest(interest);

        // Преобразование связей в список пользователей
        return relations.stream()
                .map(InterestUser::getUser)
                .toList();
    }

    // Получение пользователя по идентификатору
    private User getUser(String userCode) {
        return userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    // Получение интереса по идентификатору
    private Interest getInterest(String interestCode) {
        return interestRepository.findById(interestCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Interest not found"));
    }
}
