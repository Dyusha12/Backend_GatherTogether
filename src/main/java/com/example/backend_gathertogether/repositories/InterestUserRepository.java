package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestUser;
import com.example.backend_gathertogether.models.InterestUserId;
import com.example.backend_gathertogether.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestUserRepository extends JpaRepository<InterestUser, InterestUserId> {

    // Получение всех интересов конкретного пользователя
    List<InterestUser> findByUser(User user);

    // Получение всех пользователей по интересу
    List<InterestUser> findByInterest(Interest interest);

    // Получение интересов пользователя по его коду
    List<InterestUser> findByUser_UserCode(String userCode);

    // Удаление связи пользователя и интереса
    @Transactional
    void deleteByUserAndInterest(User user, Interest interest);

    // Проверка существования связи пользователь–интерес
    boolean existsByUserAndInterest(User user, Interest interest);
}
