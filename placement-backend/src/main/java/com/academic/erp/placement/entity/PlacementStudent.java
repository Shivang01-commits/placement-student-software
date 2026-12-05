
package com.academic.erp.placement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "placement_student",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_placement_student",
                        columnNames = {"placement_id", "student_id"}
                )
        }
)
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The offer to which the student is applying.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    // Student submitting the application.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // Stores the uploaded CV's file path, not the file itself.
    @Column(name = "cv_application", nullable = false, length = 1000)
    private String cvApplication;

    @Column(length = 2000)
    private String about;

    // null = pending, true = accepted, false = rejected.
    private Boolean acceptance;

    @Column(length = 2000)
    private String comments;

    @Column(name = "applied_at", nullable = false)
    private OffsetDateTime appliedAt;

    // Snapshot of the student's calculated grade when they applied.
    @Column(name = "cgpa_at_application", precision = 4, scale = 2)
    private BigDecimal cgpaAtApplication;

    public PlacementStudent() {
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Placement getPlacement() {
        return placement;
    }

    public void setPlacement(Placement placement) {
        this.placement = placement;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getCvApplication() {
        return cvApplication;
    }

    public void setCvApplication(String cvApplication) {
        this.cvApplication = cvApplication;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public Boolean getAcceptance() {
        return acceptance;
    }

    public void setAcceptance(Boolean acceptance) {
        this.acceptance = acceptance;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public OffsetDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(OffsetDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public BigDecimal getCgpaAtApplication() {
        return cgpaAtApplication;
    }

    public void setCgpaAtApplication(BigDecimal cgpaAtApplication) {
        this.cgpaAtApplication = cgpaAtApplication;
    }
}
