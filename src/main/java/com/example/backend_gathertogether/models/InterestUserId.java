package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

import java.io.Serializable;

@Embeddable
public class InterestUserId implements Serializable {

    @Column(name = "User_code")
    private String userCode;

    @Column(name = "Code_interest")
    private String codeInterest;

    // Геттеры и сеттеры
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

    // Сравнение составного ключа на равенство
    @Override
    public boolean equals(Object o) {
        // Проверка ссылочного равенства
        if (this == o) return true;

        // Проверка типа объекта
        if (o == null || getClass() != o.getClass()) return false;

        InterestUserId that = (InterestUserId) o;

        // Сравнение кода пользователя
        if (userCode != null ? !userCode.equals(that.userCode) : that.userCode != null)
            return false;

        // Сравнение кода интереса
        return codeInterest != null ? codeInterest.equals(that.codeInterest) : that.codeInterest == null;
    }

    // Вычисление хеш-кода составного ключа
    @Override
    public int hashCode() {
        // Базовое значение на основе userCode
        int result = userCode != null ? userCode.hashCode() : 0;

        // Учет codeInterest в хешировании
        result = 31 * result + (codeInterest != null ? codeInterest.hashCode() : 0);
        return result;
    }
}