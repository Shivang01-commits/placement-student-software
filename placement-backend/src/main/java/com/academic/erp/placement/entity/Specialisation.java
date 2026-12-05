
package com.academic.erp.placement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "specialisation")
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Long specialisationId;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    private String description;

    private Integer year;

    @Column(name = "credits_required")
    private Integer creditsRequired;

    // Default constructor required by JPA
    public Specialisation() {
    }

    // Getters and setters

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public void setSpecialisationId(Long specialisationId) {
        this.specialisationId = specialisationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getCreditsRequired() {
        return creditsRequired;
    }

    public void setCreditsRequired(Integer creditsRequired) {
        this.creditsRequired = creditsRequired;
    }
}
