package org.devforce.catalogoprodutos.service;

import org.devforce.catalogoprodutos.dto.ProdutoRequest;
import org.devforce.catalogoprodutos.dto.ProdutoResponse;
import org.devforce.catalogoprodutos.entity.Produto;
import org.devforce.catalogoprodutos.exception.ProdutoNaoEncontradoException;
import org.devforce.catalogoprodutos.mapper.ProdutoMapper;
import org.devforce.catalogoprodutos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final ProdutoMapper mapper;

    public ProdutoService(ProdutoRepository repository, ProdutoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = mapper.toEntity(request);
        Produto salvo = repository.save(produto);
        return mapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        return mapper.toResponse(produto);
    }
}
