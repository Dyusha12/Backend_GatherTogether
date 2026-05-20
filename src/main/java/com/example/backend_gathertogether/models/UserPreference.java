package com.example.backend_gathertogether.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

    @EmbeddedId
    private UserPreferenceId id;

    @Column(name = "average_rating")
    private Double averageRating = 0.0;

    @Column(name = "rating_count")
    private Integer ratingCount = 0;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    public UserPreference() {
        this.lastUpdated = LocalDateTime.now();
    }

    public UserPreference(String userCode, String interestCode) {
        this.id = new UserPreferenceId(userCode, interestCode);
        this.lastUpdated = LocalDateTime.now();
    }

    // Геттеры и сеттеры
    public UserPreferenceId getId() {
        return id;
    }

    public void setId(UserPreferenceId id) {
        this.id = id;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Integer ratingCount) {
        this.ratingCount = ratingCount;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}