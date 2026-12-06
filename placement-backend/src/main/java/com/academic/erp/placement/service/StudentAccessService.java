package com.academic.erp.placement.service;

import com.academic.erp.placement.entity.Student;
import com.academic.erp.placement.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentAccessService {

    private final StudentRepository studentRepository;

    public StudentAccessService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Return the student associated with the currently logged-in email.
    public Student getCurrentStudent() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Student account not found"
                ));
    }

    // Verify that the requested student ID belongs to the logged-in user.
    public Student verifyStudentAccess(Long requestedStudentId) {

        Student currentStudent = getCurrentStudent();

        if (!currentStudent.getStudentId().equals(requestedStudentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another student's information"
            );
        }

        return currentStudent;
    }
}
