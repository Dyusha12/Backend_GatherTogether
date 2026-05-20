package com.example.backend_gathertogether.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class UserPreferenceId implements Serializable {

    @Column(name = "user_code")
    private String userCode;

    @Column(name = "interest_code")
    private String interestCode;

    public UserPreferenceId() {}

    public UserPreferenceId(String userCode, String interestCode) {
        this.userCode = userCode;
        this.interestCode = interestCode;
    }

    // Геттеры и сеттеры
    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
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

        UserPreferenceId that = (UserPreferenceId) o;

        // Сравнение кода пользователя
        if (userCode != null ? !userCode.equals(that.userCode) : that.userCode != null)
            return false;

        // Сравнение кода интереса
        return interestCode != null ? interestCode.equals(that.interestCode) : that.interestCode == null;
    }

    // Вычисление хеш-кода составного ключа
    @Override
    public int hashCode() {
        // Базовое значение на основе userCode
        int result = userCode != null ? userCode.hashCode() : 0;

        // Учет interestCode в хешировании
        result = 31 * result + (interestCode != null ? interestCode.hashCode() : 0);
        return result;
    }
}