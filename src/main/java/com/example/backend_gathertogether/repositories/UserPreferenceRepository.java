package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.UserPreference;
import com.example.backend_gathertogether.models.UserPreferenceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, UserPreferenceId> {

    // Получение всех предпочтений пользователя по его коду
    @Query("SELECT p FROM UserPreference p WHERE p.id.userCode = :userCode")
    List<UserPreference> findByUserCode(@Param("userCode") String userCode);
}