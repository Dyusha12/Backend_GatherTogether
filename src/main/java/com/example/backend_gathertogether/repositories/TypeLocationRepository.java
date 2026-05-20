package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.models.TypeLocation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TypeLocationRepository extends JpaRepository<TypeLocation, String> {

    // Поиск типа локации по названию
    Optional<TypeLocation> findByTypeName(String name);

    // Получение всех типов локаций, отсортированных по названию
    List<TypeLocation> findAllByOrderByTypeNameAsc();

    // Создание типа локации через хранимую процедуру
    @Modifying
    @Transactional
    @Query(value = "CALL add_type_location(:name)", nativeQuery = true)
    void addTypeLocation(@Param("name") String name);
}
