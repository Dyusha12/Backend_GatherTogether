package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.TypeEvent;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TypeEventRepository extends JpaRepository<TypeEvent, String> {

    // Поиск типа события по названию
    Optional<TypeEvent> findByName(String name);

    // Получение всех типов событий, отсортированных по имени
    List<TypeEvent> findAllByOrderByNameAsc();

    // Создание типа события через хранимую процедуру
    @Modifying
    @Transactional
    @Query(value = "CALL add_type_event(:name)", nativeQuery = true)
    void addTypeEvent(@Param("name") String name);
}