package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Review;
import com.example.backend_gathertogether.services.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/reviews")
@Tag(name = "Reviews", description = "Управление отзывами на лругих пользователей")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Получение отзыва по ID
    @Operation(
            summary = "Получить отзыв",
            description = "Возвращает отзыв по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable String id) {
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    // Создание отзыва
    @Operation(
            summary = "Создать отзыв",
            description = "Создаёт новый отзыв через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createReview(
            @RequestParam String typeCode,
            @RequestParam String userCode,
            @RequestParam String objectCode,
            @RequestParam String eventCode,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment
    ) {
        reviewService.createReview(
                typeCode,
                userCode,
                objectCode,
                eventCode,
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
        reviewService.deleteReview(id);
        return ResponseEntity.ok("Review deleted successfully");
    }

    // Отзывы пользователя
    @Operation(
            summary = "Отзывы пользователя",
            description = "Возвращает все отзывы, оставленные пользователем"
    )
    @GetMapping("/user/{userCode}")
    public List<Review> getReviewsByUser(@PathVariable String userCode) {
        return reviewService.getReviewsByUser(userCode);
    }

    // Отзывы события
    @Operation(
            summary = "Отзывы события",
            description = "Возвращает все отзывы для конкретного мероприятия"
    )
    @GetMapping("/event/{eventCode}")
    public List<Review> getReviewsByEvent(@PathVariable String eventCode) {
        return reviewService.getReviewsByEvent(eventCode);
    }

    // Средний рейтинг события
    @Operation(
            summary = "Средний рейтинг события",
            description = "Возвращает средний рейтинг мероприятия"
    )
    @GetMapping("/event/{eventCode}/average-rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable String eventCode) {
        return ResponseEntity.ok(
                reviewService.getAverageRatingForEvent(eventCode)
        );
    }
}
