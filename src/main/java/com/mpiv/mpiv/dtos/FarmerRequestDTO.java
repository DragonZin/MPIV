package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FarmerRequestDTO {

    @NotBlank
    @Size(max = 120)
    private String name;

    @Size(max = 32)
    private String taxId;
}
