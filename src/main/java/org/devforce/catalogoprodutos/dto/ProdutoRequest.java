package org.devforce.catalogoprodutos.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProdutoRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "A categoria é obrigatória")
        @Size(max = 100, message = "A categoria deve ter no máximo 100 caracteres")
        String categoria,

        @NotNull(message = "O preço é obrigatório")
        @Positive(message = "O preço deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
        BigDecimal preco
) {
}
