package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.dto.EventRecommendation;
import com.example.backend_gathertogether.models.ReviewEvent;
import com.example.backend_gathertogether.services.UserPreferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gather-together/recommendations")
@Tag(name = "Recommendations", description = "Персональные рекомендации событий")
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;

    public UserPreferenceController(UserPreferenceService userPreferenceService) {
        this.userPreferenceService = userPreferenceService;
    }

    // Получение рекомендаций
    @Operation(
            summary = "Получить рекомендации",
            description = "Возвращает персональные рекомендации событий для пользователя"
    )
    @GetMapping
    public ResponseEntity<List<EventRecommendation>> getRecommendations( //x1
            @RequestParam String userCode,
            @RequestParam(defaultValue = "2") int limit) {

        List<EventRecommendation> recommendations =
                userPreferenceService.getPersonalRecommendations(userCode, limit);

        return ResponseEntity.ok(recommendations);
    }

    // Обновление предпочтений после отзыва
    @Operation(
            summary = "Обновить предпочтения после отзыва",
            description = "Пересчитывает предпочтения пользователя после создания отзыва"
    )
    @PostMapping("/update-preferences")
    public ResponseEntity<String> updatePreferences(@RequestBody ReviewEvent review) { //x2
        try {
            userPreferenceService.updateUserPreferencesAfterReview(review);
            return ResponseEntity.ok("Preferences updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating preferences: " + e.getMessage());
        }
    }

    // Обновление после редактирования отзыва
    @Operation(
            summary = "Обновить предпочтения после редактирования",
            description = "Обновляет предпочтения пользователя при изменении оценки отзыва"
    )
    @PostMapping("/update-preferences/edit")
    public ResponseEntity<String> updatePreferencesAfterEdit( //x1
            @RequestParam String reviewCode,
            @RequestParam Integer newRating) {

        try {
            userPreferenceService.updatePreferencesOnReviewUpdate(reviewCode, newRating);
            return ResponseEntity.ok("Preferences updated (edit)");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Обновление после удаления отзыва
    @Operation(
            summary = "Обновить предпочтения после удаления",
            description = "Корректирует предпочтения пользователя после удаления отзыва"
    )
    @PostMapping("/update-preferences/delete")
    public ResponseEntity<String> updatePreferencesAfterDelete( //x1
            @RequestParam String reviewCode) {

        try {
            userPreferenceService.updatePreferencesOnReviewDelete(reviewCode);
            return ResponseEntity.ok("Preferences updated (delete)");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
