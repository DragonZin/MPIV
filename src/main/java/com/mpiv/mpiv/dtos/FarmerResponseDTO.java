package com.mpiv.mpiv.dtos;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FarmerResponseDTO extends BaseResponseDTO {
    private String name;
    private String taxId;
    private List<PastureResponseDTO> pastures;
}
