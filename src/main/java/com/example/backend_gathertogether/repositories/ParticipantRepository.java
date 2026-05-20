package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, ParticipantId> {

    // Получение всех участников конкретной сессии
    List<Participant> findBySession(EventSession session);

    // Подсчёт количества участников по коду сессии
    int countBySession_SessionCode(String sessionCode);

    // Проверка участия пользователя в конкретной сессии
    boolean existsBySessionAndUser(EventSession session, User user);

    // Подсчёт количества участников в сессии
    long countBySession(EventSession session);

    // Получение пользователей, участвующих в сессии
    @Query("SELECT p.user FROM Participant p WHERE p.session = :session")
    List<User> findUsersBySession(@Param("session") EventSession session);

    // Получение сессий, в которых участвует пользователь
    @Query("SELECT p.session FROM Participant p WHERE p.user = :user")
    List<EventSession> findSessionsByUser(@Param("user") User user);

    // Получение будущих сессий пользователя
    @Query(value = """
    SELECT s.* 
    FROM Event_sessions s
    JOIN Participants_event p ON s.Session_code = p.Session_code
    WHERE p.User_code = :userCode 
      AND s.Date_event >= :now
    ORDER BY s.Date_event ASC
    """, nativeQuery = true)
    List<EventSession> findUpcomingSessionsByUser(@Param("userCode") String userCode,
                                                  @Param("now") LocalDateTime now);
}
