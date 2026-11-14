package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.BonusOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BonusOperationRepository
        extends JpaRepository<BonusOperation, String> {

    // Получение всех бонус-операций пользователя
    List<BonusOperation> findByUserCode_UserCode(String userCode);

    // Получение бонус-операции по сессии и пользователю
    List<BonusOperation> findBySessionCode_SessionCodeAndUserCode_UserCode(
            String sessionCode,
            String userCode
    );
}
