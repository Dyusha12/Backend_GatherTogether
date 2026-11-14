package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.models.TypeLocation;
import com.example.backend_gathertogether.repositories.EventLocationRepository;
import com.example.backend_gathertogether.repositories.TypeLocationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EventLocationService {

    private final EventLocationRepository locationRepository;
    private final TypeLocationRepository typeLocationRepository;

    public EventLocationService(EventLocationRepository locationRepository,  TypeLocationRepository typeLocationRepository) {
        this.locationRepository = locationRepository;
        this.typeLocationRepository = typeLocationRepository;
    }

    // Получение всех локаций
    public List<EventLocation> getAllLocations() {
        return locationRepository.findAll();
    }

    // Получение локации по ID
    public EventLocation getLocationById(String locationCode) {
        return locationRepository.findById(locationCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));
    }

    // Создание локации
    public void createLocation(String name,
                               String type,
                               String address,
                               BigDecimal lat,
                               BigDecimal lon,
                               String description,
                               String url) {

        // Получение типа локации
        TypeLocation locationType = typeLocationRepository.findById(type)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location type not found"));

        // Проверка на уникальность
        if (locationRepository.existsByNameLocationAndAddress(name, address)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Location already exists");
        }

        // Проверка URL
        if (url != null && !url.startsWith("http")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image URL");
        }

        // Валидация координат
        validateCoordinates(lat, lon);

        try {
            // Получение следующего номера локации
            int nextId = locationRepository.findAll().stream()
                    .map(EventLocation::getLocationCode)
                    .filter(code -> code.startsWith("PLC"))
                    .map(code -> code.substring(3))
                    .mapToInt(Integer::parseInt)
                    .max()
                    .orElse(0) + 1;

            // Формирование нового кода
            String locationCode = "PLC" + nextId;

            // Создание новой локации
            EventLocation location = new EventLocation();

            location.setLocationCode(locationCode);
            location.setNameLocation(name);
            location.setTypeLocation(locationType);
            location.setAddress(address);
            location.setLatitude(lat);
            location.setLongitude(lon);
            location.setDescription(description);
            location.setImageUrl(url);

            // Сохранение локации
            locationRepository.save(location);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create location", ex);
        }
    }

    // Обновление данных
    public EventLocation updateLocation(String locationCode,
                                        String name,
                                        String type,
                                        String address,
                                        BigDecimal latitude,
                                        BigDecimal longitude,
                                        String description,
                                        String url) {

        EventLocation location = getLocationById(locationCode);

        if (name != null) {
            location.setNameLocation(name);
        }

        if (type != null) {
            TypeLocation locationType = typeLocationRepository.findById(type)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Type not found"));
            location.setTypeLocation(locationType);
        }

        if (address != null) {
            location.setAddress(address);
        }

        if (latitude != null) {
            location.setLatitude(latitude);
        }

        if (longitude != null) {
            location.setLongitude(longitude);
        }

        if (description != null) {
            location.setDescription(description);
        }

        if (url != null) {
            if (!url.startsWith("http")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image URL");
            }
            location.setImageUrl(url);
        }

        // Валидация координат после обновления
        validateCoordinates(location.getLatitude(), location.getLongitude());

        try {
            return locationRepository.save(location);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update location", ex);
        }

    }

    // Удаление локации
    public void deleteLocation(String locationCode) {

        // Проверка существования локации
        if (!locationRepository.existsById(locationCode)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Location not found");
        }
        locationRepository.deleteById(locationCode);
    }

    // Поиск по адресу
    public List<EventLocation> searchByAddress(String address) {
        return locationRepository.findByAddressContainingIgnoreCase(address);
    }

    // Поиск по названию
    public List<EventLocation> searchByName(String name) {
        return locationRepository.findByNameLocationContainingIgnoreCase(name);
    }

    // Валидация координат
    private void validateCoordinates(BigDecimal lat, BigDecimal lon) {

        if (lat != null) {
            if (lat.compareTo(BigDecimal.valueOf(-90)) < 0 ||
                    lat.compareTo(BigDecimal.valueOf(90)) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Latitude must be between -90 and 90");
            }
        }

        if (lon != null) {
            if (lon.compareTo(BigDecimal.valueOf(-180)) < 0 ||
                    lon.compareTo(BigDecimal.valueOf(180)) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Longitude must be between -180 and 180");
            }
        }
    }
}
