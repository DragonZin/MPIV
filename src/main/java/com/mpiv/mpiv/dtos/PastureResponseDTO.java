package com.mpiv.mpiv.dtos;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PastureResponseDTO extends BaseResponseDTO {
    private String name;
    private Double areaHectares;
    private String location;
    private FarmerSummaryDTO farmer;
    private List<VegetationIndexResponseDTO> vegetationIndices;
    private List<SatelliteImageResponseDTO> satelliteImages;
}
