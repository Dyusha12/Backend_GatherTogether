package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

@Entity
@Table(name = "Type_review")
public class ReviewType {

    @Id
    @Column(name = "Review_type_code")
    private String code;

    @Column(name = "Name_review_type")
    private String name;

    // Геттеры и сеттеры
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}