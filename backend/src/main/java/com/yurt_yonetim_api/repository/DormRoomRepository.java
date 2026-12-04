package com.yurt_yonetim_api.repository;

import com.yurt_yonetim_api.model.DormRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DormRoomRepository extends JpaRepository<DormRoom, Long> {
    Optional<DormRoom> findByBuildingNameAndRoomNumber(String buildingName, String roomNumber);
    boolean existsByBuildingNameAndRoomNumber(String buildingName, String roomNumber);

    @Query("""
            SELECT r FROM DormRoom r
            WHERE (:roomNumber IS NULL OR :roomNumber = ''
                   OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :roomNumber, '%')))
              AND (:buildingName IS NULL OR :buildingName = ''
                   OR LOWER(r.buildingName) LIKE LOWER(CONCAT('%', :buildingName, '%')))
            """)
    List<DormRoom> searchRooms(
            @Param("roomNumber") String roomNumber,
            @Param("buildingName") String buildingName
    );
}