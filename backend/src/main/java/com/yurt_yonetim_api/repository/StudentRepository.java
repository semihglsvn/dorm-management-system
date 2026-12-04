package com.yurt_yonetim_api.repository;

import com.yurt_yonetim_api.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNumber(String studentNumber);
    boolean existsByStudentNumber(String studentNumber);

    @Query("""
            SELECT DISTINCT s FROM Student s
            LEFT JOIN RoomPlacement rp ON rp.student.id = s.id AND rp.active = true
            LEFT JOIN rp.room r
            WHERE (:query IS NULL OR :query = ''
                OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(s.studentNumber) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :query, '%')))
            """)
    List<Student> searchStudents(@Param("query") String query);
}