package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Interest;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterestRepository extends JpaRepository<Interest, String> {

    // Поиск интереса по названию
    Optional<Interest> findByName(String name);

    // Создание интереса через хранимую процедуру
    @Modifying
    @Transactional
    @Query(value = "CALL add_interest(:name)", nativeQuery = true)
    void addInterest(@Param("name") String name);
}
