package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

import java.io.Serializable;

@Embeddable
public class ParticipantId implements Serializable {

    @Column(name = "Event_code")
    private String eventCode;

    @Column(name = "User_code")
    private String userCode;

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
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

        if (eventCode != null ? !eventCode.equals(that.eventCode) : that.eventCode != null)
            return false;
        return userCode != null ? userCode.equals(that.userCode) : that.userCode == null;
    }

    @Override
    public int hashCode() {
        int result = eventCode != null ? eventCode.hashCode() : 0;
        result = 31 * result + (userCode != null ? userCode.hashCode() : 0);
        return result;
    }
}