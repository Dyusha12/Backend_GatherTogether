package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.TypeEvent;
import com.example.backend_gathertogether.repositories.TypeEventRepository;
import org.springframework.stereotype.Service;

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

    // Получение типа по ID
    public TypeEvent getTypeById(String typeCode) {
        return typeEventRepository.findById(typeCode)
                .orElseThrow(() -> new RuntimeException("Type not found"));
    }

    // Создание типа через процедуру
    public void createType(String name) {

        // Проверка на уникальность
        if (typeEventRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Type already exists");
        }

        // Вызов процедуры
        typeEventRepository.addTypeEvent(name);
    }

    // Обновление типа
    public TypeEvent updateType(String typeCode, TypeEvent updated) {

        TypeEvent type = getTypeById(typeCode);

        // Проверка на уникальность
        if (typeEventRepository.findByName(updated.getName()).isPresent()
                && !type.getName().equals(updated.getName())) {
            throw new RuntimeException("Type with this name already exists");
        }

        type.setName(updated.getName());

        return typeEventRepository.save(type);
    }

    // Удаление типа
    public void deleteType(String typeCode) {

        if (!typeEventRepository.existsById(typeCode)) {
            throw new RuntimeException("Type not found");
        }

        typeEventRepository.deleteById(typeCode);
    }
}
