package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.ReviewType;
import com.example.backend_gathertogether.repositories.ReviewTypeRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review type not found"));
    }

    // Создание типа отзыва через процедуру
    public void createType(String name) {

        // Проверка на уникальность
        if (reviewTypeRepository.findByName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Review type already exists");
        }

        try {
            // Получение последнего номера типа
            int nextId = reviewTypeRepository.findAll().stream()
                    .map(ReviewType::getCode)
                    .filter(code -> code.startsWith("RVWTP"))
                    .map(code -> code.substring(5))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода типа
            String typeCode = "RVWTP" + nextId;

            // Создание нового типа
            ReviewType reviewType = new ReviewType();

            reviewType.setCode(typeCode);
            reviewType.setName(name);

            // Сохранение типа
            reviewTypeRepository.save(reviewType);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create review type");
        }
    }

    // Обновление типа
    public ReviewType updateType(String typeCode, ReviewType updated) {
        // Получение типа по идентификатору
        ReviewType type = getTypeById(typeCode);

        // Проверка на уникальность
        if (reviewTypeRepository.findByName(updated.getName()).isPresent()
                && !type.getName().equals(updated.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Review type with this name already exists");
        }

        type.setName(updated.getName());

        try {
            return reviewTypeRepository.save(type);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update review type", ex);
        }
    }

    // Удаление типа
    public void deleteType(String typeCode) {
        // Проверка существования типа
        if (!reviewTypeRepository.existsById(typeCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review type not found");
        }

        reviewTypeRepository.deleteById(typeCode);
    }
}
