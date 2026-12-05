package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradeRepository
        extends JpaRepository<Grade, Long> {
}
