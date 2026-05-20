package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.BonusOperation;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.BonusOperationRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BonusOperationService {

    private final BonusOperationRepository repository;
    private final UserRepository userRepository;
    private final EventSessionRepository sessionRepository;

    public BonusOperationService(BonusOperationRepository repository,
                                 UserRepository userRepository,
                                 EventSessionRepository sessionRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    // Получение списка всех бонусных операций
    public List<BonusOperation> getAll() {
        return repository.findAll();
    }

    // Получение бонусной операции по коду
    public BonusOperation getByCode(String code) {
        return repository.findById(code)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Operation not found"));
    }

    // Получение операций конкретного пользователя
    public List<BonusOperation> getByUserCode(String userCode) {
        // Проверка существования пользователя
        if (!userRepository.existsById(userCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        return repository.findByUserCode_UserCode(userCode);
    }

    // Получение операции по сессии и пользователю
    public BonusOperation getBySessionAndUser(String sessionCode, String userCode) {
        return repository.findBySessionCode_SessionCodeAndUserCode_UserCode(sessionCode, userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Operation not found"));
    }

    // Создание операции через процедуру
    public void createBonusOperation(String userCode,
                                     String sessionCode,
                                     Integer rating,
                                     String status)
    {
        // Получение пользователя по идентификатору
        User user = userRepository.findById(userCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Проверка существования сессии
        sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        // Проверка корректности рейтинга
        if (rating == null || rating < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be >= 0"
            );
        }

        try {
            // Вызов процедуры создания операции
            repository.addBonusOperation(
                    userCode,
                    sessionCode,
                    rating,
                    status
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create operation", ex);
        }
    }
}