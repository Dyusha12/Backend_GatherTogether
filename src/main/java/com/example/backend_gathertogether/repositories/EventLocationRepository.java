package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.EventLocation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

@Repository
public interface EventLocationRepository extends JpaRepository<EventLocation, String> {

    List<EventLocation> findByNameLocationContainingIgnoreCase(String name);

    List<EventLocation> findByRatingGreaterThanEqual(BigDecimal rating);

    List<EventLocation> findByAddressContainingIgnoreCase(String address);

    boolean existsByNameLocationAndAddress(String name, String address);

    @Modifying
    @Transactional
    @Query(value = "CALL add_place(:name, :address, :lat, :lon, :description)", nativeQuery = true)
    void addPlace(
            @Param("name") String name,
            @Param("address") String address,
            @Param("lat") BigDecimal lat,
            @Param("lon") BigDecimal lon,
            @Param("description") String description
    );

    @Query(value = """
    SELECT
        el.rating AS avg_rating,
        COUNT(re.review_code_event) AS total_reviews,
        COUNT(*) FILTER (WHERE re.rating = 5) AS five,
        COUNT(*) FILTER (WHERE re.rating = 4) AS four,
        COUNT(*) FILTER (WHERE re.rating = 3) AS three,
        COUNT(*) FILTER (WHERE re.rating = 2) AS two,
        COUNT(*) FILTER (WHERE re.rating = 1) AS one
    FROM event_location el
    LEFT JOIN events e ON e.location_code = el.location_code
    LEFT JOIN reviews_event re ON re.event_code = e.event_code
    WHERE el.location_code = :locationCode
    GROUP BY el.rating
    """, nativeQuery = true)
    Object getLocationRatingStats(@Param("locationCode") String locationCode);
}