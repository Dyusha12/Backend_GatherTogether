package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

import java.io.Serializable;

@Embeddable
public class ParticipantId implements Serializable {

    @Column(name = "Session_code")
    private String sessionCode;

    @Column(name = "User_code")
    private String userCode;

    public String getEventCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ParticipantId that = (ParticipantId) o;

        if (sessionCode != null ? !sessionCode.equals(that.sessionCode) : that.sessionCode != null)
            return false;
        return userCode != null ? userCode.equals(that.userCode) : that.userCode == null;
    }

    @Override
    public int hashCode() {
        int result = sessionCode != null ? sessionCode.hashCode() : 0;
        result = 31 * result + (userCode != null ? userCode.hashCode() : 0);
        return result;
    }
}