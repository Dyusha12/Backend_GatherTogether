package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.dto.EventReviewStats;
import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
    }

    // Получение локации по ID
    public Event getEventById(String eventCode) {
        return eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    // Создание отзыва на мероприятие через процедуру
    public ReviewEvent createReviewEvent(String typeCode,
                                     String userCode,
                                     String eventCode,
                                     Integer rating,
                                     String comment) {

        // Получение типа отзыва
        ReviewType reviewType = reviewTypeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review type not found"));

        // Получение пользователя
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Получение мероприятия
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Валидация рейтинга
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
        }

        // Проверка на существование отзыва от пользователя
        if (reviewEventRepository.existsByUser_UserCodeAndEvent_EventCode(userCode, eventCode)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already left a review for this event");
        }

        try {
            // Получение следующего номера отзыва
            int nextId = reviewEventRepository.findAll().stream()
                    .map(ReviewEvent::getReviewCodeEvent)
                    .filter(code -> code.startsWith("RVWES"))
                    .map(code -> code.substring(5))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода
            String reviewCode = "RVWES" + nextId;

            // Создание нового отзыва
            ReviewEvent review = new ReviewEvent();

            review.setReviewCodeEvent(reviewCode);
            review.setType(reviewType);
            review.setUser(user);
            review.setEvent(event);
            review.setRating(rating);
            review.setComment(comment);
            review.setDateCreation(LocalDateTime.now(ZoneId.of("Europe/Moscow")));

            // Сохранение отзыва
            return reviewEventRepository.save(review);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create review event", ex);
        }
    }

    // Обновление отзыва о мероприятии
    public ReviewEvent updateReviewEvent(String reviewCode,
                                               Integer rating,
                                               String comment) {

        // Получение отзыва по идентификатору
        ReviewEvent review = getReviewById(reviewCode);

        // Проверка и обновление рейтинга
        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5");
            }
            review.setRating(rating);
        }

        // Проверка и обновление комментария
        if (comment != null) {
            String trimmed = comment.trim();

            // Очистка пустого комментария
            if (trimmed.isBlank()) {
                review.setComment(null);
            } else {

                // Проверка минимальной длины комментария
                if (trimmed.length() < 5) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment must be at least 5 characters");
                }

                // Проверка на то, что комментарий состоит не только из символов и цифр
                boolean hasLetter = trimmed.chars()
                        .noneMatch(Character::isLetter);

                if (hasLetter) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment must contain letters");
                }

                review.setComment(trimmed);
            }
        }

        try {
            return reviewEventRepository.save(review);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update review event", ex);
        }
    }

    // Удаление отзыва на мероприятие
    public void deleteReviewEvent(String reviewCodeEvent) {
        if (!reviewEventRepository.existsById(reviewCodeEvent)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }
        reviewEventRepository.deleteById(reviewCodeEvent);
    }

    //  Получение отзывов пользователя
    public List<ReviewEvent> getReviewsByUser(String userCode) {
        userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return reviewEventRepository.findByUser_UserCode(userCode);
    }

    // Получение отзывов мероприятия
    public List<ReviewEvent> getReviewsByEvent(String eventCode) {
        eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        return reviewEventRepository.findByEvent_EventCode(eventCode);
    }

    // Получение среднего рейтинга мероприятия
    public Double getAverageRatingForEvent(String eventCode) {

        // Проверка существования мероприятия
        eventRepository.findById(eventCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));
        Double avg = reviewEventRepository.getAverageRating(eventCode);
        return (avg != null) ? avg : 0.0;
    }

    // Получение статистики по мероприятию
    public EventReviewStats getEventStats(String eventCode) {

        // Получение среднего рейтинга
        Double avg = reviewEventRepository.getAverageRating(eventCode);

        // Получение количества отзывов
        Long count = reviewEventRepository.getReviewCount(eventCode);

        double rating = (avg != null) ? avg : 0.0;
        long reviewCount = (count != null) ? count : 0L;

        // Формирование объекта статистики
        return new EventReviewStats(rating, reviewCount);
    }
}