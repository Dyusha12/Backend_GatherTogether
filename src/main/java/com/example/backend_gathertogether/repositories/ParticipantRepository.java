package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, ParticipantId> {

    List<Participant> findBySession(EventSession session);

    List<Participant> findEventSessionsByUser(User user);

    List<Participant> findBySessionAndStatus(EventSession session, String status);

    List<Participant> findByUserAndStatus(User user, String status);

    boolean existsBySessionAndUser(EventSession session, User user);

    long countBySession(EventSession session);

    @Query("SELECT p.session FROM Participant p WHERE p.user = :user")
    List<Event> findEventsByUser(@Param("user") User user);

    @Query("SELECT p.user FROM Participant p WHERE p.session = :session")
    List<User> findUsersBySession(@Param("session") EventSession session);

    @Query("SELECT p.session FROM Participant p WHERE p.user = :user")
    List<EventSession> findSessionsByUser(@Param("user") User user);
}
