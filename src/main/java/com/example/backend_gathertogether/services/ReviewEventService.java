package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.dto.EventReviewStats;
import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewEventService {

    private final ReviewEventRepository reviewEventRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReviewTypeRepository reviewTypeRepository;

    public ReviewEventService(ReviewEventRepository reviewEventRepository,
                              UserRepository userRepository,
                              EventRepository eventRepository,
                              ReviewTypeRepository reviewTypeRepository) {
        this.reviewEventRepository = reviewEventRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.reviewTypeRepository = reviewTypeRepository;
    }

    // Получение отзыва
    public ReviewEvent getReviewById(String reviewCode) {
        return reviewEventRepository.findById(reviewCode)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    // Получение локации по ID
    public Event getEventById(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // Создание отзыва на мероприятие через процедуру
    public void createReviewEvent(String typeCode,
                                     String userCode,
                                     String eventCode,
                                     Integer rating,
                                     String comment) {

        // Проверка на существование типа отзыва
        if (!reviewTypeRepository.existsById(typeCode)) {
            throw new RuntimeException("Review type not found");
        }

        // Проверка на существование пользователя
        if (!userRepository.existsById(userCode)) {
            throw new RuntimeException("User not found");
        }

        // Проверка на существование мероприятия
        if (eventCode != null && !eventRepository.existsById(eventCode)) {
            throw new RuntimeException("Event not found");
        }

        // Валидация рейтинга
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // Проверка на существование отзыва от пользователя
        boolean exists = reviewEventRepository
                .existsByUser_UserCodeAndEvent_EventCode(userCode, eventCode);

        if (exists) {
            throw new RuntimeException("User already left a review for this event");
        }

        // Вызов процедуры
        reviewEventRepository.addReviewEvent(
                typeCode,
                userCode,
                eventCode,
                rating,
                comment
        );
    }

    // Обновление отзыва о мероприятии
    public ReviewEvent updateReviewEvent(String reviewCode,
                                               Integer rating,
                                               String comment) {

        ReviewEvent review = getReviewById(reviewCode);

        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new RuntimeException("Rating must be between 1 and 5");
            }
            review.setRating(rating);
        }

        if (comment != null) {
            String trimmed = comment.trim();
            if (trimmed.isBlank()) {
                review.setComment(null);
            } else {
                if (trimmed.length() < 5) {
                    throw new RuntimeException("Comment must be at least 5 characters");
                }

                // Проверка на то, что комментарий состоит не только из символов и цифр
                boolean onlyDigitsOrSymbols = trimmed.chars()
                        .noneMatch(Character::isLetter);

                if (onlyDigitsOrSymbols) {
                    throw new RuntimeException("Comment must contain letters");
                }

                review.setComment(trimmed);
            }
        }
        return reviewEventRepository.save(review);
    }

    // Удаление отзыва на мероприятие
    public void deleteReviewEvent(String reviewCodeEvent) {
        if (!reviewEventRepository.existsById(reviewCodeEvent)) {
            throw new RuntimeException("Review not found");
        }
        reviewEventRepository.deleteById(reviewCodeEvent);
    }

    //  Получение отзывов пользователя
    public List<ReviewEvent> getReviewsByUser(String userCode) {
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return reviewEventRepository.findByUser_UserCode(userCode);
    }

    // Получение отзывов мероприятия
    public List<ReviewEvent> getReviewsByEvent(String eventCode) {
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return reviewEventRepository.findByEvent_EventCode(eventCode);
    }

    // Средний рейтинг мероприятия
    public Double getAverageRatingForEvent(String eventCode) {
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return reviewEventRepository.getAverageRating(eventCode);
    }

    // Получение статистики по мероприятию
    public EventReviewStats getEventStats(String eventCode) {

        Double avg = reviewEventRepository.getAverageRating(eventCode);
        Long count = reviewEventRepository.getReviewCount(eventCode);

        double rating = (avg != null) ? avg : 0.0;
        long reviewCount = (count != null) ? count : 0L;

        return new EventReviewStats(rating, reviewCount);
    }
}