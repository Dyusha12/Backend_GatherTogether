package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.ReviewType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewTypeRepository extends JpaRepository<ReviewType, String> {

    // Получение всех типов отзывов, отсортированных по имени
    List<ReviewType> findAllByOrderByNameAsc();

    // Поиск типа отзыва по названию
    Optional<ReviewType> findByName(String name);
}
