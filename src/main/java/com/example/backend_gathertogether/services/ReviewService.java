package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.Review;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.ReviewRepository;
import com.example.backend_gathertogether.repositories.ReviewTypeRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReviewTypeRepository reviewTypeRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         UserRepository userRepository,
                         EventRepository eventRepository,
                         ReviewTypeRepository reviewTypeRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.reviewTypeRepository = reviewTypeRepository;
    }

    // Получение отзыва
    public Review getReviewById(String reviewCode) {
        return reviewRepository.findById(reviewCode)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    // Создание отзыва через процедуру
    public void createReview(String typeCode,
                             String userCode,
                             String objectCode,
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

        // Проверка на существование события
        if (eventCode != null && !eventRepository.existsById(eventCode)) {
            throw new RuntimeException("Event not found");
        }

        // Валидация рейтинга
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // Вызов процедуры
        reviewRepository.addReview(
                typeCode,
                userCode,
                objectCode,
                eventCode,
                rating,
                comment
        );
    }

    // Удаление отзыва пользователя
    public void deleteReview(String reviewCode) {
        if (!reviewRepository.existsById(reviewCode)) {
            throw new RuntimeException("Review not found");
        }
        reviewRepository.deleteById(reviewCode);
    }

    //  Получение отзывов пользователя
    public List<Review> getReviewsByUser(String userCode) {
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return reviewRepository.findByUser(user);
    }

    // Получение отзывов события
    public List<Review> getReviewsByEvent(String eventCode) {
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return reviewRepository.findByEvent(event);
    }

    // Средний рейтинг
    public Double getAverageRatingForEvent(String eventCode) {
        Event event = eventRepository.findById(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return reviewRepository.getAverageRating(event);
    }
}
