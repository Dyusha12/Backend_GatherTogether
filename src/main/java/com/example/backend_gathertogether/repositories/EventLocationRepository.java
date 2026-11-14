package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.EventLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface EventLocationRepository extends JpaRepository<EventLocation, String> {

    // Поиск локаций по названию
    List<EventLocation> findByNameLocationContainingIgnoreCase(String name);

    // Поиск локаций по адресу
    List<EventLocation> findByAddressContainingIgnoreCase(String address);

    // Проверка существования локации по имени и адресу
    boolean existsByNameLocationAndAddress(String name, String address);
}