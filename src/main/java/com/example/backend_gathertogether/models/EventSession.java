package com.example.backend_gathertogether.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Event_sessions")
public class EventSession {

    @Id
    @Column(name = "Session_code")
    private String sessionCode;

    @ManyToOne
    @JoinColumn(name = "Event_code")
    @JsonIgnore
    private Event event;

    @Column(name = "Date_event")
    private LocalDateTime dateEvent;

    @Column(name = "Number_people")
    private Integer numberPeople;

    @Column(name = "Status")
    private String status;

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }


    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getEventCode() {
        return event != null ? event.getEventCode() : null;
    }

    public LocalDateTime getDateEvent() {
        return dateEvent;
    }

    public void setDateEvent(LocalDateTime dateEvent) {
        this.dateEvent = dateEvent;
    }

    public Integer getNumberPeople() {
        return numberPeople;
    }

    public void setNumberPeople(Integer numberPeople) {
        this.numberPeople = numberPeople;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
