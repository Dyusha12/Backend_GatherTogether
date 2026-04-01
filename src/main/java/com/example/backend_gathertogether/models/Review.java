package com.example.backend_gathertogether.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Reviews_user")
public class Review {

    @Id
    @Column(name = "Review_code")
    private String reviewCode;

    @ManyToOne
    @JoinColumn(name = "Review_type_code")
    @JsonIgnore
    private ReviewType type;

    @ManyToOne
    @JoinColumn(name = "User_code")
    @JsonIgnore
    private User user;

    @Column(name = "Object_code")
    private String objectCode;

    @ManyToOne
    @JoinColumn(name = "Event_code")
    @JsonIgnore
    private Event event;

    @Column(name = "Rating")
    private Integer rating;

    @Column(name = "Comment")
    private String comment;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    public String getReviewCode() {
        return reviewCode;
    }

    public void setReviewCode(String reviewCode) {
        this.reviewCode = reviewCode;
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

    public String getUserCode() {
        return user != null ? user.getUserCode() : null;
    }

    public String getObjectCode() {
        return objectCode;
    }

    public void setObjectCode(String objectCode) {
        this.objectCode = objectCode;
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
