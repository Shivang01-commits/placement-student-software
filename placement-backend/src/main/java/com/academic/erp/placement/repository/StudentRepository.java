package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailIgnoreCase(String email);

    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmail(String normalizedEmail);
}
