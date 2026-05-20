package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

@Entity
@Table(name = "Interests_user")
public class InterestUser {

    @EmbeddedId
    private InterestUserId id;

    @ManyToOne
    @MapsId("userCode")
    @JoinColumn(name = "User_code")
    private User user;

    @ManyToOne
    @MapsId("codeInterest")
    @JoinColumn(name = "Code_interest")
    private Interest interest;

    // Геттеры и сеттеры
    public InterestUserId getId() {
        return id;
    }

    public void setId(InterestUserId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Interest getInterest() {
        return interest;
    }

    public void setInterest(Interest interest) {
        this.interest = interest;
    }
}
