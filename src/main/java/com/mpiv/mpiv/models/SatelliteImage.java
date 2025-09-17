package com.mpiv.mpiv.models;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tb_satellite_image")
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@Getter
@Setter
@NoArgsConstructor
@ToString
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
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private List<VegetationIndex> indices;
}
