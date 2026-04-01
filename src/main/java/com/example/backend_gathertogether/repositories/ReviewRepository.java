package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.Review;
import com.example.backend_gathertogether.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, String> {

    List<Review> findByUser(User user);

    List<Review> findByEvent(Event event);

    List<Review> findByRatingGreaterThanEqual(Integer rating);

    @Modifying
    @Transactional
    @Query(value = "CALL add_review(:type, :user, :object, :event, :rating, :comment)", nativeQuery = true)
    void addReview(
            @Param("type") String type,
            @Param("user") String user,
            @Param("object") String object,
            @Param("event") String event,
            @Param("rating") Integer rating,
            @Param("comment") String comment
    );

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.event = :event")
    Double getAverageRating(@Param("event") Event event);
}
