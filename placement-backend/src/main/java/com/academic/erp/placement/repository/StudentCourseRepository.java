
package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface StudentCourseRepository
        extends JpaRepository<StudentCourse, Long> {

    List<StudentCourse> findByStudentStudentId(Long studentId);

    // Calculate the credit-weighted grade using only the latest
    // completed attempt for each course, up to the given date.
    @Query(value = """
            SELECT
                SUM(g.grade_points * c.credits) /
                NULLIF(SUM(c.credits), 0)
            FROM student_courses sc
            JOIN courses c ON sc.course_id = c.course_id
            JOIN grades g ON sc.grade_id = g.grade_id
            WHERE sc.student_id = :studentId
              AND sc.completed_at <= :asOfDate
              AND sc.attempt_number = (
                  SELECT MAX(sc2.attempt_number)
                  FROM student_courses sc2
                  WHERE sc2.student_id = sc.student_id
                    AND sc2.course_id = sc.course_id
                    AND sc2.completed_at <= :asOfDate
              )
            """, nativeQuery = true)
    BigDecimal calculateWeightedGrade(
            @Param("studentId") Long studentId,
            @Param("asOfDate") LocalDate asOfDate
    );
}
