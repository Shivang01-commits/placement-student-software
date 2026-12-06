package com.academic.erp.placement.dto;

public record CurrentAdminResponse(
        Long employeeId,
        String firstName,
        String lastName,
        String email,
        String title,
        String department
) {
}