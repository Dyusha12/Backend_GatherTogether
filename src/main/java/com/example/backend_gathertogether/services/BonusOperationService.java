package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.BonusOperation;
import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.models.User;
import com.example.backend_gathertogether.repositories.BonusOperationRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
    public List<BonusOperation> getBySessionAndUser(String sessionCode, String userCode) {
        return repository.findBySessionCode_SessionCodeAndUserCode_UserCode(sessionCode, userCode);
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

        // Получение сессии
        EventSession session = sessionRepository.findById(sessionCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        // Проверка корректности рейтинга
        if (rating == null || rating < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be >= 0"
            );
        }

        try {
            // Формирование нового кода операции
            int num = repository.findAll().stream()
                    .map(BonusOperation::getOperationCode)
                    .filter(code -> code.startsWith("BNSPRT"))
                    .map(code -> code.substring(6))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Создание идентификатора операции
            String newId = "BNSPRT" + num;

            // Создание объекта бонусной операции
            BonusOperation operation = new BonusOperation();
            operation.setOperationCode(newId);
            operation.setSessionCode(session);
            operation.setUserCode(user);
            operation.setRating(rating);
            operation.setStatus(status);
            operation.setCreatedAt(LocalDateTime.now(ZoneId.of("Europe/Moscow")));

            // Сохранение бонусной операции
            repository.save(operation);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create operation", ex);
        }
    }
}