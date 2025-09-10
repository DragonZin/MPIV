package com.mpiv.mpiv.models;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "tb_satellite_image")
@EqualsAndHashCode(callSuper = false)
@Data
public class SatelliteImage extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String satellite; // e.g., Sentinel-2, Landsat-8

    @Column(name = "capture_date", nullable = false)
    private LocalDateTime captureDate;

    @Column(length = 40)
    private String resolution; // "10m/pixel"

    @Column(length = 500)
    private String fileUrl;

    // Georreferenciamento
    @Column private Double latitude;
    @Column private Double longitude;

    @OneToMany(mappedBy = "satelliteImage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VegetationIndex> indices;
}