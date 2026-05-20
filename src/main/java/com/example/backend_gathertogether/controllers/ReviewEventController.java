package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.dto.EventReviewStats;
import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.ReviewEvent;
import com.example.backend_gathertogether.services.ReviewEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/gather-together/event-reviews")
@Tag(name = "Event reviews", description = "Управление отзывами локаций")
public class ReviewEventController {

    private final ReviewEventService reviewEventService;

    public ReviewEventController(ReviewEventService reviewEventService) {
        this.reviewEventService = reviewEventService;
    }

    // Получение отзыва по ID
    @Operation(
            summary = "Получить отзыв",
            description = "Возвращает отзыв по его уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ReviewEvent> getReviewById(@PathVariable String id) {
        return ResponseEntity.ok(reviewEventService.getReviewById(id));
    }

    // Создание отзыва
    @Operation(
            summary = "Создать отзыв",
            description = "Создаёт новый отзыв через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<ReviewEvent> createReviewEvent( //x2
            @RequestParam String typeCode,
            @RequestParam String userCode,
            @RequestParam String eventCode,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment
    ) {
        ReviewEvent reviewEvent = reviewEventService.createReviewEvent(
                typeCode,
                userCode,
                eventCode,
                rating,
                comment
        );

        return ResponseEntity.ok(reviewEvent);
    }

    // Обновление отзывов
    @Operation(
            summary = "Обновить отзыв",
            description = "Редактирование рейтинга и комментария отзыва"
    )
    @PutMapping("/{id}")
    public ResponseEntity<ReviewEvent> updateReview( //x1
            @PathVariable String id,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String comment
    ) {

        return ResponseEntity.ok(
                reviewEventService.updateReviewEvent(id, rating, comment)
        );
    }

    // Удаление отзыва
    @Operation(
            summary = "Удалить отзыв",
            description = "Удаляет отзыв по его ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable String id) { //x1
        reviewEventService.deleteReviewEvent(id);
        return ResponseEntity.ok("Review deleted successfully");
    }

    // Отзывы пользователя на локацию
    @Operation(
            summary = "Отзывы пользователя",
            description = "Возвращает все отзывы на мероприятии, оставленные пользователем"
    )
    @GetMapping("/user/{userCode}")
    public List<ReviewEvent> getReviewsByUser(@PathVariable String userCode) { //x1
        return reviewEventService.getReviewsByUser(userCode);
    }

    // Отзывы мероприятий
    @Operation(
            summary = "Отзывы мероприятия",
            description = "Возвращает все отзывы для конкретного мероприятия"
    )
    @GetMapping("/event/{eventCode}")
    public List<ReviewEvent> getReviewsByEvent(@PathVariable String eventCode) { //x1
        return reviewEventService.getReviewsByEvent(eventCode);
    }

    // Средний рейтинг мероприятия
    @Operation(
            summary = "Средний рейтинг мероприятия",
            description = "Возвращает средний рейтинг мероприятия"
    )
    @GetMapping("/event/{eventCode}/average-rating")
    public ResponseEntity<Double> getAverageRatingEvent(@PathVariable String eventCode) {
        return ResponseEntity.ok(
                reviewEventService.getAverageRatingForEvent(eventCode)
        );
    }

    // Получение статистики по мероприятию
    @Operation(
            summary = "Получение оценки и количство отзывов",
            description = "Возвращает среднюю оценку всех отзывов и отображает количество отзывов"
    )
    @GetMapping("/event/{eventCode}/stats")
    public ResponseEntity<EventReviewStats> getStats( //x2
            @PathVariable String eventCode
    ) {
        Event event = reviewEventService.getEventById(eventCode);

        return ResponseEntity.ok(
                reviewEventService.getEventStats(event.getEventCode())
        );
    }
}
