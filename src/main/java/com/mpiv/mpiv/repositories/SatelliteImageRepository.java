package com.mpiv.mpiv.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mpiv.mpiv.models.SatelliteImage;

public interface SatelliteImageRepository extends JpaRepository<SatelliteImage, Long> {
}
