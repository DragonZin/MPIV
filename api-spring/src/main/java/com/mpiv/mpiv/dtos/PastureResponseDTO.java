package com.mpiv.mpiv.dtos;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Dados detalhados de uma pastagem")
public class PastureResponseDTO extends BaseResponseDTO {

    @Schema(description = "Nome identificador da pastagem", example = "Pastagem Norte")
    private String name;

    @Schema(description = "Área total em hectares", example = "45.5")
    private Double areaHectares;

    @Schema(description = "Descrição da localização da pastagem", example = "Fazenda Boa Vista - Lote 3")
    private String location;

    @Schema(description = "Produtor responsável pela pastagem")
    private FarmerSummaryDTO farmer;

    @ArraySchema(schema = @Schema(description = "Índices de vegetação associados", implementation = VegetationIndexResponseDTO.class))
    private List<VegetationIndexResponseDTO> vegetationIndices;

    @ArraySchema(schema = @Schema(description = "Imagens de satélite relacionadas", implementation = SatelliteImageResponseDTO.class))
    private List<SatelliteImageResponseDTO> satelliteImages;
}
