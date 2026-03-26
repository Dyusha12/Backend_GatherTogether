package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

@Entity
@Table(name = "Participants_event")
public class Participant {

    @EmbeddedId
    private ParticipantId id;

    @ManyToOne
    @MapsId("eventCode")
    @JoinColumn(name = "Event_code")
    private Events event;

    @ManyToOne
    @MapsId("userCode")
    @JoinColumn(name = "User_code")
    private Users user;

    @Column(name = "Status")
    private String status;

    @Column(name = "Payment")
    private Boolean payment;

    public ParticipantId getId() {
        return id;
    }

    public void setId(ParticipantId id) {
        this.id = id;
    }

    public Events getEvent() {
        return event;
    }

    public void setEvent(Events event) {
        this.event = event;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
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
