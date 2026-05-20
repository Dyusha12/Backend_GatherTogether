package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.TypeLocation;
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

    // Поиск локаций по названию
    List<EventLocation> findByNameLocationContainingIgnoreCase(String name);

    // Поиск локаций по адресу
    List<EventLocation> findByAddressContainingIgnoreCase(String address);

    // Проверка существования локации по имени и адресу
    boolean existsByNameLocationAndAddress(String name, String address);

    // Создание локации через хранимую процедуру
    @Modifying
    @Transactional
    @Query(value = "CALL add_place(:name, :type, :address, :lat, :lon, :description, :url)", nativeQuery = true)
    void addPlace(
            @Param("name") String name,
            @Param("type")  String type,
            @Param("address") String address,
            @Param("lat") BigDecimal lat,
            @Param("lon") BigDecimal lon,
            @Param("description") String description,
            @Param("url") String url
    );
}