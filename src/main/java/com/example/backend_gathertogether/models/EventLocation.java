package com.example.backend_gathertogether.models;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Event_location")
public class EventLocation {

    @Id
    @Column(name = "Location_code")
    private String locationCode;

    @Column(name = "Name_location")
    private String nameLocation;

    @ManyToOne
    @JoinColumn(name = "Type_code_location")
    private TypeLocation typeLocation;

    @Column(name = "Address")
    private String address;

    @Column(name = "Latitude")
    private BigDecimal latitude;

    @Column(name = "Longitude")
    private BigDecimal longitude;

    @Column(name = "Description")
    private String description;

    @Column(name = "Image_url")
    private String imageUrl;

    // Геттеры и сеттеры
    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getNameLocation() {
        return nameLocation;
    }

    public void setNameLocation(String nameLocation) {
        this.nameLocation = nameLocation;
    }

    public TypeLocation getTypeLocation() {
        return typeLocation;
    }

    public void setTypeLocation(TypeLocation typeLocation) {
        this.typeLocation = typeLocation;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
