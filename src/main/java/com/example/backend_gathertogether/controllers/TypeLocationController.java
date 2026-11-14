package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.TypeLocation;
import com.example.backend_gathertogether.services.TypeLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gather-together/location-types")
@Tag(name = "Location Types", description = "Управление типами мест проведения мероприятий")
public class TypeLocationController {

    private final TypeLocationService typeLocationService;

    public TypeLocationController(TypeLocationService typeLocationService) {
        this.typeLocationService = typeLocationService;
    }

    // Получение всех типов событий
    @Operation(
            summary = "Получить все типы локаций",
            description = "Возвращает список всех типов мест проведения мероприятий, отсортированных по названию"
    )
    @GetMapping
    public List<TypeLocation> getAllTypes() {
        return typeLocationService.getAllTypes();
    }

    // Получение типа по ID
    @Operation(
            summary = "Получить тип локации",
            description = "Возвращает тип места проведения мероприятий по его коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<TypeLocation> getTypeById(@PathVariable String id) {
        return ResponseEntity.ok(
                typeLocationService.getTypeById(id)
        );
    }

    // Создание типа
    @Operation(
            summary = "Создать тип локации",
            description = "Создаёт новый тип места проведения мероприятий "
    )
    @PostMapping
    public ResponseEntity<String> createType(@RequestParam String name) {
        typeLocationService.createType(name);
        return ResponseEntity.ok("Location type created successfully");
    }

    // Обновление типа
    @Operation(
            summary = "Обновить тип локации",
            description = "Обновляет название типа места проведения мероприятий"
    )
    @PutMapping("/{id}")
    public ResponseEntity<TypeLocation> updateType(
            @PathVariable String id,
            @RequestParam String name
    ) {

        TypeLocation updated = new TypeLocation();
        updated.setTypeName(name);

        return ResponseEntity.ok(
                typeLocationService.updateType(id, updated)
        );
    }

    // Удаление типа
    @Operation(
            summary = "Удалить тип локации",
            description = "Удаляет тип локации по его идентификатору"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteType(@PathVariable String id) {
        typeLocationService.deleteType(id);
        return ResponseEntity.ok("Location type deleted successfully");
    }
}
