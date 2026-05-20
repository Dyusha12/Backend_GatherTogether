package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.Event;
import com.example.backend_gathertogether.models.EventSession;
import com.example.backend_gathertogether.repositories.EventRepository;
import com.example.backend_gathertogether.repositories.EventSessionRepository;
import com.example.backend_gathertogether.repositories.ParticipantRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class EventCleanService {

    private final EventRepository eventRepository;
    private final EventSessionRepository sessionRepository;
    private final ParticipantRepository participantRepository;

    public EventCleanService(EventRepository eventRepository,
                             EventSessionRepository sessionRepository,
                             ParticipantRepository participantRepository) {
        this.eventRepository = eventRepository;
        this.sessionRepository = sessionRepository;
        this.participantRepository = participantRepository;
    }

    // Периодическая очистка неактуальных событий
    @Scheduled(fixedRate = 60 * 1000)
    public void cleanupEvents() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Moscow"));
        List<Event> events = eventRepository.findAll();
        for (Event event : events) {

            // Проверка типа события
            if (!"TPVNT2".equals(event.getType().getTypeCode())) {
                continue;
            }

            // Получение ближайшей сессии события
            EventSession session = sessionRepository
                    .findFirstByEvent_EventCodeOrderByDateEventAsc(event.getEventCode())
                    .orElse(null);

            if (session == null) continue;
            LocalDateTime eventTime = session.getDateEvent();

            // Расчёт времени до начала события
            long minutesLeft = Duration.between(now, eventTime).toMinutes();
            if (minutesLeft > 1440 || minutesLeft < 0) continue;

            // Подсчёт количества участников
            int participantsCount = participantRepository
                    .countBySession_SessionCode(session.getSessionCode());

            // Удаление события при недостаточном количестве участников
            if (participantsCount <= 1) {
                eventRepository.deleteById(event.getEventCode());
            }
        }
    }
}
