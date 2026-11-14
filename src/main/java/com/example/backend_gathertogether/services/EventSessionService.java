package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    // Получение текущих и будущих сессий
    public List<EventSession> getUpcomingAndCurrentSessions() {
        return sessionRepository.findAllUpcomingAndCurrent(LocalDateTime.now());
    }

    // Получение текущих и будущих сессий конкретного мероприятия
    public List<EventSession> getUpcomingAndCurrentSessionsByEvent(String eventCode) {
        // Проверка существования мероприятия
        if (!eventRepository.existsById(eventCode)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found"
            );
        }

        return sessionRepository.findUpcomingAndCurrentByEvent(eventCode, LocalDateTime.now());
    }

    // Получение сессии по идентификатору
    public EventSession getSessionById(String sessionCode) {
        return sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Session not found"));
    }

    // Получение всех сессий конкретного мероприятия
    public List<EventSession> getSessionsByEvent(String eventCode) {
        // Проверка существования мероприятия
        if (!eventRepository.existsById(eventCode)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found"
            );
        }

        return sessionRepository.findByEvent_EventCode(eventCode);
    }

    // Создание сессии через процедуру
    public String createSession(String eventCode,
                                LocalDateTime date,
                                Integer people,
                                Integer ticketsTotal,
                                BigDecimal cost) {

        // Получение мероприятия
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Проверка количества участников
        if (people != null && people < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "People count must be >= 0"
            );
        }

        // Проверка количества билетов
        if (ticketsTotal == null || ticketsTotal < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tickets must be >= 0"
            );
        }

        // Проверка стоимости билета
        if (cost != null && cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cost must be >= 0");
        }

        // Вызов процедуры
        try {
            // Получение следующего номера сессии
            int nextNumber = sessionRepository.findAll()
                    .stream()
                    .map(EventSession::getSessionCode)
                    .filter(code -> code.startsWith("SES"))
                    .map(code -> code.substring(3))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода сессии
            String newSessionCode = "SES" + nextNumber;

            // Создание новой сессии
            EventSession session = new EventSession();

            session.setSessionCode(newSessionCode);
            session.setEvent(event);
            session.setDateEvent(date.atZone(ZoneId.of("Europe/Moscow")).toLocalDateTime());
            session.setNumberPeople(people);
            session.setCost(cost != null ? cost : BigDecimal.ZERO);
            session.setTicketsTotal(ticketsTotal);
            session.setTicketsAvailable(ticketsTotal);

            // Сохранение сессии
            sessionRepository.save(session);

            return newSessionCode;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create event session", ex);
        }

    }

    // Обновление информации о сессии
    public EventSession updateSession(String sessionCode,
                                      String eventCode,
                                      LocalDateTime dateEvent,
                                      Integer people,
                                      Integer ticketsTotal,
                                      BigDecimal cost) {

        // Получение сессии по идентификатору
        EventSession session = getSessionById(sessionCode);

        // Обновление мероприятия сессии
        if (eventCode != null) {
            Event event = eventRepository.findById(eventCode)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Event not found"));
            session.setEvent(event);
        }

        // Обновление даты проведения
        if (dateEvent != null) {
            session.setDateEvent(dateEvent);
        }

        // Проверка и обновление количества участников
        if (people != null) {
            if (people < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "People must be >= 0"
                );
            }
            session.setNumberPeople(people);
        }

        // Проверка и обновление количества билетов
        if (ticketsTotal != null) {
            if (ticketsTotal <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tickets must be > 0"
                );
            }

            // Проверка уже забронированных билетов
            if (ticketsTotal < session.getTicketsTotal() - session.getTicketsAvailable()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot reduce tickets below already booked"
                );
            }
            session.setTicketsTotal(ticketsTotal);
            session.setTicketsAvailable(ticketsTotal);
        }

        // Проверка и обновление стоимости
        if (cost != null) {
            if (cost.compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cost must be >= 0"
                );
            }
            session.setCost(cost);
        }

        try {
            return sessionRepository.save(session);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update event session", ex);
        }
    }

    // Удаление сессии
    public void deleteSession(String sessionCode) {
        if (!sessionRepository.existsById(sessionCode)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Session not found");
        }
        sessionRepository.deleteById(sessionCode);
    }
}
