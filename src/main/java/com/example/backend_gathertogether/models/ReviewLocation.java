package com.example.backend_gathertogether.models;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Reviews_location")
public class ReviewLocation {

    @Id
    @Column(name = "Review_code_location")
    private String reviewCodeLocation;

    @ManyToOne
    @JoinColumn(name = "Review_type_code")
    @JsonIgnore
    private ReviewType type;

    @ManyToOne
    @JoinColumn(name = "User_code")
    @JsonIgnore
    private User user;

    @ManyToOne
    @JoinColumn(name = "Location_code")
    @JsonIgnore
    private EventLocation location;

    @Column(name = "Rating")
    private Integer rating;

    @Column(name = "Comment")
    private String comment;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    public String getReviewCodeLocation() {
        return reviewCodeLocation;
    }

    public void setReviewCodeLocation(String reviewCodeLocation) {
        this.reviewCodeLocation = reviewCodeLocation;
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

    public EventLocation getLocation() {
        return location;
    }

    public void setLocation(EventLocation location) {
        this.location = location;
    }

    public String getLocationCode() {
        return location != null ? location.getLocationCode() : null;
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
