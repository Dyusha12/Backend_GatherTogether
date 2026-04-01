package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.models.Participant;
import com.example.backend_gathertogether.models.User;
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
    public ResponseEntity<Participant> register(
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        return ResponseEntity.ok(
                participantService.registerToSession(sessionCode, userCode)
        );
    }

    // Подтверждение участия
    @Operation(
            summary = "Подтвердить участие",
            description = "Подтверждает участие пользователя в мероприятии"
    )
    @PutMapping("/confirm")
    public ResponseEntity<String> confirm(
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        participantService.confirmParticipation(sessionCode, userCode);
        return ResponseEntity.ok("Participation confirmed");
    }

    // Отмена участия
    @Operation(
            summary = "Отменить участие",
            description = "Удаляет пользователя из списка участников мероприятия"
    )
    @DeleteMapping("/cancel")
    public ResponseEntity<String> cancel(
            @RequestParam String sessionCode,
            @RequestParam String userCode) {

        participantService.cancelParticipation(sessionCode, userCode);
        return ResponseEntity.ok("Participation cancelled");
    }

    // Отметка "оплачено"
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
        return ResponseEntity.ok(
                participantService.getUsersBySession(sessionCode)
        );
    }

    // Получение участия пользователя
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
