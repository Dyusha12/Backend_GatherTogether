package com.example.backend_gathertogether.dto;

import java.math.BigDecimal;

public class LocationRatingStats {

    private BigDecimal averageRating;
    private long totalReviews;
    private long fiveStars;
    private long fourStars;
    private long threeStars;
    private long twoStars;
    private long oneStar;

    public LocationRatingStats(BigDecimal averageRating, long totalReviews, long fiveStars, long fourStars, long threeStars, long twoStars, long oneStar) {
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
        this.fiveStars = fiveStars;
        this.fourStars = fourStars;
        this.threeStars = threeStars;
        this.twoStars = twoStars;
        this.oneStar = oneStar;
    }

    public BigDecimal getAverageRating() { return averageRating; }
    public long getTotalReviews() { return totalReviews; }
    public long getFiveStars() { return fiveStars; }
    public long getFourStars() { return fourStars; }
    public long getThreeStars() { return threeStars; }
    public long getTwoStars() { return twoStars; }
    public long getOneStars() { return oneStar; }
}