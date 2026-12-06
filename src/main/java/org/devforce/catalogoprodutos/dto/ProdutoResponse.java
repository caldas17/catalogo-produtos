package org.devforce.catalogoprodutos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Produto do catálogo")
public record ProdutoResponse(

        @Schema(description = "Identificador gerado pelo sistema", example = "1")
        Long id,

        @Schema(description = "Nome do produto", example = "Rog Strix")
        String nome,

        @Schema(description = "Categoria do protudo", example = "Notebooks")
        String categoria,

        @Schema(description = "Preço do produto", example = "8999.99")
        BigDecimal preco
) {
}
