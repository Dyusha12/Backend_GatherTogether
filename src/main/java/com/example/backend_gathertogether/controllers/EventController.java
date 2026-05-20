package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.User;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.services.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/gather-together/events")
@Tag(name = "Events", description = "Управление мероприятиями")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Получение всех событий
    @Operation(
            summary = "Получить все события",
            description = "Возвращает список всех мероприятий"
    )
    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Получение события по ID
    @Operation(
            summary = "Получить событие по ID",
            description = "Возвращает мероприятие по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable String id) { //x5
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // Создание события
    @Operation(
            summary = "Создать мероприятие",
            description = "Создаёт новое мероприятие через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createEvent( //x1
            @RequestParam String typeCode,
            @RequestParam String nameEvent,
            @RequestParam String locationCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer durationMinutes,
            @RequestParam(required = false) Integer minimumAge,
            @RequestParam String creatorCode
    ) {
        String event = eventService.createEvent(
                typeCode,
                nameEvent,
                locationCode,
                description,
                durationMinutes,
                minimumAge,
                creatorCode
        );
        return ResponseEntity.ok(event);
    }


    // Обновление события
    @Operation(
            summary = "Обновить мероприятие",
            description = "Частично обновляет данные мероприятия"
    )
    @PatchMapping("/{id}")
    public ResponseEntity<Event> updateEvent( //x1
            @PathVariable String id,
            @RequestParam(required = false) String nameEvent,
            @RequestParam(required = false) String locationCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer durationMinutes,
            @RequestParam(required = false) Integer minimumAge
    ) {

        return ResponseEntity.ok(
                eventService.updateEvent(
                        id,
                        nameEvent,
                        locationCode,
                        description,
                        durationMinutes,
                        minimumAge
                )
        );
    }

    // Удаление события
    @Operation(
            summary = "Удалить мероприятие",
            description = "Удаляет мероприятие по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable String id) { //x1

        eventService.deleteEvent(id);

        return ResponseEntity.noContent().build();
    }

    // Поиск по названию
    @Operation(
            summary = "Поиск мероприятий",
            description = "Поиск мероприятий по названию"
    )
    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(eventService.searchByName(name));
    }

    // Получение активных мероприятий
    @Operation(
            summary = "Получить активные мероприятия",
            description = "Возвращает список актуальных мероприятий"
    )
    @GetMapping("/active")
    public ResponseEntity<List<Event>> getActiveEvents() { //x3
        return ResponseEntity.ok(eventService.getActiveEvents());
    }

    // Получение созданных пользователем мероприятий
    @Operation(
            summary = "Мои созданные мероприятия",
            description = "Возвращает список мероприятий, созданных текущим пользователем"
    )
    @GetMapping("/my-created/{userCode}")
    public ResponseEntity<List<Event>> getMyCreatedEvents(@PathVariable String userCode) {
        return ResponseEntity.ok(eventService.getEventsCreatedByUser(userCode));
    }

    // Получение посещённых мероприятий пользователя
    @Operation(
            summary = "Мои посещенные мероприятия",
            description = "Возвращает список мероприятий, в которых пользователь участвовал"
    )
    @GetMapping("/my-visited/{userCode}")
    public ResponseEntity<List<Event>> getVisitedEvents(@PathVariable String userCode) { //x2
        return ResponseEntity.ok(eventService.getVisitedEventsByUser(userCode));
    }

    // Загрузка фотографии мероприятия
    @Operation(
            summary = "Загрузить фото мероприятия",
            description = "Сохраняет фотографию мероприятия"
    )
    @PostMapping(value = "/{eventCode}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadPhoto( //x4
            @PathVariable String eventCode,
            @RequestPart("file") MultipartFile file
    ){
        eventService.uploadEventPhoto(eventCode, file);
        return ResponseEntity.ok("Photo uploaded");
    }

    // Просмотр фотографии пользователя
    @Operation(
            summary = "Получение фото мероприятия",
            description = "Позволяет просмотреть текущую картинку мероприятия"
    )
    @GetMapping("/{eventCode}/image")
    public ResponseEntity<byte[]> getPhoto(@PathVariable String eventCode) {

        Event event = eventService.getEventById(eventCode);

        if (event.getImage() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Content-Type", "image/jpeg")
                .body(event.getImage());
    }

    // Удаление фотографии пользователя
    @Operation(
            summary = "Удаление фото мероприятия",
            description = "Позволяет удалить текущую картинку мероприятия"
    )
    @DeleteMapping("/{eventCode}/image")
    public ResponseEntity<String> deleteEventPhoto(@PathVariable String eventCode) {
        eventService.deleteEventPhoto(eventCode);
        return ResponseEntity.ok("Avatar deleted");
    }
}
