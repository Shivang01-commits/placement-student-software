package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentCourseRepository
        extends JpaRepository<StudentCourse, Long> {

    List<StudentCourse> findByStudentStudentId(Long studentId);
}
