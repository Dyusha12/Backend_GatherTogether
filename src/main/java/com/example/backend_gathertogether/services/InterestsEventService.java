package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.InterestRepository;
import com.example.backend_gathertogether.repositories.InterestsEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InterestsEventService {
    private final InterestsEventRepository interestsEventRepository;
    private final EventRepository eventRepository;
    private final InterestRepository interestRepository;

    public InterestsEventService(InterestsEventRepository interestsEventRepository,
                                EventRepository eventRepository,
                                InterestRepository interestRepository) {
        this.interestsEventRepository = interestsEventRepository;
        this.eventRepository = eventRepository;
        this.interestRepository = interestRepository;
    }

    // Добавление интереса к событию
    @Transactional
    public void addInterestToEvent(String eventCode, String interestCode) {

        // Получение события по идентификатору
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Получение интереса по идентификатору
        Interest interest = interestRepository.findById(interestCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interest not found"));

        // Формирование составного идентификатора связи
        InterestsEventId id = new InterestsEventId();
        id.setEventCode(eventCode);
        id.setInterestCode(interestCode);

        // Проверка существования связи
        if (interestsEventRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Interest already added to event"
            );
        }

        // Создание новой связи между событием и интересом
        InterestsEvent entity = new InterestsEvent();
        entity.setId(id);
        entity.setEvent(event);
        entity.setInterest(interest);

        try {
            interestsEventRepository.save(entity);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to add interest for event", ex);
        }
    }

    // Получение интересов события
    public List<Interest> getInterestsByEvent(String eventCode) {
        // Получение события по идентификатору
        Event event = getEvent(eventCode);

        // Получение списка связей события и интересов
        List<InterestsEvent> relations = interestsEventRepository.findByEvent(event);

        // Преобразование связей в список интересов
        return relations.stream()
                .map(InterestsEvent::getInterest)
                .toList();
    }

    // Удаление конкретного интереса у события
    @Transactional
    public void removeInterestFromEvent(String eventCode, String interestCode) {
        // Формирование составного идентификатора связи
        InterestsEventId id = new InterestsEventId();
        id.setEventCode(eventCode);
        id.setInterestCode(interestCode);

        // Проверка существования связи
        if (!interestsEventRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Relation not found"
            );
        }

        // Удаление связи
        interestsEventRepository.deleteById(id);
    }

    // Удаление всех интересов события
    @Transactional
    public void clearEventInterests(String eventCode) {
        // Проверка существования события
        if (!eventRepository.existsById(eventCode)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found"
            );
        }

        // Удаление всех связей события с интересами
        interestsEventRepository.deleteByEvent_EventCode(eventCode);
    }

    // Получение события по идентификатору
    private Event getEvent(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }
}