package com.yurt_yonetim_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "dorm_rooms",
    uniqueConstraints = @UniqueConstraint(columnNames = {"building_name", "room_number"})
)
public class DormRoom extends BaseEntity {

    @Column(name = "building_name", nullable = false, length = 80)
    private String buildingName;

    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    @Column(nullable = false)
    private int capacity;

    @Column(length = 255)
    private String features;

    public boolean hasAvailableCapacity(int activeOccupantCount) {
        return activeOccupantCount < this.capacity;
    }
}