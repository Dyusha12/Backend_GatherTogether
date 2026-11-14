package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Interest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface InterestRepository extends JpaRepository<Interest, String> {

    // Поиск интереса по названию
    Optional<Interest> findByName(String name);
}
