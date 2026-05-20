package com.example.backend_gathertogether.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class InterestsEventId implements Serializable {

    @Column(name = "Event_code")
    private String eventCode;

    @Column(name = "Code_interest")
    private String interestCode;

    // Геттеры и сеттеры
    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getInterestCode() {
        return interestCode;
    }

    public void setInterestCode(String interestCode) {
        this.interestCode = interestCode;
    }

    // Сравнение составного ключа на равенство
    @Override
    public boolean equals(Object o) {
        // Проверка ссылочного равенства
        if (this == o) return true;

        // Проверка типа объекта
        if (o == null || getClass() != o.getClass()) return false;

        InterestsEventId that = (InterestsEventId) o;

        // Сравнение кода события
        if (eventCode != null ? !eventCode.equals(that.eventCode) : that.eventCode != null)
            return false;

        // Сравнение кода интереса
        return interestCode != null ? interestCode.equals(that.interestCode) : that.interestCode == null;
    }

    // Вычисление хеш-кода составного ключа
    @Override
    public int hashCode() {
        // Базовое значение на основе eventCode
        int result = eventCode != null ? eventCode.hashCode() : 0;

        // Учет interestCode в хешировании
        result = 31 * result + (interestCode != null ? interestCode.hashCode() : 0);
        return result;
    }
}