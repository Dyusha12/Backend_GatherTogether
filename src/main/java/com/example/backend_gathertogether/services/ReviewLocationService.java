package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewLocationService {

    private final ReviewLocationRepository reviewLocationRepository;
    private final UserRepository userRepository;
    private final EventLocationRepository eventLocationRepository;
    private final ReviewTypeRepository reviewTypeRepository;

    public ReviewLocationService(ReviewLocationRepository reviewLocationRepository,
                                 UserRepository userRepository,
                                 EventLocationRepository eventLocationRepository,
                                 ReviewTypeRepository reviewTypeRepository) {
        this.reviewLocationRepository = reviewLocationRepository;
        this.userRepository = userRepository;
        this.eventLocationRepository = eventLocationRepository;
        this.reviewTypeRepository = reviewTypeRepository;
    }

    // Получение отзыва
    public ReviewLocation getReviewById(String reviewCode) {
        return reviewLocationRepository.findById(reviewCode)
                .orElseThrow(() -> new RuntimeException("Review not found"));
    }

    // Создание отзыва на локацию через процедуру
    public void createReviewLocation(String typeCode,
                             String userCode,
                             String locationCode,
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

        // Проверка на существование локации
        if (locationCode != null && !eventLocationRepository.existsById(locationCode)) {
            throw new RuntimeException("Location not found");
        }

        // Валидация рейтинга
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // Вызов процедуры
        reviewLocationRepository.addReviewLocation(
                typeCode,
                userCode,
                locationCode,
                rating,
                comment
        );
    }

    // Удаление отзыва на локацию
    public void deleteReviewLocation(String reviewCodeLocation) {
        if (!reviewLocationRepository.existsById(reviewCodeLocation)) {
            throw new RuntimeException("Review not found");
        }
        reviewLocationRepository.deleteById(reviewCodeLocation);
    }

    //  Получение отзывов пользователя
    public List<ReviewLocation> getReviewsByUser(String userCode) {
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return reviewLocationRepository.findByUser(user);
    }

    // Получение отзывов локации
    public List<ReviewLocation> getReviewsByLocation(String locationCode) {
        EventLocation location = eventLocationRepository.findById(locationCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return reviewLocationRepository.findByLocation(location);
    }

    // Средний рейтинг локации
    public Double getAverageRatingForLocation(String locationCode) {
        EventLocation location = eventLocationRepository.findById(locationCode)
                .orElseThrow(() -> new RuntimeException("Location not found"));

        return reviewLocationRepository.getAverageRating(location);
    }
}
