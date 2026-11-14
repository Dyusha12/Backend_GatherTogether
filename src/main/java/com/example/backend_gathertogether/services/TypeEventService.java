package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.repositories.TypeEventRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TypeEventService {
    private final TypeEventRepository typeEventRepository;

    public TypeEventService(TypeEventRepository typeEventRepository) {
        this.typeEventRepository = typeEventRepository;
    }

    // Получение всех типов событий
    public List<TypeEvent> getAllTypes() {
        return typeEventRepository.findAllByOrderByNameAsc();
    }

    // Получение типа события по идентификатору
    public TypeEvent getTypeById(String typeCode) {
        return typeEventRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Type not found"));
    }

    // Создание типа через процедуру
    public void createType(String name) {

        // Проверка уникальности названия
        if (typeEventRepository.findByName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Type already exists");
        }

        try {
            // Получение последнего номера типа
            int nextId = typeEventRepository.findAll().stream()
                    .map(TypeEvent::getTypeCode)
                    .filter(code -> code.startsWith("TPVNT"))
                    .map(code -> code.substring(5))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода типа
            String typeCode = "TPVNT" + nextId;

            // Создание нового типа
            TypeEvent typeEvent = new TypeEvent();

            typeEvent.setTypeCode(typeCode);
            typeEvent.setName(name);

            // Сохранение типа
            typeEventRepository.save(typeEvent);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create type event", ex);
        }
    }

    // Обновление типа
    public TypeEvent updateType(String typeCode, TypeEvent updated) {
        TypeEvent type = getTypeById(typeCode);

        // Проверка на пустое значение названия
        if (updated == null || updated.getName() == null || updated.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type name is empty"
            );
        }

        // Проверка уникальности нового названия
        if (typeEventRepository.findByName(updated.getName()).isPresent()
                && !type.getName().equals(updated.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Type with this name already exists");
        }

        type.setName(updated.getName());

        try {
            return typeEventRepository.save(type);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update type event", ex);
        }

    }

    // Удаление типа
    public void deleteType(String typeCode) {
        // Проверка существования типа события
        if (!typeEventRepository.existsById(typeCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Type not found");
        }

        typeEventRepository.deleteById(typeCode);
    }
}
