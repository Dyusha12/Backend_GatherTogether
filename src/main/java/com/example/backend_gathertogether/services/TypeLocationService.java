package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.TypeLocation;
import com.example.backend_gathertogether.repositories.TypeEventRepository;
import com.example.backend_gathertogether.repositories.TypeLocationRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TypeLocationService {
    private final TypeLocationRepository typeLocationRepository;

    public TypeLocationService(TypeLocationRepository typeLocationRepository) {
        this.typeLocationRepository = typeLocationRepository;
    }

    // Получение всех типов локаций
    public List<TypeLocation> getAllTypes() {
        return typeLocationRepository.findAllByOrderByTypeNameAsc();
    }

    // Получение типа по ID
    public TypeLocation getTypeById(String typeCode) {
        return typeLocationRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Type not found"));
    }

    // Создание типа через процедуру
    public void createType(String name) {

        // Проверка уникальности названия
        if (typeLocationRepository.findByTypeName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Type already exists");
        }

        try {
            // Получение последнего номера типа
            int nextId = typeLocationRepository.findAll().stream()
                    .map(TypeLocation::getTypeCode)
                    .filter(code -> code.startsWith("TPLCT"))
                    .map(code -> code.substring(5))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода типа
            String typeCode = "TPLCT" + nextId;

            // Создание нового типа
            TypeLocation typeLocation = new TypeLocation();

            typeLocation.setTypeCode(typeCode);
            typeLocation.setTypeName(name);

            // Сохранение типа
            typeLocationRepository.save(typeLocation);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create type location", ex);
        }

    }

    // Обновление типа
    public TypeLocation updateType(String typeCode, TypeLocation updated) {
        TypeLocation type = getTypeById(typeCode);

        // Проверка на пустое значение названия
        if (updated == null || updated.getTypeName() == null || updated.getTypeName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type name is empty"
            );
        }

        // Проверка уникальности нового названия
        if (typeLocationRepository.findByTypeName(updated.getTypeName()).isPresent()
                && !type.getTypeName().equals(updated.getTypeName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Type with this name already exists");
        }

        type.setTypeName(updated.getTypeName());

        try {
            return typeLocationRepository.save(type);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update type location", ex);
        }
    }

    // Удаление типа
    public void deleteType(String typeCode) {
        // Проверка существования типа события
        if (!typeLocationRepository.existsById(typeCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Type not found");
        }
        typeLocationRepository.deleteById(typeCode);
    }
}
