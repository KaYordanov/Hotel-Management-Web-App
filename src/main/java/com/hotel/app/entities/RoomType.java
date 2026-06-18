package com.hotel.app.entities;

import com.hotel.app.enums.RoomCategory;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "room_types")
public class RoomType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(name = "price", nullable = false)
    private BigDecimal pricePerNight;
    @Column(name = "capacity", nullable = false)
    private Integer capacity;
    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false, unique = true)
    private RoomCategory roomCategory;
    @Column(name = "description", length = 500)
    private String description;

    public RoomType() {
    }

    public RoomType(Long id, BigDecimal pricePerNight, Integer capacity, RoomCategory roomCategory, String description) {
        this.id = id;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.roomCategory = roomCategory;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public RoomCategory getRoomCategory() {
        return roomCategory;
    }

    public void setRoomCategory(RoomCategory roomCategory) {
        this.roomCategory = roomCategory;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
