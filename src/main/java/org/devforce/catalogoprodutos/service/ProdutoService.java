package org.devforce.catalogoprodutos.service;

import org.devforce.catalogoprodutos.dto.ProdutoRequest;
import org.devforce.catalogoprodutos.dto.ProdutoResponse;
import org.devforce.catalogoprodutos.entity.Produto;
import org.devforce.catalogoprodutos.exception.OrdenacaoInvalidaException;
import org.devforce.catalogoprodutos.exception.ProdutoNaoEncontradoException;
import org.devforce.catalogoprodutos.mapper.ProdutoMapper;
import org.devforce.catalogoprodutos.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Set;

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
        return mapper.toResponse(buscarEntidade(id));
    }

    private Produto buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of("nome", "preco");

    @Transactional(readOnly = true)
    public Page<ProdutoResponse> listar(String categoria, Pageable pageable) {
        validarOrdenacao(pageable);

        Page<Produto> pagina = (categoria == null || categoria.isBlank())
                ? repository.findAll(pageable)
                : repository.findByCategoriaIgnoreCase(categoria.trim(), pageable);

        return pagina.map(mapper::toResponse);
    }

    private void validarOrdenacao(Pageable pageable) {
        pageable.getSort().forEach(ordem -> {
            if (!CAMPOS_ORDENAVEIS.contains(ordem.getProperty())) {
                throw new OrdenacaoInvalidaException(ordem.getProperty());
            }
        });
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarEntidade(id);
        mapper.atualizarEntidade(request, produto);
        Produto salvo = repository.save(produto);
        return mapper.toResponse(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarEntidade(id);
        repository.delete(produto);
    }

}
