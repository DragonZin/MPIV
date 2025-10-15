package com.mpiv.mpiv.dtos;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Resposta padrão de listagem paginada")
public class PageResponse<T> {

    @ArraySchema(schema = @Schema(description = "Conteúdo da página"))
    private List<T> content;

    @Schema(description = "Número da página atual", example = "0")
    private int page;

    @Schema(description = "Quantidade de itens por página", example = "20")
    private int size;

    @Schema(description = "Total de elementos disponíveis", example = "150")
    private long totalElements;

    @Schema(description = "Total de páginas disponíveis", example = "8")
    private int totalPages;

    @Schema(description = "Indica se esta é a primeira página", example = "true")
    private boolean first;

    @Schema(description = "Indica se esta é a última página", example = "false")
    private boolean last;
}
