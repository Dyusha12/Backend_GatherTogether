package com.example.backend_gathertogether.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Reviews_event")
public class ReviewEvent {

    @Id
    @Column(name = "Review_code_event")
    private String reviewCodeEvent;

    @ManyToOne
    @JoinColumn(name = "Review_type_code")
    @JsonIgnore
    private ReviewType type;

    @ManyToOne
    @JoinColumn(name = "User_code")
    private User user;

    @ManyToOne
    @JoinColumn(name = "Event_Code")
    private Event event;

    @Column(name = "Rating")
    private Integer rating;

    @Column(name = "Comment")
    private String comment;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    // Геттеры и сеттеры
    public String getReviewCodeEvent() {
        return reviewCodeEvent;
    }

    public void setReviewCodeEvent(String reviewCodeEvent) {
        this.reviewCodeEvent = reviewCodeEvent;
    }

    public ReviewType getType() {
        return type;
    }

    public void setType(ReviewType type) {
        this.type = type;
    }

    public String getTypeCode() {
        return type != null ? type.getCode() : null;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
