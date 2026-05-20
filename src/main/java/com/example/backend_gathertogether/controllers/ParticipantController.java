package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.services.ParticipantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/participants")
@Tag(name = "Participants", description = "Управление участниками мероприятий")
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    // Регистрация на событие
    @Operation(
            summary = "Записаться на мероприятие",
            description = "Регистрирует пользователя на событие с проверкой мест и возраста"
    )
    @PostMapping("/register")
    public ResponseEntity<Participant> register( //x3
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        return ResponseEntity.ok(
                participantService.registerToSession(sessionCode, userCode)
        );
    }

    // Изменение статуса участия
    @Operation(
            summary = "Изменить статус участия",
            description = "Устанавливает статус участия пользователя в мероприятии"
    )
    @PutMapping("/status")
    public ResponseEntity<String> setStatus( //x2
            @RequestParam String sessionCode,
            @RequestParam String userCode,
            @RequestParam ParticipationStatus status) {

        participantService.setParticipationStatus(sessionCode, userCode, status.name());
        return ResponseEntity.ok("Статус обновлён: " + status);
    }

    // Получение будущих сеансов пользователя
    @Operation(
            summary = "Будущие сеансы пользователя",
            description = "Возвращает все сеансы, на которые пользователь записан и которые ещё не начались"
    )
    @GetMapping("/user/{userCode}/upcoming-sessions")
    public ResponseEntity<List<EventSession>> getUpcomingSessionsByUser(@PathVariable String userCode) { //x1
        return ResponseEntity.ok(
                participantService.getUpcomingSessionsByUser(userCode)
        );
    }

    // Отмена участия
    @Operation(
            summary = "Отменить участие",
            description = "Удаляет пользователя из списка участников мероприятия"
    )
    @DeleteMapping("/cancel")
    public ResponseEntity<String> cancel( //x2
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        participantService.cancelParticipation(sessionCode, userCode);
        return ResponseEntity.ok("Participation cancelled");
    }

    // Отметка оплаты
    @Operation(
            summary = "Отметить оплату",
            description = "Отмечает участие пользователя как оплаченное"
    )
    @PutMapping("/pay")
    public ResponseEntity<String> markAsPaid(
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        participantService.markPaid(sessionCode, userCode);
        return ResponseEntity.ok("Payment marked as completed");
    }

    // Получение участников события
    @Operation(
            summary = "Список участников события",
            description = "Возвращает всех участников конкретного мероприятия"
    )
    @GetMapping("/event-session/{sessionCode}")
    public ResponseEntity<List<User>> getUsersBySession(@PathVariable String sessionCode) {
        return ResponseEntity.ok( //x2
                participantService.getUsersBySession(sessionCode)
        );
    }

    // Получение участников со статусом
    @Operation(
            summary = "Участники с статусом",
            description = "Возвращает участников мероприятия вместе с их статусом"
    )
    @GetMapping("/event-session/{sessionCode}/participants")
    public ResponseEntity<List<Participant>> getParticipantsWithStatus( //x3
            @PathVariable String sessionCode) {

        return ResponseEntity.ok(
                participantService.getParticipantsBySessionWithStatus(sessionCode)
        );
    }

    // Получение всех событий пользователя
    @Operation(
            summary = "События пользователя",
            description = "Возвращает все участия пользователя в мероприятиях"
    )
    @GetMapping("/user/{userCode}")
    public ResponseEntity<List<EventSession>> getUserEventSession(@PathVariable String userCode) {
        return ResponseEntity.ok(
                participantService.getUserEventSessions(userCode)
        );
    }
}
