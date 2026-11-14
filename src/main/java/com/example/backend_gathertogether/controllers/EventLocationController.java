package com.example.backend_gathertogether.controllers;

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
            description = "Создаёт новое место проведения мероприятий"
    )
    @PostMapping
    public ResponseEntity<String> createLocation(
            @RequestParam String name,
            @RequestParam String type,
            @RequestParam String address,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String url
    ) {

        locationService.createLocation(
                name,
                type,
                address,
                latitude != null ? BigDecimal.valueOf(latitude) : null,
                longitude != null ? BigDecimal.valueOf(longitude) : null,
                description != null ? description : null,
                url != null ? url : null
        );

        return ResponseEntity.ok("Location created successfully");
    }

    // Обновление локации
    @Operation(
            summary = "Обновить локацию",
            description = "Частично обновляет данные существующего места проведения мероприятий"
    )
    @PutMapping("/{id}")
    public ResponseEntity<EventLocation> updateLocation(
            @PathVariable String id,

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String url
    ) {

        return ResponseEntity.ok(
                locationService.updateLocation(
                        id,
                        name,
                        type,
                        address,
                        latitude != null ? BigDecimal.valueOf(latitude) : null,
                        longitude != null ? BigDecimal.valueOf(longitude) : null,
                        description != null ? description : null,
                        url != null ? url : null
                )
        );
    }

    // Удаление локации
    @Operation(
            summary = "Удалить локацию",
            description = "Удаляет место проведение мероприятий по её идентификатору"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable String id) {

        locationService.deleteLocation(id);

        return ResponseEntity.noContent().build();
    }

    // Поиск по адресу
    @Operation(
            summary = "Поиск локаций по адресу",
            description = "Возвращает список мест проведений мероприятий, содержащие указанный текст в адресе"
    )
    @GetMapping("/search/address")
    public ResponseEntity<List<EventLocation>> searchByAddress(@RequestParam String address) {
        return ResponseEntity.ok(locationService.searchByAddress(address));
    }

    // Поиск по названию
    @Operation(
            summary = "Поиск локаций по названию",
            description = "Возвращает список мест проведений мероприятий по названию мероприятия"
    )
    @GetMapping("/search/name")
    public ResponseEntity<List<EventLocation>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(locationService.searchByName(name));
    }
}
