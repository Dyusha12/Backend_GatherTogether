package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Ticket;
import com.example.backend_gathertogether.services.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/gather-together/tickets")
@Tag(name = "Tickets", description = "Управление билетами на сессии")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Получить все билеты
    @Operation(
            summary = "Все билеты",
            description = "Возвращает список всех билетов"
    )
    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    // Получить билет по ID
    @Operation(
            summary = "Билет по ID",
            description = "Возвращает билет по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable String id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    // Получить билеты пользователя
    @Operation(
            summary = "Билеты пользователя",
            description = "Возвращает все билеты, принадлежащие пользователю"
    )
    @GetMapping("/user/{userCode}")
    public ResponseEntity<List<Ticket>> getByUser(@PathVariable String userCode) { //x3
        return ResponseEntity.ok(ticketService.getTicketsByUser(userCode));
    }

    // Создать билет
    @Operation(
            summary = "Создать билет",
            description = "Создаёт билет для пользователя на выбранную сессию с учётом доступности"
    )
    @PostMapping
    public ResponseEntity<?> createTicket( //x1
            @RequestParam String sessionCode,
            @RequestParam String userCode,
            @RequestParam Integer quantity
    ) {

        try {
            return ResponseEntity.ok(
                    ticketService.createTicket(sessionCode, userCode, quantity)
            );
        } catch (IllegalStateException e) {
            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // Проверка QR-кода
    @Operation(
            summary = "Проверить QR-код",
            description = "Проверяет и валидирует QR-код билета"
    )
    @PostMapping(value = "/validate-qr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ticket> validateQr(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            Ticket ticket = ticketService.validateQrCode(file.getBytes());
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Удалить билет
    @Operation(
            summary = "Удалить билет",
            description = "Удаляет билет и возвращает его в доступные для сессии"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTicket(@PathVariable String id) { //x1

        ticketService.deleteTicket(id);

        return ResponseEntity.ok("Ticket deleted");
    }

    // Билеты пользователя на сессии
    @Operation(
            summary = "Билеты пользователя на сессии",
            description = "Возвращает все билеты пользователя на конкретную сессию"
    )
    @GetMapping("/user/{userCode}/session/{sessionCode}") //x1
    public ResponseEntity<List<Ticket>> getByUserAndSession(
            @PathVariable String userCode,
            @PathVariable String sessionCode
    ) {
        return ResponseEntity.ok(
                ticketService.getTicketsByUserAndSession(userCode, sessionCode)
        );
    }
}
