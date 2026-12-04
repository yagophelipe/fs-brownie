package ifrn.pi.loja.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifrn.pi.loja.models.Categoria;
import ifrn.pi.loja.models.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

	List<Produto> findByDisponivelTrueOrderByNome();

	List<Produto> findByCategoriaAndDisponivelTrueOrderByNome(Categoria categoria);

	boolean existsByNome(String nome);

	Optional<Produto> findFirstByNome(String nome);

}
