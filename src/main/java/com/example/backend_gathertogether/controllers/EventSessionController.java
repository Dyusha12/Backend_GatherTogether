package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.services.EventSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/gather-together/sessions")
@Tag(name = "Event Sessions", description = "Управление сессиями мероприятий")
public class EventSessionController {

    private final EventSessionService sessionService;

    public EventSessionController(EventSessionService sessionService) {
        this.sessionService = sessionService;
    }

    // Получение всех сессий
    @Operation(
            summary = "Получить все сессии",
            description = "Возвращает список всех сессий мероприятий"
    )
    @GetMapping
    public ResponseEntity<List<EventSession>> getAllSessions() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    // Получение сессии по ID
    @Operation(
            summary = "Получить сессию по ID",
            description = "Возвращает сессию по её уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<EventSession> getSessionById(@PathVariable String id) { //x1
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    // Получение сессий по событию
    @Operation(
            summary = "Сессии события",
            description = "Возвращает все сессии для конкретного мероприятия"
    )
    @GetMapping("/event/{eventCode}")
    public ResponseEntity<List<EventSession>> getSessionsByEvent(@PathVariable String eventCode) {
        return ResponseEntity.ok(sessionService.getSessionsByEvent(eventCode)); //x4
    }

    // Создание сессии
    @Operation(
            summary = "Создать сессию",
            description = "Создаёт новую сессию мероприятия через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createSession( //x1
            @RequestParam String eventCode,
            @RequestParam String dateEvent,
            @RequestParam Integer numberPeople,
            @RequestParam(required = false) Double cost,
            @RequestParam(required = false) Integer ticketsTotal
    ) {

        String session = sessionService.createSession(
                eventCode,
                LocalDateTime.parse(dateEvent, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                numberPeople,
                ticketsTotal,
                cost != null ? BigDecimal.valueOf(cost) : null
        );

        return ResponseEntity.ok(session);
    }

    // Обновление сессии
    @Operation(
            summary = "Обновить сессию",
            description = "Обновляет данные сессии (кроме её кода)"
    )
    @PutMapping("/{id}")
    public ResponseEntity<EventSession> updateSession(
            @PathVariable String id,
            @RequestParam(required = false) String eventCode,
            @RequestParam(required = false) String dateEvent,
            @RequestParam(required = false) Integer numberPeople,
            @RequestParam(required = false) Integer ticketsTotal,
            @RequestParam(required = false) BigDecimal cost
    ) {

        return ResponseEntity.ok(
                sessionService.updateSession(
                        id,
                        eventCode,
                        dateEvent != null ? LocalDateTime.parse(dateEvent, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null,
                        numberPeople,
                        ticketsTotal,
                        cost
                )
        );
    }

    // Удаление сессии
    @Operation(
            summary = "Удалить сессию",
            description = "Удаляет сессию по её ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSession(@PathVariable String id) {

        sessionService.deleteSession(id);

        return ResponseEntity.ok("Session deleted successfully");
    }

    // Будущие сессии
    @Operation(
            summary = "Будущие сессии",
            description = "Возвращает все сессии, которые ещё не начались"
    )
    @GetMapping("/upcoming")
    public ResponseEntity<List<EventSession>> getUpcomingAndCurrentSessions() {
        return ResponseEntity.ok(sessionService.getUpcomingAndCurrentSessions());
    }

    // Будущие сессии события
    @Operation(
            summary = "Будущие сессии события",
            description = "Возвращает будущие сессии конкретного мероприятия"
    )
    @GetMapping("/event/{eventCode}/upcoming")
    public ResponseEntity<List<EventSession>> getUpcomingAndCurrentByEvent(@PathVariable String eventCode) { //x3
        return ResponseEntity.ok(sessionService.getUpcomingAndCurrentSessionsByEvent(eventCode));
    }
}