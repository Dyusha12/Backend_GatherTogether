package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.ReviewType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewTypeRepository extends JpaRepository<ReviewType, String> {

    List<ReviewType> findAllByOrderByNameAsc();

    Optional<ReviewType> findByName(String name);

    @Modifying
    @Transactional
    @Query(value = "CALL add_type_review(:name)", nativeQuery = true)
    void addTypeReview(@Param("name") String name);
}
