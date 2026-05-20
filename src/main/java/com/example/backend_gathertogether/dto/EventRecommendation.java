package com.example.backend_gathertogether.dto;

import java.math.BigDecimal;

public class EventRecommendation {

    private String eventCode;
    private String nameEvent;
    private String description;
    private BigDecimal rating;
    private Integer activityRating;
    private Double recommendationScore;

    public EventRecommendation() {}

    public EventRecommendation(String eventCode, String nameEvent, String description,
                                  BigDecimal rating, Integer activityRating, Double recommendationScore) {
        this.eventCode = eventCode;
        this.nameEvent = nameEvent;
        this.description = description;
        this.rating = rating;
        this.activityRating = activityRating;
        this.recommendationScore = recommendationScore;
    }

    // Геттеры и сеттеры
    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getNameEvent() {
        return nameEvent;
    }

    public void setNameEvent(String nameEvent) {
        this.nameEvent = nameEvent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getActivityRating() {
        return activityRating;
    }

    public void setActivityRating(Integer activityRating) {
        this.activityRating = activityRating;
    }

    public Double getRecommendationScore() {
        return recommendationScore;
    }

    public void setRecommendationScore(Double recommendationScore) {
        this.recommendationScore = recommendationScore;
    }
}
