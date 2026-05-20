package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.ParticipantRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ParticipantService {
    private final ParticipantRepository participantRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EventSessionRepository eventSessionRepository;

    public ParticipantService(ParticipantRepository participantRepository,
                              EventRepository eventRepository,
                              UserRepository userRepository,
                              EventSessionRepository eventSessionRepository) {
        this.participantRepository = participantRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.eventSessionRepository = eventSessionRepository;
    }

    // Получение всех участников события
    public List<User> getUsersBySession(String sessionCode) {
        EventSession session = getSession(sessionCode);
        return participantRepository.findUsersBySession(session);
    }

    // Получение всех участий пользователя в событиях
    public List<EventSession> getUserEventSessions(String userCode) {
        User user = getUser(userCode);
        return participantRepository.findSessionsByUser(user);
    }

    // Регистрация на сессию
    public Participant registerToSession(String sessionCode, String userCode) {

        EventSession session = getSession(sessionCode);
        User user = getUser(userCode);

        // Проверка на то, что пользователь уже записан
        if (participantRepository.existsBySessionAndUser(session, user)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already registered for this session");
        }

        // Проверка мест
        long count = participantRepository.countBySession(session);

        if (session.getNumberPeople() != null && count >= session.getNumberPeople() && session.getEvent().getType().getTypeCode() == "TPVNT2") {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No free places available");
        }

        // Проверка возраста (через event)
        Event event = session.getEvent();

        if (event.getMinimumAge() != null && event.getMinimumAge() > 0) {
            int userAge = calculateAge(user.getDateBirth());

            if (userAge < event.getMinimumAge() && !Objects.equals(userCode, event.getCreatorCode())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User does not meet age requirement");
            }
        }

        if (session.getDateEvent() != null && session.getDateEvent().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot register to past session");
        }

        // Создание участника
        Participant participant = new Participant();

        ParticipantId id = new ParticipantId();
        id.setSessionCode(sessionCode);
        id.setUserCode(userCode);

        participant.setId(id);
        participant.setEventSession(session);
        participant.setUser(user);
        participant.setStatus("COMING");
        participant.setPayment(false);

        try {
            return participantRepository.save(participant);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to register user on session", ex);
        }
    }

    // Подтверждение участия в событии
    public void setParticipationStatus(String sessionCode, String userCode, String status) {
        Participant participant = getParticipant(sessionCode, userCode);
        participant.setStatus(status);
        participantRepository.save(participant);
    }

    public List<EventSession> getUpcomingSessionsByUser(String userCode) {
        User user = getUser(userCode); // проверка существования пользователя
        return participantRepository.findUpcomingSessionsByUser(userCode, LocalDateTime.now());
    }

    // Отмена участия
    public void cancelParticipation(String sessionCode, String userCode) {
        Participant participant = getParticipant(sessionCode, userCode);
        participantRepository.delete(participant);
    }

    // Отметка оплаты
    public void markPaid(String sessionCode, String userCode) {
        Participant participant = getParticipant(sessionCode, userCode);
        if (participant.getPayment()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already paid");
        }
        participant.setPayment(true);
        participantRepository.save(participant);
    }

    // Получение конкретного участника
    public Participant getParticipant(String sessionCode, String userCode) {

        ParticipantId id = new ParticipantId();
        id.setSessionCode(sessionCode);
        id.setUserCode(userCode);

        return participantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found"));
    }

    public List<Participant> getParticipantsBySessionWithStatus(String sessionCode) {
        EventSession session = getSession(sessionCode);
        return participantRepository.findBySession(session);
    }

    // Получение мероприятия по идентификатору
    private Event getEvent(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // Получение сессии мероприятия по идентификатору
    private EventSession getSession(String sessionCode) {
        return eventSessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));
    }

    // Получение пользователя по идентификатору
    private User getUser(String userCode) {
        return userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    // Расчет возраста пользователя
    private int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}
