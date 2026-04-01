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
public interface ReviewLocationRepository extends JpaRepository<ReviewLocation, String> {

    List<ReviewLocation> findByUser(User user);

    List<ReviewLocation> findByLocation(EventLocation location);

    List<ReviewLocation> findByRatingGreaterThanEqual(Integer rating);

    @Modifying
    @Transactional
    @Query(value = "CALL add_review_location(:type, :user, :location, :rating, :comment)", nativeQuery = true)
    void addReviewLocation(
            @Param("type") String type,
            @Param("user") String user,
            @Param("location") String location,
            @Param("rating") Integer rating,
            @Param("comment") String comment
    );

    @Query("SELECT AVG(r.rating) FROM ReviewLocation r WHERE r.location = :location")
    Double getAverageRating(@Param("location") EventLocation location);
}
