package com.academic.erp.placement.repository;

import com.academic.erp.placement.entity.PlacementFilter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlacementFilterRepository
        extends JpaRepository<PlacementFilter, Long> {

    List<PlacementFilter> findByPlacementId(Long placementId);

    void deleteByPlacementId(Long placementId);


}
