package com.mpiv.mpiv.models;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EqualsAndHashCode(callSuper = false)
@Table(name = "tb_pasture")
@Data
public class Pasture extends BaseEntity {
    @Column(nullable = false, length = 120)
    private String name;

    @Column
    private Double areaHectares;

    @Column(length = 255)
    private String location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @OneToMany(mappedBy = "pasture", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VegetationIndex> indices;
}