package com.yurt_yonetim_api.repository;

import com.yurt_yonetim_api.model.RoomPlacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomPlacementRepository extends JpaRepository<RoomPlacement, Long> {

    List<RoomPlacement> findByStudentIdOrderByStartDateDesc(Long studentId);

    List<RoomPlacement> findByRoomIdAndActiveTrue(Long roomId);

    long countByRoomIdAndActiveTrue(Long roomId);

    Optional<RoomPlacement> findFirstByStudentIdAndActiveTrue(Long studentId);

    @Query("""
            SELECT COUNT(rp) FROM RoomPlacement rp
            WHERE rp.room.id = :roomId
              AND rp.active = true
              AND rp.startDate <= :endDate
              AND rp.endDate >= :startDate
            """)
    long countOverlappingPlacementsInRoom(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT COUNT(rp) > 0 FROM RoomPlacement rp
            WHERE rp.student.id = :studentId
              AND rp.active = true
              AND rp.startDate <= :endDate
              AND rp.endDate >= :startDate
            """)
    boolean existsOverlappingPlacementForStudent(
            @Param("studentId") Long studentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}