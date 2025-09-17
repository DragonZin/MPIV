package com.mpiv.mpiv.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@Table(name = "tb_farmer")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Farmer extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 32, unique = true)
    private String taxId; // CPF/CNPJ

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private List<Pasture> pastures;
}
