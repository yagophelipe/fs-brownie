package ifrn.pi.loja.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ifrn.pi.loja.models.ItemPedido;
import ifrn.pi.loja.models.Pedido;
import ifrn.pi.loja.models.Produto;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

	List<ItemPedido> findByPedido(Pedido pedido);

	boolean existsByProduto(Produto produto);

}
