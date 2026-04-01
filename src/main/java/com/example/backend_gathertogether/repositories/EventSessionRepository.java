package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventSession;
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
public interface EventSessionRepository extends JpaRepository<EventSession, String> {

    // Все сессии конкретного события
    List<EventSession> findByEvent(Event event);

    // Все сессии по коду события
    List<EventSession> findByEvent_EventCode(String eventCode);

    // Будущие сессии
    List<EventSession> findByDateEventAfter(LocalDateTime date);

    // Сессии в диапазоне дат
    List<EventSession> findByDateEventBetween(LocalDateTime start, LocalDateTime end);

    // Сессии по статусу
    List<EventSession> findByStatus(String status);

    @Modifying
    @Transactional
    @Query(value = "CALL add_event_session(:event, :date, :people, :status, :price)", nativeQuery = true)
    void addSession(
            @Param("event") String eventCode,
            @Param("date") LocalDateTime date,
            @Param("people") Integer people,
            @Param("status") String status,
            @Param("price") BigDecimal price
    );
}
