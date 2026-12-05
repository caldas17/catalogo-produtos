package org.devforce.catalogoprodutos.exception;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
    Instant timestamp,
    int status,
    String erro,
    String mensagem,
    List<CampoInvalido> campos
) {
    public record CampoInvalido(String campo, String mensagem) {
    }
}
