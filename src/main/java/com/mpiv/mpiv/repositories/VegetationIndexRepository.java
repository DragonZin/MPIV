package com.mpiv.mpiv.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.mpiv.mpiv.models.VegetationIndex;

public interface VegetationIndexRepository
        extends JpaRepository<VegetationIndex, Long>, JpaSpecificationExecutor<VegetationIndex> {

    Page<VegetationIndex> findByPastureId(Long pastureId, Pageable pageable);

    Page<VegetationIndex> findBySatelliteImageId(Long satelliteImageId, Pageable pageable);
}
