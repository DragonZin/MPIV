package com.mpiv.mpiv.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mpiv.mpiv.models.Farmer;

public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    Optional<Farmer> findByTaxId(String taxId);
    boolean existsByTaxId(String taxId);
}