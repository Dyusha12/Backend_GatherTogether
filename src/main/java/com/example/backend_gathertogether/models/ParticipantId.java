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

    // Сравнение составного ключа на равенство
    @Override
    public boolean equals(Object o) {
        // Проверка ссылочного равенства
        if (this == o) return true;

        // Проверка типа объекта
        if (o == null || getClass() != o.getClass()) return false;

        ParticipantId that = (ParticipantId) o;

        // Сравнение кода сессии
        if (sessionCode != null ? !sessionCode.equals(that.sessionCode) : that.sessionCode != null)
            return false;

        // Сравнение кода пользователя
        return userCode != null ? userCode.equals(that.userCode) : that.userCode == null;
    }

    // Вычисление хеш-кода составного ключа
    @Override
    public int hashCode() {
        // Базовое значение на основе sessionCode
        int result = sessionCode != null ? sessionCode.hashCode() : 0;

        // Учет userCode в хешировании
        result = 31 * result + (userCode != null ? userCode.hashCode() : 0);
        return result;
    }
}