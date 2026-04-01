package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventSessionService {

    private final EventSessionRepository sessionRepository;
    private final EventRepository eventRepository;

    public EventSessionService(EventSessionRepository sessionRepository,
                               EventRepository eventRepository) {
        this.sessionRepository = sessionRepository;
        this.eventRepository = eventRepository;
    }

    // Получение всех сессий
    public List<EventSession> getAllSessions() {
        return sessionRepository.findAll();
    }

    // Получение сессии по ID
    public EventSession getSessionById(String sessionCode) {
        return sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    // Получение сессии конкретного события
    public List<EventSession> getSessionsByEvent(String eventCode) {
        return sessionRepository.findByEvent_EventCode(eventCode);
    }

    // Будущие сессии
    public List<EventSession> getUpcomingSessions() {
        return sessionRepository.findByDateEventAfter(LocalDateTime.now());
    }

    // Создание сессии через процедуру
    public void createSession(String eventCode,
                              LocalDateTime date,
                              Integer people,
                              String status,
                              BigDecimal price) {

        if (!eventRepository.existsById(eventCode)) {
            throw new RuntimeException("Event not found");
        }

        if (people != null && people <= 0) {
            throw new RuntimeException("Number of people must be > 0");
        }

        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Price must be >= 0");
        }

        sessionRepository.addSession(
                eventCode,
                date,
                people,
                status != null ? status : "ACTIVE",
                price != null ? price : BigDecimal.ZERO
        );
    }

    public EventSession updateSession(String sessionCode,
                                      String eventCode,
                                      LocalDateTime dateEvent,
                                      String status) {

        EventSession session = getSessionById(sessionCode);

        // Проверки
        if (eventCode != null) {
            Event event = eventRepository.findById(eventCode)
                    .orElseThrow(() -> new RuntimeException("Event not found"));
            session.setEvent(event);
        }

        if (dateEvent != null) {
            session.setDateEvent(dateEvent);
        }

        if (status != null) {
            session.setStatus(status);
        }

        return sessionRepository.save(session);
    }

    // Удаление сессии
    public void deleteSession(String sessionCode) {
        if (!sessionRepository.existsById(sessionCode)) {
            throw new RuntimeException("Session not found");
        }
        sessionRepository.deleteById(sessionCode);
    }
}
