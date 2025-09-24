package com.mpiv.mpiv.dtos;

import lombok.Data;

@Data
public class AuthResponseDTO {
    private String token;
    private FarmerResponseDTO user;
}
