package com.mpiv.mpiv.models;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@Table(name = "tb_vegetation_index")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class VegetationIndex extends BaseEntity {

    @Column(name = "index_type", nullable = false, length = 16) // NDVI, EVI, SAVI...
    private String indexType;

    @Column(nullable = false)
    private Double value;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pasture_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Pasture pasture;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "satellite_image_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private SatelliteImage satelliteImage;
}
