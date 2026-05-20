package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

@Entity
@Table(name = "Participants_event")
public class Participant {

    @EmbeddedId
    private ParticipantId id;

    @ManyToOne
    @MapsId("sessionCode")
    @JoinColumn(name = "Session_code")
    private EventSession session;

    @ManyToOne
    @MapsId("userCode")
    @JoinColumn(name = "User_code")
    private User user;

    @Column(name = "Status")
    private String status;

    @Column(name = "Payment")
    private Boolean payment;

    // Геттеры и сеттеры
    public ParticipantId getId() {
        return id;
    }

    public void setId(ParticipantId id) {
        this.id = id;
    }

    public EventSession getEventSession() {
        return session;
    }

    public void setEventSession(EventSession session) {
        this.session = session;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getPayment() {
        return payment;
    }

    public void setPayment(Boolean payment) {
        this.payment = payment;
    }
}
