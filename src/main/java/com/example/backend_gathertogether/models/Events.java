package com.example.backend_gathertogether.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Events")
public class Events {

    @Id
    @Column(name = "Event_code")
    private String eventCode;

    @ManyToOne
    @JoinColumn(name = "Type_code_event")
    private TypeEvent type;

    @Column(name = "Number_people")
    private Integer numberPeople;

    @ManyToOne
    @JoinColumn(name = "Location_code")
    private EventLocation location;

    @Column(name = "Date_event")
    private LocalDateTime dateEvent;

    @Column(name = "Description")
    private String description;

    @Column(name = "Name_event")
    private String nameEvent;

    @Column(name = "Minimum_age")
    private Integer minimumAge;

    @ManyToOne
    @JoinColumn(name = "Creator_code")
    private Users creator;

    @Column(name = "Status")
    private String status;

    @Column(name = "Cost")
    private BigDecimal cost;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public TypeEvent getType() {
        return type;
    }

    public void setType(TypeEvent type) {
        this.type = type;
    }

    public Integer getNumberPeople() {
        return numberPeople;
    }

    public void setNumberPeople(Integer numberPeople) {
        this.numberPeople = numberPeople;
    }

    public EventLocation getLocation() {
        return location;
    }

    public void setLocation(EventLocation location) {
        this.location = location;
    }

    public LocalDateTime getDateEvent() {
        return dateEvent;
    }

    public void setDateEvent(LocalDateTime dateEvent) {
        this.dateEvent = dateEvent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNameEvent() {
        return nameEvent;
    }

    public void setNameEvent(String nameEvent) {
        this.nameEvent = nameEvent;
    }

    public Integer getMinimumAge() {
        return minimumAge;
    }

    public void setMinimumAge(Integer minimumAge) {
        this.minimumAge = minimumAge;
    }

    public Users getCreator() {
        return creator;
    }

    public void setCreator(Users creator) {
        this.creator = creator;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
