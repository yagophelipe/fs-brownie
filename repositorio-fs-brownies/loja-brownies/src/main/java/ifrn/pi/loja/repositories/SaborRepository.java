package ifrn.pi.loja.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.models.Sabor;

public interface SaborRepository extends JpaRepository<Sabor, Long> {

	List<Sabor> findByProdutoOrderByNome(Produto produto);

	Optional<Sabor> findByIdAndProduto(Long id, Produto produto);

	boolean existsByProdutoAndNomeIgnoreCase(Produto produto, String nome);

}
