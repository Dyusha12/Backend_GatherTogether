package com.example.backend_gathertogether.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Events")
public class Event {

    @Id
    @Column(name = "Event_code")
    private String eventCode;

    @ManyToOne
    @JoinColumn(name = "Type_code_event")
    private TypeEvent type;

    @Column(name = "Name_event")
    private String nameEvent;

    @Column(name = "Rating")
    private BigDecimal rating;

    @ManyToOne
    @JoinColumn(name = "Location_code")
    private EventLocation location;

    @Column(name = "Description")
    private String description;

    @Column(name = "Duration_minutes")
    private Integer durationMinutes;

    @Column(name = "Minimum_age")
    private Integer minimumAge;

    @ManyToOne
    @JoinColumn(name = "Creator_code")
    @JsonIgnore
    private User creator;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "Activity_rating")
    private Integer activityRating;

    @JdbcTypeCode(java.sql.Types.BINARY)
    @Column(name = "Image", columnDefinition = "bytea")
    @JsonIgnore
    private byte[] image;

    // Геттеры и сеттеры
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

    public String getNameEvent() {
        return nameEvent;
    }

    public void setNameEvent(String nameEvent) {
        this.nameEvent = nameEvent;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public EventLocation getLocation() {
        return location;
    }

    public void setLocation(EventLocation location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getMinimumAge() {
        return minimumAge;
    }

    public void setMinimumAge(Integer minimumAge) {
        this.minimumAge = minimumAge;
    }

    public String getCreatorCode() {
        return creator != null ? creator.getUserCode() : null;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Integer getActivityRating() {
        return activityRating;
    }

    public void setActivityRating(Integer activityRating) {
        this.activityRating = activityRating;
    }

    public byte[] getImage() {
        return image;
    }
    public void setImage(byte[] image) {
        this.image = image;
    }
}
