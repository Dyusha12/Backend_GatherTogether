package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.models.Interest;
import com.example.backend_gathertogether.models.InterestsEvent;
import com.example.backend_gathertogether.services.InterestsEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gather-together/event-interests")
@Tag(name = "Event Interests", description = "Управление интересами мероприятий")
public class InterestsEventController {

    private final InterestsEventService eventInterestService;

    public InterestsEventController(InterestsEventService eventInterestService) {
        this.eventInterestService = eventInterestService;
    }

    // Добавление интереса к событию
    @Operation(
            summary = "Добавить интерес к событию",
            description = "Связывает интерес с мероприятием"
    )
    @PostMapping
    public void addInterest( //x1
            @RequestParam String eventCode,
            @RequestParam String interestCode
    ) {
        eventInterestService.addInterestToEvent(eventCode, interestCode);
    }

    // Получение интересов события
    @Operation(
            summary = "Получить интересы события",
            description = "Возвращает список интересов конкретного мероприятия"
    )
    @GetMapping("/event/{eventCode}")
    public List<Interest> getByEvent(@PathVariable String eventCode) { //x3
        return eventInterestService.getInterestsByEvent(eventCode);
    }

    // Удаление одного интереса
    @Operation(
            summary = "Удалить интерес",
            description = "Удаляет конкретный интерес у мероприятия"
    )
    @DeleteMapping
    public void deleteInterest(
            @RequestParam String eventCode,
            @RequestParam String interestCode
    ) {
        eventInterestService.removeInterestFromEvent(eventCode, interestCode);
    }

    // Удаление всех интересов события
    @Operation(
            summary = "Очистить интересы события",
            description = "Удаляет все интересы у мероприятия"
    )
    @DeleteMapping("/event/{eventCode}")
    public void clearEvent(@PathVariable String eventCode) {
        eventInterestService.clearEventInterests(eventCode);
    }
}