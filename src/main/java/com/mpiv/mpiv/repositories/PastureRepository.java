package com.mpiv.mpiv.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mpiv.mpiv.models.Pasture;

public interface PastureRepository extends JpaRepository<Pasture, Long> {
    boolean existsByFarmerIdAndNameIgnoreCase(Long farmerId, String name);
    boolean existsByFarmerIdAndNameIgnoreCaseAndIdNot(Long farmerId, String name, Long id);
}
