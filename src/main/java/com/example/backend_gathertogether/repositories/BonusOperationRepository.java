package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.BonusOperation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BonusOperationRepository
        extends JpaRepository<BonusOperation, String> {

    // Получение всех бонус-операций пользователя
    List<BonusOperation> findByUserCode_UserCode(String userCode);

    // Получение бонус-операции по сессии и пользователю
    Optional<BonusOperation> findBySessionCode_SessionCodeAndUserCode_UserCode(
            String sessionCode,
            String userCode
    );

    // Вызов хранимой процедуры создания бонус-операции
    @Transactional
    @Modifying
    @Query(value = """
        CALL add_bonus_operation(:userCode, :sessionCode, :rating, :status) """, nativeQuery = true)
    void addBonusOperation(
            @Param("userCode") String userCode,
            @Param("sessionCode")  String sessionCode,
            @Param("rating") Integer rating,
            @Param("status") String status
    );
}
