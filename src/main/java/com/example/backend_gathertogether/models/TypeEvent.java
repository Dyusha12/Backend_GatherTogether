package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

@Entity
@Table(name = "Type_event")
public class TypeEvent {

    @Id
    @Column(name = "Type_code")
    private String typeCode;

    @Column(name = "Name_event_type")
    private String name;

    // Геттеры и сеттеры
    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
