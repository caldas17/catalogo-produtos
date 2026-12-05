package org.devforce.catalogoprodutos.repository;

import org.devforce.catalogoprodutos.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
