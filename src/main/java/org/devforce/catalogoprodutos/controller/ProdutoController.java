package org.devforce.catalogoprodutos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.devforce.catalogoprodutos.dto.ProdutoRequest;
import org.devforce.catalogoprodutos.dto.ProdutoResponse;
import org.devforce.catalogoprodutos.exception.ErroResponse;
import org.devforce.catalogoprodutos.service.ProdutoService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Produtos", description = "Operadores do catálogo de produtos")
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @Operation(
            summary = "Cadastra um produto",
            description = "Cria um produto no catálogo. O identificador é gerado pelo sistema."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request){
        ProdutoResponse response = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Busca um produto por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "400", description = "Id com formato inválido",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })

    @GetMapping("/{id}")
    public ProdutoResponse buscarPorId(
            @Parameter(description = "Identificador do produto", example = "1")
            @PathVariable Long id){
        return service.buscarPorId(id);
    }

    @Operation(
            summary = "Lista produtos",
            description = "Lista os produtos com paginação e ordenação. "
                + "Filtra por categoria (sem diferenciar maiúsculas de minúsculas). "
                + "Ordenação permitida por 'nome' ou 'preço', no formato sort=campo, direção "
                + "(ex.: sort=preço, desc). Padrão: página 0, 10 itens, ordenado por nome."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de produtos (pode estar vazia)"),
            @ApiResponse(responseCode = "400", description = "Ordenação ou parâmetro inválido",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @GetMapping
    public Page<ProdutoResponse> listar(
            @Parameter(description = "Filtra pela categoria", example = "Notebooks")
            @RequestParam(required = false) String categoria,
            @ParameterObject @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return service.listar(categoria, pageable);
    }

    @Operation(summary = "Atualiza um produto",
        description = "Substitui nome, categoria e preço do produto informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou id com formato inválido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))  ,
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PutMapping("/{id}")
    public ProdutoResponse atualizar(
            @Parameter(description = "Identificador do produto", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequest request) {
        return service.atualizar(id, request);
    }

    @Operation(summary = "Exclui um produto")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto excluído"),
            @ApiResponse(responseCode = "400", description = "Id com formato inválido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produto não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @Parameter(description = "Identificador do produto", example = "1")
            @PathVariable Long id) {
        service.excluir(id);
    }
}
