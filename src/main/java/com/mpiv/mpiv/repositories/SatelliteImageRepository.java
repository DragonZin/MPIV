package com.mpiv.mpiv.repositories;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mpiv.mpiv.models.SatelliteImage;

public interface SatelliteImageRepository extends JpaRepository<SatelliteImage, Long> {
    Page<SatelliteImage> findBySatelliteContainingIgnoreCase(String satellite, Pageable pageable);
    Page<SatelliteImage> findByCaptureDateBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
}
