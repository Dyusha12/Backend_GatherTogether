package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.services.InterestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/interests")
@Tag(name = "Interests", description = "Управление интересами по мероприятиям")
public class InterestController {

    private final InterestService interestService;

    public InterestController(InterestService interestService) {
        this.interestService = interestService;
    }

    // Получение всех интересов
    @Operation(
            summary = "Получить все интересы",
            description = "Возвращает список всех интересов"
    )
    @GetMapping
    public List<Interest> getAllInterests() { //x2
        return interestService.getAllInterests();
    }

    // Получение интереса по ID
    @Operation(
            summary = "Получить интерес по ID",
            description = "Возвращает интерес по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<Interest> getInterestById(@PathVariable String id) {
        return ResponseEntity.ok(
                interestService.getInterestById(id)
        );
    }

    // Создать интерес
    @Operation(
            summary = "Создать интерес",
            description = "Создаёт новый интерес через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createInterest(
            @RequestParam String name
    ) {

        interestService.createInterest(name);

        return ResponseEntity.ok("Interest created successfully");
    }

    // Обновление интереса
    @Operation(
            summary = "Обновить интерес",
            description = "Обновляет название интереса"
    )
    @PutMapping("/{id}")
    public ResponseEntity<Interest> updateInterest(
            @PathVariable String id,
            @RequestParam String name
    ) {

        Interest updated = new Interest();
        updated.setName(name);

        return ResponseEntity.ok(
                interestService.updateInterest(id, updated)
        );
    }

    // Удаление интереса
    @Operation(
            summary = "Удалить интерес",
            description = "Удаляет интерес по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteInterest(@PathVariable String id) {

        interestService.deleteInterest(id);

        return ResponseEntity.ok("Interest deleted successfully");
    }
}
