package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.TypeEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TypeEventRepository extends JpaRepository<TypeEvent, String> {

    // Поиск типа события по названию
    Optional<TypeEvent> findByName(String name);

    // Получение всех типов событий, отсортированных по имени
    List<TypeEvent> findAllByOrderByNameAsc();
}