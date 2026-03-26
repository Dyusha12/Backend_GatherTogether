package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

import java.io.Serializable;

@Embeddable
public class InterestUserId implements Serializable {

    @Column(name = "User_code")
    private String userCode;

    @Column(name = "Code_interest")
    private String codeInterest;

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public String getCodeInterest() {
        return codeInterest;
    }

    public void setCodeInterest(String codeInterest) {
        this.codeInterest = codeInterest;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        InterestUserId that = (InterestUserId) o;

        if (userCode != null ? !userCode.equals(that.userCode) : that.userCode != null)
            return false;
        return codeInterest != null ? codeInterest.equals(that.codeInterest) : that.codeInterest == null;
    }

    @Override
    public int hashCode() {
        int result = userCode != null ? userCode.hashCode() : 0;
        result = 31 * result + (codeInterest != null ? codeInterest.hashCode() : 0);
        return result;
    }
}