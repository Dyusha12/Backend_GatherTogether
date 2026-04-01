package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.services.TypeEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gather-together/event-types")
@Tag(name = "Event Types", description = "Управление типами мероприятий")
public class TypeEventController {

    private final TypeEventService typeEventService;

    public TypeEventController(TypeEventService typeEventService) {
        this.typeEventService = typeEventService;
    }

    // Получение всех типов событий
    @Operation(
            summary = "Получить все типы мероприятий",
            description = "Возвращает список всех типов мероприятий, отсортированных по названию"
    )
    @GetMapping
    public List<TypeEvent> getAllTypes() {
        return typeEventService.getAllTypes();
    }

    // Получение типа по ID
    @Operation(
            summary = "Получить тип мероприятия",
            description = "Возвращает тип мероприятия по его коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<TypeEvent> getTypeById(@PathVariable String id) {
        return ResponseEntity.ok(
                typeEventService.getTypeById(id)
        );
    }

    // Создание типа
    @Operation(
            summary = "Создать тип мероприятия",
            description = "Создаёт новый тип мероприятия через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createType(
            @RequestParam String name
    ) {

        typeEventService.createType(name);

        return ResponseEntity.ok("Event type created successfully");
    }

    // Обновление типа
    @Operation(
            summary = "Обновить тип мероприятия",
            description = "Обновляет название типа мероприятия"
    )
    @PutMapping("/{id}")
    public ResponseEntity<TypeEvent> updateType(
            @PathVariable String id,
            @RequestParam String name
    ) {

        TypeEvent updated = new TypeEvent();
        updated.setName(name);

        return ResponseEntity.ok(
                typeEventService.updateType(id, updated)
        );
    }

    // Удаление типа
    @Operation(
            summary = "Удалить тип мероприятия",
            description = "Удаляет тип мероприятия по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteType(@PathVariable String id) {

        typeEventService.deleteType(id);

        return ResponseEntity.ok("Event type deleted successfully");
    }
}
