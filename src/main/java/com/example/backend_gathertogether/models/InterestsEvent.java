package com.example.backend_gathertogether.models;

import jakarta.persistence.*;

@Entity
@Table(name = "Interests_event")
public class InterestsEvent {

    @EmbeddedId
    private InterestsEventId id;

    @ManyToOne
    @MapsId("eventCode")
    @JoinColumn(name = "Event_code")
    private Event event;

    @ManyToOne
    @MapsId("interestCode")
    @JoinColumn(name = "Code_interest")
    private Interest interest;

    // Геттеры и сеттеры
    public InterestsEventId getId() {
        return id;
    }

    public void setId(InterestsEventId id) {
        this.id = id;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Interest getInterest() {
        return interest;
    }

    public void setInterest(Interest interest) {
        this.interest = interest;
    }
}