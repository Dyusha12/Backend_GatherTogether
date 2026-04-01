package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestUser;
import com.example.backend_gathertogether.models.InterestUserId;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.InterestRepository;
import com.example.backend_gathertogether.repositories.InterestUserRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.stereotype.Service;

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

        User user = getUser(userCode);
        Interest interest = getInterest(interestCode);

        if (interestUserRepository.existsByUserAndInterest(user, interest)) {
            throw new RuntimeException("Interest already added to user");
        }

        InterestUser interestUser = new InterestUser();

        InterestUserId id = new InterestUserId();
        id.setUserCode(userCode);
        id.setCodeInterest(interestCode);

        interestUser.setId(id);
        interestUser.setUser(user);
        interestUser.setInterest(interest);

        return interestUserRepository.save(interestUser);
    }

    // Удаление интереса у пользователя
    public void removeInterestFromUser(String userCode, String interestCode) {

        User user = getUser(userCode);
        Interest interest = getInterest(interestCode);

        if (!interestUserRepository.existsByUserAndInterest(user, interest)) {
            throw new RuntimeException("Interest not found for user");
        }

        interestUserRepository.deleteByUserAndInterest(user, interest);
    }

    // Получение интереса пользователя
    public List<Interest> getUserInterests(String userCode) {

        User user = getUser(userCode);

        List<InterestUser> relations = interestUserRepository.findByUser(user);

        return relations.stream()
                .map(InterestUser::getInterest)
                .toList();
    }

    // Получение пользователей по интересу
    public List<User> getUsersByInterest(String interestCode) {

        Interest interest = getInterest(interestCode);

        List<InterestUser> relations = interestUserRepository.findByInterest(interest);

        return relations.stream()
                .map(InterestUser::getUser)
                .toList();
    }

    // Вспомогательные методы

    private User getUser(String userCode) {
        return userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Interest getInterest(String interestCode) {
        return interestRepository.findById(interestCode)
                .orElseThrow(() -> new RuntimeException("Interest not found"));
    }
}
