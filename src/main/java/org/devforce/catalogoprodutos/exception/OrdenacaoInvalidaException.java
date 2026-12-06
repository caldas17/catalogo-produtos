package org.devforce.catalogoprodutos.exception;

public class OrdenacaoInvalidaException extends RuntimeException {

    public OrdenacaoInvalidaException(String campo) {
        super("Não é possível ordenar por " + campo + ". Campos permitidos: nome e preço");
    }
}
