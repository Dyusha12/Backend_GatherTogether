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

    List<EventLocation> findByNameEventContainingIgnoreCase(String name);

    List<EventLocation> findByRatingGreaterThanEqual(BigDecimal rating);

    List<EventLocation> findByAddressContainingIgnoreCase(String address);

    boolean existsByNameEventAndAddress(String name, String address);

    @Modifying
    @Transactional
    @Query(value = "CALL add_place(:name, :address, :lat, :lon)", nativeQuery = true)
    void addPlace(
            @Param("name") String name,
            @Param("address") String address,
            @Param("lat") BigDecimal lat,
            @Param("lon") BigDecimal lon
    );
}