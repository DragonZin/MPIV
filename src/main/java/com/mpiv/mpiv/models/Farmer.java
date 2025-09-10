package com.mpiv.mpiv.models;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EqualsAndHashCode(callSuper = false)
@Table(name = "tb_farmer")
@Data
public class Farmer extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 32, unique = true)
    private String taxId; // CPF/CNPJ

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pasture> pastures;
}