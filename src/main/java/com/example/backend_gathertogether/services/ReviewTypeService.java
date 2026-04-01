package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.ReviewType;
import com.example.backend_gathertogether.repositories.ReviewTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewTypeService {

    private final ReviewTypeRepository reviewTypeRepository;

    public ReviewTypeService(ReviewTypeRepository reviewTypeRepository) {
        this.reviewTypeRepository = reviewTypeRepository;
    }

    // Получение всех типов
    public List<ReviewType> getAllTypes() {
        return reviewTypeRepository.findAllByOrderByNameAsc();
    }

    // Получение типа по ID
    public ReviewType getTypeById(String typeCode) {
        return reviewTypeRepository.findById(typeCode)
                .orElseThrow(() -> new RuntimeException("Review type not found"));
    }

    // Создание типа отзыва через процедуру
    public void createType(String name) {

        // Проверка на уникальность
        if (reviewTypeRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Review type already exists");
        }

        // Вызов процедуры
        reviewTypeRepository.addTypeReview(name);
    }

    // Обновление типа
    public ReviewType updateType(String typeCode, ReviewType updated) {

        ReviewType type = getTypeById(typeCode);

        // Проверка на уникальность
        if (reviewTypeRepository.findByName(updated.getName()).isPresent()
                && !type.getName().equals(updated.getName())) {
            throw new RuntimeException("Review type with this name already exists");
        }

        type.setName(updated.getName());

        return reviewTypeRepository.save(type);
    }

    // Удаление типа
    public void deleteType(String typeCode) {

        if (!reviewTypeRepository.existsById(typeCode)) {
            throw new RuntimeException("Review type not found");
        }

        reviewTypeRepository.deleteById(typeCode);
    }
}
