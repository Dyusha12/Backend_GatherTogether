package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.dto.EventRecommendation;
import com.example.backend_gathertogether.models.*;
import com.example.backend_gathertogether.repositories.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserPreferenceService {
    private final EventRepository eventRepository;
    private final InterestUserRepository interestUserRepository;
    private final InterestsEventRepository interestsEventRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final ReviewEventRepository reviewEventRepository;
    private final UserRepository userRepository;

    private static final double BASE_MATCH_SCORE = 30.0;
    private static final double RATING_INFLUENCE = 16.0;

    public UserPreferenceService(EventRepository eventRepository,
                                 InterestUserRepository interestUserRepository,
                                 InterestsEventRepository interestsEventRepository,
                                 UserPreferenceRepository userPreferenceRepository,
                                 ReviewEventRepository reviewEventRepository,
                                 UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.interestUserRepository = interestUserRepository;
        this.interestsEventRepository = interestsEventRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.reviewEventRepository = reviewEventRepository;
        this.userRepository = userRepository;
    }

    // Формирование персональных рекомендаций пользователя
    public List<EventRecommendation> getPersonalRecommendations(String userCode, int limit) {

        // Проверка входного идентификатора пользователя
        if (userCode == null || userCode.isEmpty()) {
            return Collections.emptyList();
        }

        // Проверка на существование пользователя
        userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Проверка корректности лимита выдачи
        if (limit <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be greater than 0");
        }

        // Получение интересов пользователя
        List<InterestUser> userInterests = interestUserRepository.findByUser_UserCode(userCode);

        // Получение предпочтений пользователя
        List<UserPreference> preferences = userPreferenceRepository.findByUserCode(userCode);

        // Проверка наличия данных для расчета
        boolean hasInterests = userInterests != null && !userInterests.isEmpty();
        boolean hasPreferences = preferences != null && !preferences.isEmpty();

        if (!hasInterests && !hasPreferences) {
            return Collections.emptyList();
        }

        // Подготовка множества интересов пользователя
        Set<String> userInterestCodes = new HashSet<>();
        if (userInterests != null) {
            for (InterestUser iu : userInterests) {
                userInterestCodes.add(iu.getInterest().getCode());
            }
        }

        // Подготовка карты пользовательских оценок
        Map<String, Double> preferenceMap = new HashMap<>();
        if (preferences != null) {
            for (UserPreference p : preferences) {
                preferenceMap.put(p.getId().getInterestCode(), p.getAverageRating());
            }
        }

        // Получение активных событий
        List<Event> events = eventRepository.findActiveEvents(LocalDateTime.now());

        // Список подходящих событий с рейтингом
        List<EventScore> primary = new ArrayList<>();

        for (Event event : events) {

            // Исключение собственных событий
            if ("TPVNT2".equals(event.getType().getTypeCode())
                    && userCode.equals(event.getCreatorCode())) {
                continue;
            }

            // Получение интересов события
            List<InterestsEvent> eventInterests = interestsEventRepository.findByEvent_EventCode(event.getEventCode());

            boolean hasMatch = false;
            double score = 0.0;
            int matchCount = 0;

            // Расчет совпадений интересов
            for (InterestsEvent ie : eventInterests) {
                String interestCode = ie.getInterest().getCode();

                // Совпадение интересов пользователя
                if (userInterestCodes.contains(interestCode)) {
                    hasMatch = true;
                    matchCount++;

                    // Базовый вклад совпадения интересов
                    score += hasPreferences ? BASE_MATCH_SCORE : BASE_MATCH_SCORE / 2; // Базовый вклад совпадения

                    // Учет пользовательского рейтинга интереса
                    Double avg = preferenceMap.get(interestCode);
                    if (avg != null) {
                        score += (avg - 3.0) * RATING_INFLUENCE;
                    }
                } else {
                    // Косвенное влияние предпочтений
                    Double avg = preferenceMap.get(interestCode);
                    if (avg != null) {
                        score += (avg - 3.0) * (RATING_INFLUENCE / 2);
                    }
                }
            }

            // Добавление случайности при отсутствии предпочтений
            if (!hasPreferences) {
                score += Math.random() * 10;
            }

            // Нормализация по количеству совпадений
            if (matchCount > 1) {
                score = score / Math.sqrt(matchCount);
            }

            // Формирование результата оценки события
            EventScore eventScore = new EventScore(event, score);

            // Добавление только релевантных событий
            if (hasMatch) {
                primary.add(eventScore);
            }
        }

        // Сортировка по убыванию рейтинга
        primary.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        if (primary.isEmpty()) {
            return Collections.emptyList();
        }

        // Ограничение результата по лимиту
        List<EventRecommendation> result = new ArrayList<>();

        for (EventScore e : primary) {
            if (result.size() >= limit) break;
            result.add(e.toTransform());
        }
        return result;
    }

    // Обновление предпочтений пользователя после добавления отзыва
    @Transactional
    public void updateUserPreferencesAfterReview(ReviewEvent review) {
        reviewEventRepository.findById(review.getReviewCodeEvent())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));

        // Проверка корректности отзыва
        if (review.getUser() == null || review.getEvent() == null || review.getRating() == null) {
            return;
        }
        String userCode = review.getUser().getUserCode();

        // Получение интересов события
        List<InterestsEvent> eventInterests = interestsEventRepository.findByEvent_EventCode(review.getEvent().getEventCode());

        // Обновление предпочтений по каждому интересу
        for (InterestsEvent ei : eventInterests) {
            String interestCode = ei.getInterest().getCode();
            UserPreferenceId prefId = new UserPreferenceId(userCode, interestCode);
            UserPreference preference = userPreferenceRepository.findById(prefId)
                    .orElse(new UserPreference(userCode, interestCode));

            // Пересчет среднего значения рейтинга
            double newAverage = ((preference.getAverageRating() * preference.getRatingCount()) + review.getRating())
                    / (preference.getRatingCount() + 1);

            preference.setAverageRating(newAverage);
            preference.setRatingCount(preference.getRatingCount() + 1);
            preference.setLastUpdated(LocalDateTime.now());

            try {
                userPreferenceRepository.save(preference);
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update user preferences", ex);
            }
        }
    }

    // Обновление предпочтений пользователя при изменении отзыва
    @Transactional
    public void updatePreferencesOnReviewUpdate(String reviewCode, Integer newRating) {

        // Получение существующего отзыва
        ReviewEvent oldReview = reviewEventRepository.findById(reviewCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));

        int oldRating = oldReview.getRating();
        oldReview.setRating(newRating);
        String userCode = oldReview.getUser().getUserCode();
        List<InterestsEvent> eventInterests = interestsEventRepository.findByEvent_EventCode(oldReview.getEvent().getEventCode());

        for (InterestsEvent ei : eventInterests) {
            String interestCode = ei.getInterest().getCode();
            UserPreferenceId id = new UserPreferenceId(userCode, interestCode);
            UserPreference pref = userPreferenceRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Preference not found"));

            double sum = pref.getAverageRating() * pref.getRatingCount();

            // Корректировка суммы рейтингов
            sum -= oldRating;
            sum += newRating;

            double newAvg = sum / pref.getRatingCount();
            pref.setAverageRating(newAvg);
            pref.setLastUpdated(LocalDateTime.now());

            try {
                userPreferenceRepository.save(pref);
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update user preferences", ex);
            }
        }
    }

    // Обновление предпочтений пользователя при удалении отзыва
    @Transactional
    public void updatePreferencesOnReviewDelete(String reviewCode) {

        // Получение удаляемого отзыва
        ReviewEvent review = reviewEventRepository.findById(reviewCode)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        String userCode = review.getUser().getUserCode();
        List<InterestsEvent> eventInterests = interestsEventRepository.findByEvent_EventCode(review.getEvent().getEventCode());

        for (InterestsEvent ei : eventInterests) {
            String interestCode = ei.getInterest().getCode();
            UserPreferenceId id = new UserPreferenceId(userCode, interestCode);
            UserPreference pref = userPreferenceRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Preference not found"));

            int count = pref.getRatingCount();

            // Удаление предпочтения при отсутствии истории
            if (count <= 1) {
                userPreferenceRepository.delete(pref);
                continue;
            }
            double sum = pref.getAverageRating() * count;

            // Корректировка суммы после удаления рейтинга
            sum -= review.getRating();

            int newCount = count - 1;
            double newAvg = sum / newCount;
            pref.setAverageRating(newAvg);
            pref.setRatingCount(newCount);
            pref.setLastUpdated(LocalDateTime.now());

            try {
                userPreferenceRepository.save(pref);
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update user preferences", ex);
            }
        }
    }
}
