package com.mpiv.mpiv.dtos;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SatelliteImageResponseDTO extends BaseResponseDTO {
    private String satellite;
    private String sensor;
    private LocalDateTime captureDate;
    private String imageUrl;
    private PastureSummaryDTO pasture;
}
