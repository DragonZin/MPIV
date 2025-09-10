package com.mpiv.mpiv.models;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EqualsAndHashCode(callSuper = false)
@Table(name = "tb_vegetation_index")
@Data
public class VegetationIndex extends BaseEntity {

    @Column(name = "index_type", nullable = false, length = 16) // NDVI, EVI, SAVI...
    private String indexType;

    @Column(nullable = false)
    private Double value;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pasture_id", nullable = false)
    private Pasture pasture;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "satellite_image_id", nullable = false)
    private SatelliteImage satelliteImage;
}