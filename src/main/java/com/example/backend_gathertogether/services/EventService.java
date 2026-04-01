package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.EventLocationRepository;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.TypeEventRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventLocationRepository locationRepository;
    private final UserRepository userRepository;
    private final TypeEventRepository typeEventRepository;

    public EventService(EventRepository eventRepository,
                        EventLocationRepository locationRepository,
                        UserRepository userRepository,
                        TypeEventRepository typeEventRepository) {
        this.eventRepository = eventRepository;
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.typeEventRepository = typeEventRepository;
    }

    // Получение всех событий
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // Получение событий по ID
    public Event getEventById(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // Создание события через процедуру
    public void createEvent(String typeCode,
                             String nameEvent,
                             String locationCode,
                             String description,
                             Integer minimumAge,
                             String creatorCode) {

        TypeEvent type = typeEventRepository.findById(typeCode)
                .orElseThrow(() -> new RuntimeException("Type not found"));

        if (!locationRepository.existsById(locationCode)) {
            throw new RuntimeException("Location not found");
        }

        User creator = userRepository.findById(creatorCode)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        if (minimumAge != null && minimumAge < 0) {
            throw new RuntimeException("Minimum age must be >= 0");
        }

        eventRepository.addEvent(
                typeCode,
                nameEvent,
                locationCode,
                description,
                minimumAge,
                creatorCode);
    }

    // Обновление события
    public Event updateEvent(String eventCode,
                             String nameEvent,
                             String locationCode,
                             String description,
                             Integer minimumAge) {

        Event event = getEventById(eventCode);

        if (nameEvent != null) {
            event.setNameEvent(nameEvent);
        }

        if (locationCode != null) {
            event.setLocation(getLocation(locationCode));
        }
        if (description != null) {
            event.setDescription(description);
        }

        if (minimumAge != null) {
            event.setMinimumAge(minimumAge);
        }

        return eventRepository.save(event);
    }

    // Удаление события
    public void deleteEvent(String eventCode) {
        if (!eventRepository.existsById(eventCode)) {
            throw new RuntimeException("Event not found");
        }
        eventRepository.deleteById(eventCode);
    }

    // Получить события пользователя
    public List<Event> getEventsByCreator(String userCode) {
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return eventRepository.findByCreator(user);
    }

    // Поиск по названию
    public List<Event> searchByName(String name) {
        return eventRepository.findByNameEventContainingIgnoreCase(name);
    }

    // Фильтр по типу
    public List<Event> getByType(String typeCode) {
        TypeEvent type = typeEventRepository.findById(typeCode)
                .orElseThrow(() -> new RuntimeException("Type not found"));

        return eventRepository.findByType(type);
    }

    // Вспомогательный метод

    private EventLocation getLocation(String locationCode) {
        return locationRepository.findById(locationCode)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

}
