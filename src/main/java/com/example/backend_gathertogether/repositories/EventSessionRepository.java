package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.EventSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventSessionRepository extends JpaRepository<EventSession, String> {

    // Все сессии по коду события
    List<EventSession> findByEvent_EventCode(String eventCode);

    // Получение первой (самой ранней) сессии события
    Optional<EventSession> findFirstByEvent_EventCodeOrderByDateEventAsc(String eventCode);

    // Получение всех текущих и будущих сессий
    @Query("SELECT s FROM EventSession s WHERE s.dateEvent >= :now ORDER BY s.dateEvent ASC")
    List<EventSession> findAllUpcomingAndCurrent(@Param("now") LocalDateTime now);

    // Получение текущих и будущих сессий конкретного события
    @Query("SELECT s FROM EventSession s " +
            "WHERE s.event.eventCode = :eventCode " +
            "AND s.dateEvent >= :now " +
            "ORDER BY s.dateEvent ASC")
    List<EventSession> findUpcomingAndCurrentByEvent(
            @Param("eventCode") String eventCode,
            @Param("now") LocalDateTime now);
}
