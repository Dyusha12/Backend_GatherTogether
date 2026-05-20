package com.example.backend_gathertogether.models;

import jakarta.persistence.*;

@Entity
@Table(name = "Type_location")
public class TypeLocation {

    @Id
    @Column(name = "Type_code_location")
    private String typeCode;

    @Column(name = "Type_name_location")
    private String typeName;

    // Геттеры и сеттеры
    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}