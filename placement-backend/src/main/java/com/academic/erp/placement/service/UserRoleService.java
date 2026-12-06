package com.academic.erp.placement.service;

import com.academic.erp.placement.repository.EmployeeRepository;
import com.academic.erp.placement.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserRoleService {

    private final StudentRepository studentRepository;
    private final EmployeeRepository employeeRepository;

    public UserRoleService(
            StudentRepository studentRepository,
            EmployeeRepository employeeRepository) {

        this.studentRepository = studentRepository;
        this.employeeRepository = employeeRepository;
    }

    // Determine the user's role using the database records.
    public String getRoleByEmail(String email) {

        String normalizedEmail = email.trim().toLowerCase();

        boolean isStudent =
                studentRepository.existsByEmail(normalizedEmail);

        boolean isEmployee =
                employeeRepository.existsByEmail(normalizedEmail);

        // An email must belong to exactly one user category.
        if (isStudent == isEmployee) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User account not found or has conflicting records"
            );
        }

        if (isStudent) {
            return "ROLE_STUDENT";
        }

        return "ROLE_ADMIN";
    }
}
