package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PastureRequestDTO {

    @NotBlank
    @Size(max = 120)
    private String name;

    @Positive
    private Double areaHectares;

    @Size(max = 255)
    private String location;

    @NotNull
    private Long farmerId;
}
