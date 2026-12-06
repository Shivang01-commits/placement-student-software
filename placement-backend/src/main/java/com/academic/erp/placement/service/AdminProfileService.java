package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.CurrentAdminResponse;
import com.academic.erp.placement.entity.Employee;
import com.academic.erp.placement.repository.EmployeeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminProfileService {

    private final EmployeeRepository employeeRepository;

    public AdminProfileService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public CurrentAdminResponse getCurrentAdmin() {

        // Get the logged-in admin's email from the JWT authentication.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Admin is not authenticated"
            );
        }

        String email = authentication.getName();

        // Find the employee using the authenticated email.
        Employee employee = employeeRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin profile not found"
                ));

        // Return only the required employee details.
        return new CurrentAdminResponse(
                employee.getEmployeeId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getTitle(),
                employee.getDepartment().getName()
        );
    }
}