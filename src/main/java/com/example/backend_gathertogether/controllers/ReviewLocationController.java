package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.ReviewLocation;
import com.example.backend_gathertogether.services.ReviewLocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/location-reviews")
@Tag(name = "Location reviews", description = "Управление отзывами локаций")
public class ReviewLocationController {

    private final ReviewLocationService reviewLocationService;

    public ReviewLocationController(ReviewLocationService reviewLocationService) {
        this.reviewLocationService = reviewLocationService;
    }

    // Получение отзыва по ID
    @Operation(
            summary = "Получить отзыв",
            description = "Возвращает отзыв по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ReviewLocation> getReviewById(@PathVariable String id) {
        return ResponseEntity.ok(reviewLocationService.getReviewById(id));
    }

    // Создание отзыва
    @Operation(
            summary = "Создать отзыв",
            description = "Создаёт новый отзыв через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createReviewLocation(
            @RequestParam String typeCode,
            @RequestParam String userCode,
            @RequestParam String locationCode,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment
    ) {
        reviewLocationService.createReviewLocation(
                typeCode,
                userCode,
                locationCode,
                rating,
                comment
        );

        return ResponseEntity.ok("Review created successfully");
    }

    // Удаление отзыва
    @Operation(
            summary = "Удалить отзыв",
            description = "Удаляет отзыв по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable String id) {
        reviewLocationService.deleteReviewLocation(id);
        return ResponseEntity.ok("Review deleted successfully");
    }

    // Отзывы пользователя на локацию
    @Operation(
            summary = "Отзывы пользователя",
            description = "Возвращает все отзывы на локации, оставленные пользователем"
    )
    @GetMapping("/user/{userCode}")
    public List<ReviewLocation> getReviewsByUser(@PathVariable String userCode) {
        return reviewLocationService.getReviewsByUser(userCode);
    }

    // Отзывы локации
    @Operation(
            summary = "Отзывы локации",
            description = "Возвращает все отзывы для конкретной локации"
    )
    @GetMapping("/location/{locationCode}")
    public List<ReviewLocation> getReviewsByEvent(@PathVariable String locationCode) {
        return reviewLocationService.getReviewsByLocation(locationCode);
    }

    // Средний рейтинг локации
    @Operation(
            summary = "Средний рейтинг локации",
            description = "Возвращает средний рейтинг локации"
    )
    @GetMapping("/location/{locationCode}/average-rating")
    public ResponseEntity<Double> getAverageRatingLocation(@PathVariable String locationCode) {
        return ResponseEntity.ok(
                reviewLocationService.getAverageRatingForLocation(locationCode)
        );
    }
}
