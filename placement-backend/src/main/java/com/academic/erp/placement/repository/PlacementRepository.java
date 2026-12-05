package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementRepository
        extends JpaRepository<Placement, Long> {

    List<Placement> findByStatus(String status);
}
