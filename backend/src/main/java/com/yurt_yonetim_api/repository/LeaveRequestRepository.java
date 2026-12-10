package com.yurt_yonetim_api.repository;

import com.yurt_yonetim_api.model.LeaveRequest;
import com.yurt_yonetim_api.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findAllByOrderByStartDateDesc();

    List<LeaveRequest> findByStudentIdOrderByStartDateDesc(Long studentId);

    List<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveStatus status);

    @Query("""
            SELECT lr FROM LeaveRequest lr
            JOIN FETCH lr.student s
            WHERE lr.status = com.yurt_yonetim_api.model.LeaveStatus.APPROVED
              AND lr.startDate <= :endDate
              AND lr.endDate >= :startDate
            ORDER BY lr.startDate ASC
            """)
    List<LeaveRequest> findApprovedLeavesInRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}