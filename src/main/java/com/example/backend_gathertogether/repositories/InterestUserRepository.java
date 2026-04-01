package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestUser;
import com.example.backend_gathertogether.models.InterestUserId;
import com.example.backend_gathertogether.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestUserRepository extends JpaRepository<InterestUser, InterestUserId> {

    List<InterestUser> findByUser(User user);

    List<InterestUser> findByInterest(Interest interest);

    void deleteByUser(User user);

    @Transactional
    void deleteByUserAndInterest(User user, Interest interest);

    boolean existsByUserAndInterest(User user, Interest interest);
}
