package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.*;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewEventRepository extends JpaRepository<ReviewEvent, String> {

    // Получение всех отзывов пользователя
    List<ReviewEvent> findByUser_UserCode(String userCode);

    // Получение всех отзывов по событию
    List<ReviewEvent> findByEvent_EventCode(String eventCode);

    // Создание отзыва через хранимую функцию БД
    @Transactional
    @Query(value = "SELECT * FROM add_review_event(:type, :user, :event, :rating, :comment)", nativeQuery = true)
    ReviewEvent addReviewEvent(
            @Param("type") String type,
            @Param("user") String user,
            @Param("event") String event,
            @Param("rating") Integer rating,
            @Param("comment") String comment
    );

    // Получение среднего рейтинга события
    @Query("SELECT AVG(r.rating) FROM ReviewEvent r WHERE r.event.eventCode = :eventCode")
    Double getAverageRating(@Param("eventCode") String eventCode);

    // Получение количества отзывов события
    @Query("SELECT COUNT(r) FROM ReviewEvent r WHERE r.event.eventCode = :eventCode")
    Long getReviewCount(@Param("eventCode") String eventCode);

    // Проверка существования отзыва пользователя на событие
    boolean existsByUser_UserCodeAndEvent_EventCode(String userCode, String eventCode);
}
