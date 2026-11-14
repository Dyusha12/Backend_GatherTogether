package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.ReviewType;
import com.example.backend_gathertogether.services.ReviewTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/review-types")
@Tag(name = "Review Types", description = "Управление типами отзывов")
public class ReviewTypeController {

    private final ReviewTypeService reviewTypeService;

    public ReviewTypeController(ReviewTypeService reviewTypeService) {
        this.reviewTypeService = reviewTypeService;
    }

    // Получение всех типов
    @Operation(
            summary = "Получить все типы отзывов",
            description = "Возвращает список всех типов отзывов, отсортированных по названию"
    )
    @GetMapping
    public List<ReviewType> getAllTypes() {
        return reviewTypeService.getAllTypes();
    }

    // Получение типа по ID
    @Operation(
            summary = "Получить тип отзыва",
            description = "Возвращает тип отзыва по его коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ReviewType> getTypeById(@PathVariable String id) {
        return ResponseEntity.ok(
                reviewTypeService.getTypeById(id)
        );
    }

    // Создание типа
    @Operation(
            summary = "Создать тип отзыва",
            description = "Создаёт новый тип отзыва через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createType(
            @RequestParam String name
    ) {

        reviewTypeService.createType(name);

        return ResponseEntity.ok("Review type created successfully");
    }

    // Обновление типа
    @Operation(
            summary = "Обновить тип отзыва",
            description = "Обновляет название типа отзыва"
    )
    @PutMapping("/{id}")
    public ResponseEntity<ReviewType> updateType(
            @PathVariable String id,
            @RequestParam String name
    ) {

        ReviewType updated = new ReviewType();
        updated.setName(name);

        return ResponseEntity.ok(
                reviewTypeService.updateType(id, updated)
        );
    }

    // Удаление типа
    @Operation(
            summary = "Удалить тип отзыва",
            description = "Удаляет тип отзыва по его идентификатору"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteType(@PathVariable String id) {
        reviewTypeService.deleteType(id);
        return ResponseEntity.ok("Review type deleted successfully");
    }
}
