package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, String> {

    List<Event> findByCreator(User creator);

    List<Event> findByMinimumAgeLessThanEqual(Integer age);

    List<Event> findByType(TypeEvent type);

    List<Event> findByNameEventContainingIgnoreCase(String name);

    @Modifying
    @Transactional
    @Query(value = "CALL add_event(:typeCode, :nameEvent, :locationCode, :description, :minimumAge, :creatorCode)", nativeQuery = true)
    void addEvent(
            @Param("typeCode") String typeCode,
            @Param("nameEvent") String nameEvent,
            @Param("locationCode") String locationCode,
            @Param("description") String description,
            @Param("minimumAge") Integer minimumAge,
            @Param("creatorCode") String creatorCode
    );
}
