package com.example.backend_gathertogether.controllers;

import com.example.backend_gathertogether.dto.LocationRatingStats;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.services.EventLocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/gather-together/locations")
@Tag(name = "Event Locations", description = "Управление местами проведения мероприятий")
public class EventLocationController {

    private final EventLocationService locationService;

    public EventLocationController(EventLocationService locationService) {
        this.locationService = locationService;
    }

    // Получение всех локаций
    @Operation(
            summary = "Получить все локации",
            description = "Возвращает список всех мест проведения мероприятий"
    )
    @GetMapping
    public ResponseEntity<List<EventLocation>> getAllLocations() {
        return ResponseEntity.ok(locationService.getAllLocations());
    }

    // Получение локации по ID
    @Operation(
            summary = "Получить локацию по ID",
            description = "Возвращает одну локацию по её уникальному коду"
    )
    @GetMapping("/{id}")
    public ResponseEntity<EventLocation> getLocationById(@PathVariable String id) {
        return ResponseEntity.ok(locationService.getLocationById(id));
    }

    // Создание локации
    @Operation(
            summary = "Создать новую локацию",
            description = "Создаёт новое место проведения мероприятия через процедуру в БД"
    )
    @PostMapping
    public ResponseEntity<String> createLocation(
            @RequestParam String name,
            @RequestParam String address,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String description
    ) {

        locationService.createLocation(
                name,
                address,
                latitude != null ? BigDecimal.valueOf(latitude) : null,
                longitude != null ? BigDecimal.valueOf(longitude) : null,
                description != null ? description : null
        );

        return ResponseEntity.ok("Location created successfully");
    }

    // Обновление локации
    @Operation(
            summary = "Обновить локацию",
            description = "Частично обновляет данные существующей локации"
    )
    @PatchMapping("/{id}")
    public ResponseEntity<EventLocation> updateLocation(
            @PathVariable String id,

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double rating,
            @RequestParam(required = false) String description
    ) {

        return ResponseEntity.ok(
                locationService.updateLocation(
                        id,
                        name,
                        address,
                        latitude != null ? BigDecimal.valueOf(latitude) : null,
                        longitude != null ? BigDecimal.valueOf(longitude) : null,
                        rating != null ? BigDecimal.valueOf(rating) : null,
                        description != null ? description : null
                )
        );
    }

    // Удаление локации
    @Operation(
            summary = "Удалить локацию",
            description = "Удаляет локацию по её ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable String id) {

        locationService.deleteLocation(id);

        return ResponseEntity.noContent().build();
    }

    // Поиск по адресу
    @Operation(
            summary = "Поиск локаций по адресу",
            description = "Возвращает список локаций, содержащих указанный текст в адресе"
    )
    @GetMapping("/search/address")
    public ResponseEntity<List<EventLocation>> searchByAddress(@RequestParam String address) {
        return ResponseEntity.ok(locationService.searchByAddress(address));
    }

    // Поиск по названию
    @Operation(
            summary = "Поиск локаций по названию",
            description = "Возвращает список локаций по названию мероприятия (без учёта регистра)"
    )
    @GetMapping("/search/name")
    public ResponseEntity<List<EventLocation>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(locationService.searchByName(name));
    }

    // Топ по рейтингу
    @Operation(
            summary = "Получить топ локаций",
            description = "Возвращает список локаций с рейтингом выше или равным заданному"
    )
    @GetMapping("/top")
    public ResponseEntity<List<EventLocation>> getTopLocations(@RequestParam BigDecimal rating) {
        return ResponseEntity.ok(locationService.getTopLocations(rating));
    }

    // Получение статистики рейтинга локации
    @Operation(
            summary = "Получение рейтинга локации",
            description = "Возвращает статистику по отзывам мероприятий на локации: средний рейтинг, общее количество отзывов и распределение оценок"
    )
    @GetMapping("/{locationCode}/rating-stats")
    public LocationRatingStats getStats(@PathVariable String locationCode) {
        return locationService.getLocationRatingStats(locationCode);
    }
}
