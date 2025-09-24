package com.mpiv.mpiv.dtos;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SatelliteImageRequestDTO {

    @NotBlank
    @Size(max = 80)
    private String satellite;

    @NotNull
    private LocalDateTime captureDate;

    @Size(max = 40)
    private String resolution;

    @Size(max = 500)
    private String fileUrl;

    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private Double latitude;

    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private Double longitude;

    private List<@Valid VegetationIndexNestedRequestDTO> vegetationIndices;
}
