package org.devforce.catalogoprodutos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Dados de um produto para cadastro ou atualização")
public record ProdutoRequest(

        @Schema(description = "Nome do produto", example = "Rog Strix")
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Schema(description = "Categoria do protudo", example = "Notebooks")
        @NotBlank(message = "A categoria é obrigatória")
        @Size(max = 100, message = "A categoria deve ter no máximo 100 caracteres")
        String categoria,

        @Schema(description = "Preço do produto. Maior que zero e com até 2 casas decimais")
        @NotNull(message = "O preço é obrigatório")
        @Positive(message = "O preço deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
        BigDecimal preco
) {
}
