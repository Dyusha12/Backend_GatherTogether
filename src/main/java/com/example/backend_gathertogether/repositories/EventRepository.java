package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {

    // Получение событий по создателю
    List<Event> findByCreator(User creator);

    // Поиск событий по названию
    List<Event> findByNameEventContainingIgnoreCase(String name);

    // Создание события через хранимую функцию БД
    @Transactional
    @Query(value = "SELECT add_event(:typeCode, :nameEvent, :locationCode, :description, :durationMinutes, :minimumAge, :creatorCode)", nativeQuery = true)
    String addEvent(
            @Param("typeCode") String typeCode,
            @Param("nameEvent") String nameEvent,
            @Param("locationCode") String locationCode,
            @Param("description") String description,
            @Param("durationMinutes") Integer durationMinutes,
            @Param("minimumAge") Integer minimumAge,
            @Param("creatorCode") String creatorCode
    );

    // Получение активных событий
    @Query(value = """
        SELECT DISTINCT e.* 
        FROM Events e
        INNER JOIN Event_sessions s ON e.Event_code = s.Event_code
        WHERE s.Date_event >= :now
        ORDER BY e.Name_event ASC
        """, nativeQuery = true)
    List<Event> findActiveEvents(@Param("now") LocalDateTime now);

    // Получение посещённых пользователем событий
    @Query("""
        SELECT DISTINCT e
        FROM Participant p
        JOIN p.session s
        JOIN s.event e
        WHERE p.user.userCode = :userCode
          AND s.dateEvent <= :now
        """)
    List<Event> findVisitedEventsByUser(
            @Param("userCode") String userCode,
            @Param("now") LocalDateTime now
    );
}
