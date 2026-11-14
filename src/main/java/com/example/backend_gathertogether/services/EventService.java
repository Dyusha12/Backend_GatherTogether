package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;


@Service
public class EventService {
    // Максимальный размер загружаемого файла
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    private final EventRepository eventRepository;
    private final EventLocationRepository locationRepository;
    private final UserRepository userRepository;
    private final TypeEventRepository typeEventRepository;
    private final ParticipantRepository participantRepository;

    public EventService(EventRepository eventRepository,
                        EventLocationRepository locationRepository,
                        UserRepository userRepository,
                        TypeEventRepository typeEventRepository,
                        ParticipantRepository participantRepository) {
        this.eventRepository = eventRepository;
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.typeEventRepository = typeEventRepository;
        this.participantRepository = participantRepository;
    }

    // Получение всех событий
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // Получение активных событий
    public List<Event> getActiveEvents() {
        return eventRepository.findActiveEvents(LocalDateTime.now());
    }

    // Мероприятия созданные пользователем
    public List<Event> getEventsCreatedByUser(String userCode) {
        // Проверка существования пользователя
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return eventRepository.findByCreator(user);
    }

    public List<Event> getVisitedEventsByUser(String userCode) {
        // Проверка существования пользователя
        userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return eventRepository.findVisitedEventsByUser(userCode, LocalDateTime.now());
    }

    // Получение событий по ID
    public Event getEventById(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    // Создание события через процедуру
    public String createEvent(String typeCode,
                             String nameEvent,
                             String locationCode,
                             String description,
                             Integer durationMinutes,
                             Integer minimumAge,
                             String creatorCode) {

        // Получение типа события
        TypeEvent typeEvent = typeEventRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Type not found"));

        // Получение локации
        EventLocation location = locationRepository.findById(locationCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Location not found"));

        // Получение создателя события
        User creator = userRepository.findById(creatorCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Creator not found"));


        // Проверка длительности события
        if (durationMinutes != null && durationMinutes < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Duration must be >= 0");
        }

        // Проверка минимального возраста
        if (minimumAge != null && minimumAge < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Minimum age must be >= 0");
        }

        try {
            // Получение последнего номера события
            int nextNumber = eventRepository.findAll()
                    .stream()
                    .map(Event::getEventCode)
                    .filter(code -> code.startsWith("EVT"))
                    .map(code -> code.substring(3))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода события
            String newEventCode = "EVT" + nextNumber;

            // Определение рейтинга активности
            int activityPoints;

            if ("TPVNT1".equals(typeCode)) {
                activityPoints = 100;
            }
            else if ("TPVNT2".equals(typeCode)) {
                activityPoints = 50;
            }
            else {
                activityPoints = 0;
            }

            // Создание нового события
            Event event = new Event();

            event.setEventCode(newEventCode);
            event.setType(typeEvent);
            event.setNameEvent(nameEvent);
            event.setRating(BigDecimal.valueOf(0.0));
            event.setLocation(location);
            event.setDescription(description);
            event.setDurationMinutes(durationMinutes);
            event.setMinimumAge(minimumAge);
            event.setCreator(creator);
            event.setActivityRating(activityPoints);
            event.setDateCreation(LocalDateTime.now(ZoneId.of("Europe/Moscow")));

            // Сохранение события
            eventRepository.save(event);

            return newEventCode;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create event", ex);
        }

    }

    // Обновление события
    public Event updateEvent(String eventCode,
                             String nameEvent,
                             String locationCode,
                             String description,
                             Integer durationMinutes,
                             Integer minimumAge) {

        // Получение события по идентификатору
        Event event = getEventById(eventCode);

        // Обновление названия события
        if (nameEvent != null) {
            event.setNameEvent(nameEvent);
        }

        // Обновление локации события
        if (locationCode != null) {
            event.setLocation(getLocation(locationCode));
        }

        // Обновление описания события
        if (description != null) {
            event.setDescription(description);
        }

        // Проверка и обновление минимального возраста
        if (minimumAge != null) {
            if (minimumAge < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cost must be >= 0");
            }
            event.setMinimumAge(minimumAge);
        }

        // Проверка и обновление длительности события
        if (durationMinutes != null) {
            if (durationMinutes < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Duration must be >= 0");
            }
            event.setDurationMinutes(durationMinutes);
        }

        try {
            return eventRepository.save(event);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update event", ex);
        }
    }

    // Удаление события
    public void deleteEvent(String eventCode) {
        // Проверка существования события
        if (!eventRepository.existsById(eventCode)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found");
        }
        eventRepository.deleteById(eventCode);
    }

    // Поиск по названию
    public List<Event> searchByName(String name) {
        return eventRepository.findByNameEventContainingIgnoreCase(name);
    }

    // Загрузка фотографии пользователя
    public void uploadEventPhoto(String eventCode, MultipartFile file) {

        // Проверка наличия файла
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File is empty");
        }

        // Проверка размера файла
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File too large. Max allowed size is 2MB");
        }

        String contentType = file.getContentType();

        // Проверка типа файла
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only image files are allowed");
        }

        // Получение события и сохранение изображения
        try {
            Event event = getEventById(eventCode);
            byte[] imageBytes = file.getBytes();
            event.setImage(imageBytes);
            eventRepository.save(event);

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload photo", e);
        }
    }

    // Удаление фотографии пользователя
    public void deleteEventPhoto(String eventCode) {
        Event event = getEventById(eventCode);

        // Проверка наличия фотографии
        if (event.getImage() == null || event.getImage().length == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Avatar already empty");
        }

        // Удаление фото
        event.setImage(null);
        eventRepository.save(event);
    }

    // Получение локации по идентификатору
    private EventLocation getLocation(String locationCode) {
        return locationRepository.findById(locationCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Location not found"));
    }

}
