package org.devforce.catalogoprodutos.mapper;

import org.devforce.catalogoprodutos.dto.ProdutoRequest;
import org.devforce.catalogoprodutos.dto.ProdutoResponse;
import org.devforce.catalogoprodutos.entity.Produto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProdutoMapper {

    Produto toEntity(ProdutoRequest request);

    ProdutoResponse toResponse(Produto produto);

    void atualizarEntidade(ProdutoRequest request, @MappingTarget Produto produto);
}
