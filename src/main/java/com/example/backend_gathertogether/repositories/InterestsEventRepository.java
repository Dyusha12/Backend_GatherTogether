package com.example.backend_gathertogether.repositories;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.InterestsEvent;
import com.example.backend_gathertogether.models.InterestsEventId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterestsEventRepository extends JpaRepository<InterestsEvent, InterestsEventId> {

    // Получение всех интересов, связанных с событием
    List<InterestsEvent> findByEvent (Event event);

    // Получение связей интересов по коду события
    List<InterestsEvent> findByEvent_EventCode(String eventCode);

    // Удаление всех интересов, связанных с событием
    void deleteByEvent_EventCode(String eventCode);
}