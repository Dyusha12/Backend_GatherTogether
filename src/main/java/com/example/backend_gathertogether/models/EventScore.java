package com.example.backend_gathertogether.models;

import com.example.backend_gathertogether.dto.EventRecommendation;

public class EventScore {

    private Event event;
    private double score;

    public EventScore(Event event, double score) {
        this.event = event;
        this.score = score;
    }

    public Event getEvent() {
        return event;
    }

    public double getScore() {
        return score;
    }

    public EventRecommendation toTransform() {
        return new EventRecommendation(
                event.getEventCode(),
                event.getNameEvent(),
                event.getDescription(),
                event.getRating(),
                event.getActivityRating(),
                score
        );
    }
}