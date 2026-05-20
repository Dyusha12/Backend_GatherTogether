package com.example.backend_gathertogether.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bonus_operations")
public class BonusOperation {

    @Id
    @Column(name = "operation_code")
    private String operationCode;

    @ManyToOne
    @JoinColumn(name = "user_code")
    private User userCode;

    @ManyToOne
    @JoinColumn(name = "session_code")
    private EventSession sessionCode;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Геттеры и сеттеры
    public BonusOperation() {
    }

    public String getOperationCode() {
        return operationCode;
    }

    public void setOperationCode(String operationCode) {
        this.operationCode = operationCode;
    }

    public User getUserCode() {
        return userCode;
    }

    public void setUserCode(User userCode) {
        this.userCode = userCode;
    }

    public EventSession getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(EventSession sessionCode) {
        this.sessionCode = sessionCode;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
