package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.BonusOperation;
import com.example.backend_gathertogether.models.BonusOperationStatus;
import com.example.backend_gathertogether.services.BonusOperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gather-together/bonus-operations")
@Tag(name = "Bonus Operations", description = "Управление рейтингом активности")
public class BonusOperationController {
    private final BonusOperationService service;

    public BonusOperationController(BonusOperationService service) {
        this.service = service;
    }

    // Получение всех операций
    @Operation(
            summary = "Получить все бонус-операции",
            description = "Возвращает список всех бонус-операций в системе"
    )
    @GetMapping
    public List<BonusOperation> getAll() {
        return service.getAll();
    }

    // Получение операции по идентификатору
    @Operation(
            summary = "Получить бонус-операцию по коду",
            description = "Возвращает бонус-операцию по её уникальному идентификатору"
    )
    @GetMapping("/{code}")
    public BonusOperation getByCode(@PathVariable String code) {
        return service.getByCode(code);
    }

    // Получение операции пользователя
    @Operation(
            summary = "Получить операции пользователя",
            description = "Возвращает все бонус-операции, связанные с указанным пользователем"
    )
    @GetMapping("/user/{userCode}")
    public List<BonusOperation> getByUserCode(@PathVariable String userCode) {
        return service.getByUserCode(userCode);
    }

    // Получение операции по сессии и пользователю
    @Operation(
            summary = "Получить операцию по сессии и пользователю",
            description = "Возвращает бонус-операцию для конкретной сессии и пользователя"
    )
    @GetMapping("/session/{sessionCode}/user/{userCode}")
    public List<BonusOperation> getBySessionAndUser(@PathVariable String sessionCode,
                                              @PathVariable String userCode) {
        return service.getBySessionAndUser(
                sessionCode,
                userCode
        );
    }

    // Создание новой операции
    @Operation(
            summary = "Создать бонус-операцию",
            description = "Создаёт новую бонус-операцию (рейтинг активности пользователя для сессии)"
    )
    @PostMapping
    public void createBonusOperation(
            @RequestParam String userCode,
            @RequestParam String sessionCode,
            @RequestParam Integer rating,
            @RequestParam BonusOperationStatus status
    ) {
        service.createBonusOperation(
                userCode,
                sessionCode,
                rating,
                status.name()
        );
    }
}
