package com.mpiv.mpiv.dtos;

import java.time.Instant;
import lombok.Data;

@Data
public abstract class BaseResponseDTO {
    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
}