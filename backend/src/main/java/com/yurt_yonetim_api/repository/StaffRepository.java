package com.yurt_yonetim_api.repository;

import com.yurt_yonetim_api.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByStaffNumber(String staffNumber);
    boolean existsByStaffNumber(String staffNumber);
}