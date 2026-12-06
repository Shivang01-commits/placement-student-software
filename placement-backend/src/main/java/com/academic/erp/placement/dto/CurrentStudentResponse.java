package com.academic.erp.placement.dto;

import java.math.BigDecimal;

public record CurrentStudentResponse(
        Long studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String email,
        BigDecimal cgpa,
        Integer graduationYear,
        String domain,
        String specialisation
) {
}