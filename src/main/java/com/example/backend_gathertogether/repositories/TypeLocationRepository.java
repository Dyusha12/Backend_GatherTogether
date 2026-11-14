package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.TypeLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TypeLocationRepository extends JpaRepository<TypeLocation, String> {

    // Поиск типа локации по названию
    Optional<TypeLocation> findByTypeName(String name);

    // Получение всех типов локаций, отсортированных по названию
    List<TypeLocation> findAllByOrderByTypeNameAsc();
}
