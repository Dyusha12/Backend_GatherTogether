package com.example.backend_gathertogether.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Tickets")
public class Ticket {

    @Id
    @Column(name = "Ticket_code")
    private String ticketCode;

    @ManyToOne
    @JoinColumn(name = "Session_code")
    private EventSession session;

    @ManyToOne
    @JoinColumn(name = "User_code")
    private User user;

    @Column(name = "Qr_code")
    private byte[] qrCode;

    @Column(name = "Date_creation")
    private LocalDateTime dateCreation;

    @Column (name = "Used_qr")
    private boolean usedQr;

    // Геттеры и сеттеры
    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public EventSession getSession() {
        return session;
    }

    public void setSession(EventSession session) {
        this.session = session;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public byte[] getQrCode() {
        return qrCode;
    }

    public void setQrCode(byte[] qrCode) {
        this.qrCode = qrCode;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public boolean getUsedQr() {
        return usedQr;
    }

    public void setUsedQr(boolean usedQr) {
        this.usedQr = usedQr;
    }
}
