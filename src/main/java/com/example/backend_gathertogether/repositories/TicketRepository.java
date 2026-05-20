package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, String> {

    // Получение всех билетов пользователя
    List<Ticket> findByUser_UserCode(String userCode);

    // Поиск билета по его коду
    Optional<Ticket> findByTicketCode(String ticketCode);

    // Получение билетов пользователя на конкретной сессии
    List<Ticket> findByUserUserCodeAndSessionSessionCode(String userCode, String sessionCode);
}