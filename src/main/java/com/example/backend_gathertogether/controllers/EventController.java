package com.example.backend_gathertogether.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.services.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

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
    public ResponseEntity<Event> getEventById(@PathVariable String id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // Создание события
    @Operation(
            summary = "Создать мероприятие",
            description = "Создаёт новое мероприятие через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createEvent(
            @RequestParam String typeCode,
            @RequestParam String nameEvent,
            @RequestParam String locationCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer minimumAge,
            @RequestParam String creatorCode
    ) {
        eventService.createEvent(
                typeCode,
                nameEvent,
                locationCode,
                description,
                minimumAge,
                creatorCode
        );
        return ResponseEntity.ok("Event created successfully");
    }


    // Обновление события
    @Operation(
            summary = "Обновить мероприятие",
            description = "Частично обновляет данные мероприятия"
    )
    @PatchMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable String id,
            @RequestParam(required = false) String nameEvent,
            @RequestParam(required = false) String locationCode,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer minimumAge
    ) {

        return ResponseEntity.ok(
                eventService.updateEvent(
                        id,
                        nameEvent,
                        locationCode,
                        description,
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
    public ResponseEntity<Void> deleteEvent(@PathVariable String id) {

        eventService.deleteEvent(id);

        return ResponseEntity.noContent().build();
    }

    // Получение событий пользователя
    @Operation(
            summary = "События пользователя",
            description = "Возвращает список мероприятий, созданных пользователем"
    )
    @GetMapping("/creator/{userCode}")
    public ResponseEntity<List<Event>> getEventsByCreator(@PathVariable String userCode) {
        return ResponseEntity.ok(eventService.getEventsByCreator(userCode));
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

    // Поиск по типу
    @Operation(
            summary = "Поиск мероприятий",
            description = "Поиск мероприятий по типу"
    )
    @GetMapping("/type")
    public ResponseEntity<List<Event>> getByType(@RequestParam String typeCode) {
        return ResponseEntity.ok(eventService.getByType(typeCode));
    }
}
