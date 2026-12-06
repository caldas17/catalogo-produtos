package org.devforce.catalogoprodutos.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<ErroResponse.CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroResponse.CampoInvalido(erro.getField(), erro.getDefaultMessage()))
                .toList();

        return ResponseEntity.badRequest()
                .body(montarErro(HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos", campos));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        return ResponseEntity.badRequest()
                .body(montarErro(HttpStatus.BAD_REQUEST,
                        "Corpo da requisição ausente ou malformado", List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleErroInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(montarErro(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Erro interno inesperado", List.of()));
    }

    private ErroResponse montarErro(HttpStatus status, String mensagem,
                                    List<ErroResponse.CampoInvalido> campos) {
        return new ErroResponse(Instant.now(), status.value(), status.getReasonPhrase(), mensagem, campos);
    }

    //404: id inexistente
    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> handleProdutoNaoEncontrado(ProdutoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(montarErro(HttpStatus.NOT_FOUND, ex.getMessage(), List.of()));
    }

    //400: parâmetro com tipo errado
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> handleTipoInvalido(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest()
                .body(montarErro(HttpStatus.BAD_REQUEST,
                        "O parâmetro "+ ex.getName() + " possui um valor inválido", List.of()));
    }

    @ExceptionHandler(OrdenacaoInvalidaException.class)
    public ResponseEntity<ErroResponse> handleOrdenacaoInvalida(OrdenacaoInvalidaException ex) {
        return ResponseEntity.badRequest()
                .body(montarErro(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of()));
    }
}
