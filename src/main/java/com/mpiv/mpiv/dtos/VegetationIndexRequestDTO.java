package com.mpiv.mpiv.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VegetationIndexRequestDTO {

    @NotBlank
    @Size(max = 16)
    private String indexType;

    @NotNull
    @Positive
    private Double value;

    @NotNull
    private LocalDate collectionDate;

    @NotNull
    private Long pastureId;

    @NotNull(message = "Satellite image id is required")
    private Long satelliteImageId;
}
