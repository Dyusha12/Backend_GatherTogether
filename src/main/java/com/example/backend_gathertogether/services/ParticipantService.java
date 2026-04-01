package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.ParticipantRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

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
            throw new RuntimeException("User already registered for this session");
        }

        // Проверка мест
        long count = participantRepository.countBySession(session);

        if (session.getNumberPeople() != null && count >= session.getNumberPeople()) {
            throw new RuntimeException("No free places available");
        }

        // Проверка возраста (через event)
        Event event = session.getEvent();

        if (event.getMinimumAge() != null && event.getMinimumAge() > 0) {
            int userAge = calculateAge(user.getDateBirth());

            if (userAge < event.getMinimumAge()) {
                throw new RuntimeException("User does not meet age requirement");
            }
        }

        // Создание участника
        Participant participant = new Participant();

        ParticipantId id = new ParticipantId();
        id.setSessionCode(sessionCode);
        id.setUserCode(userCode);

        participant.setId(id);
        participant.setEventSession(session);
        participant.setUser(user);
        participant.setStatus("PENDING");
        participant.setPayment(false);

        return participantRepository.save(participant);
    }

    // Подтверждение участия в событии
    public void confirmParticipation(String sessionCode, String userCode) {

        Participant participant = getParticipant(sessionCode, userCode);

        participant.setStatus("CONFIRMED");

        participantRepository.save(participant);
    }

    // Отмена участия
    public void cancelParticipation(String sessionCode, String userCode) {

        Participant participant = getParticipant(sessionCode, userCode);

        participantRepository.delete(participant);
    }

    // Отметка оплаты
    public void markPaid(String sessionCode, String userCode) {

        Participant participant = getParticipant(sessionCode, userCode);

        participant.setPayment(true);

        participantRepository.save(participant);
    }

    // Получение конкретного участника
    public Participant getParticipant(String sessionCode, String userCode) {

        ParticipantId id = new ParticipantId();
        id.setSessionCode(sessionCode);
        id.setUserCode(userCode);

        return participantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
    }

    // Вспомогательные методы

    private Event getEvent(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    private EventSession getSession(String sessionCode) {
        return eventSessionRepository.findById(sessionCode)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    private User getUser(String userCode) {
        return userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}
