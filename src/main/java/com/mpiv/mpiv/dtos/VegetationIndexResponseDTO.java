package com.mpiv.mpiv.dtos;

import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class VegetationIndexResponseDTO extends BaseResponseDTO {
    private String indexType;
    private Double value;
    private LocalDate calculationDate;
    private PastureSummaryDTO pasture;
}
