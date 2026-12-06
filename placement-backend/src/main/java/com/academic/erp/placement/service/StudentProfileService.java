package com.academic.erp.placement.service;

import com.academic.erp.placement.dto.CurrentStudentResponse;
import com.academic.erp.placement.entity.Student;
import com.academic.erp.placement.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentProfileService {

    private final StudentRepository studentRepository;

    public StudentProfileService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public CurrentStudentResponse getCurrentStudent() {

        // Get the currently authenticated user's email from the JWT.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

        String email = authentication.getName();

        // Find the student whose email matches the logged-in account.
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student profile not found"));

        // Convert the entity into a response DTO.
        return new CurrentStudentResponse(
                student.getStudentId(),
                student.getRollNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getCgpa(),
                student.getGraduationYear(),
                student.getDomain().getProgram(),
                student.getSpecialisation() != null
                        ? student.getSpecialisation().getName()
                        : null
        );
    }
}
