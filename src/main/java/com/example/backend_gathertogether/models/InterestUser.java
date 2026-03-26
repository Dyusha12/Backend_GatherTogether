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
    private Users user;

    @ManyToOne
    @MapsId("codeInterest")
    @JoinColumn(name = "Code_interest")
    private Interests interest;

    public InterestUserId getId() {
        return id;
    }

    public void setId(InterestUserId id) {
        this.id = id;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public Interests getInterest() {
        return interest;
    }

    public void setInterest(Interests interest) {
        this.interest = interest;
    }
}
