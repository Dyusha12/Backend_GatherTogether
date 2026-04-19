package com.example.backend_gathertogether.services;

import com.example.backend_gathertogether.dto.LocationRatingStats;
import com.example.backend_gathertogether.models.EventLocation;
import com.example.backend_gathertogether.repositories.EventLocationRepository;
import com.example.backend_gathertogether.repositories.ReviewEventRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EventLocationService {

    private final EventLocationRepository locationRepository;

    public EventLocationService(EventLocationRepository locationRepository,  ReviewEventRepository reviewEventRepository) {
        this.locationRepository = locationRepository;
    }

    // Получение всех локаций
    public List<EventLocation> getAllLocations() {
        return locationRepository.findAll();
    }

    // Получение локации по ID
    public EventLocation getLocationById(String locationCode) {
        return locationRepository.findById(locationCode)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    // Создание локации
    public void createLocation(String name,
                               String address,
                               BigDecimal lat,
                               BigDecimal lon,
                               String description) {

        // Проверка на уникальность
        if (locationRepository.existsByNameLocationAndAddress(name, address)) {
            throw new RuntimeException("Location already exists");
        }

        // Валидация координат
        validateCoordinates(lat, lon);

        // Вызов процедуры
        locationRepository.addPlace(name, address, lat, lon,  description);
    }

    // Обновление данных
    public EventLocation updateLocation(String locationCode,
                                        String name,
                                        String address,
                                        BigDecimal latitude,
                                        BigDecimal longitude,
                                        BigDecimal rating,
                                        String description) {

        EventLocation location = getLocationById(locationCode);

        if (name != null) {
            location.setNameLocation(name);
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

        if (rating != null) {
            location.setRating(rating);
        }

        if (description != null) {
            location.setDescription(description);
        }

        // Валидация координат после обновления
        validateCoordinates(location.getLatitude(), location.getLongitude());

        return locationRepository.save(location);
    }

    // Удаление локации
    public void deleteLocation(String locationCode) {
        if (!locationRepository.existsById(locationCode)) {
            throw new RuntimeException("Location not found");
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

    // Локации с высоким рейтингом
    public List<EventLocation> getTopLocations(BigDecimal rating) {
        return locationRepository.findByRatingGreaterThanEqual(rating);
    }

    // Валидация координат
    private void validateCoordinates(BigDecimal lat, BigDecimal lon) {

        if (lat != null) {
            if (lat.compareTo(BigDecimal.valueOf(-90)) < 0 ||
                    lat.compareTo(BigDecimal.valueOf(90)) > 0) {
                throw new RuntimeException("Latitude must be between -90 and 90");
            }
        }

        if (lon != null) {
            if (lon.compareTo(BigDecimal.valueOf(-180)) < 0 ||
                    lon.compareTo(BigDecimal.valueOf(180)) > 0) {
                throw new RuntimeException("Longitude must be between -180 and 180");
            }
        }
    }

    // Получение статистики рейтинга локации
    public LocationRatingStats getLocationRatingStats(String locationCode) {

        Object row = locationRepository.getLocationRatingStats(locationCode);
        Object[] r = (Object[]) row;

        // Преобразование результата в dto
        return new LocationRatingStats(
                (BigDecimal) r[0],
                ((Number) r[1]).longValue(),

                ((Number) r[2]).longValue(),
                ((Number) r[3]).longValue(),
                ((Number) r[4]).longValue(),
                ((Number) r[5]).longValue(),
                ((Number) r[6]).longValue()
        );
    }
}
