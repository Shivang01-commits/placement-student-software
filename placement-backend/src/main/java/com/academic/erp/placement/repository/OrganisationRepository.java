package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Long> {
}
