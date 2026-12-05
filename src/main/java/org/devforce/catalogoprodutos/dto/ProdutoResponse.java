package org.devforce.catalogoprodutos.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        String categoria,
        BigDecimal preco
) {
}
