package com.example.backend_gathertogether.dto;

public class EventReviewStats {

    private Double rating;
    private Long reviewCount;

    public EventReviewStats(double rating, Long reviewCount) {
        this.rating = rating;
        this.reviewCount = reviewCount;
    }

    // Геттеры и сеттеры
    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Long reviewCount) {
        this.reviewCount = reviewCount;
    }
}
