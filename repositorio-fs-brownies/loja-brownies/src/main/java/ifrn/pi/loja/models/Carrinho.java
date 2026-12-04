package ifrn.pi.loja.models;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Um carrinho para cada visitante (escopo de sessao). Basta injetar com
 * @Autowired em qualquer controller.
 */
@Component
@SessionScope
public class Carrinho implements Serializable {

	private static final long serialVersionUID = 1L;
	private static final int LIMITE_PERSONALIZACAO = 500;

	private final List<ItemCarrinho> itens = new ArrayList<>();

	public void adicionar(Produto produto, int quantidade, String personalizacao) {
		String texto = personalizacao == null ? "" : personalizacao.trim();
		if (texto.length() > LIMITE_PERSONALIZACAO) {
			texto = texto.substring(0, LIMITE_PERSONALIZACAO);
		}

		// mesmo produto com a mesma personalizacao (ex.: mesmo sabor): soma a quantidade
		for (ItemCarrinho item : itens) {
			if (item.getProdutoId().equals(produto.getId()) && item.getPersonalizacao().equalsIgnoreCase(texto)) {
				item.setQuantidade(Math.min(item.getQuantidade() + quantidade, 99));
				return;
			}
		}

		itens.add(new ItemCarrinho(produto.getId(), produto.getNome(), produto.getPreco(), quantidade, texto));
	}

	public void atualizar(int indice, int quantidade) {
		if (indice < 0 || indice >= itens.size()) {
			return;
		}
		if (quantidade < 1) {
			itens.remove(indice);
		} else {
			itens.get(indice).setQuantidade(quantidade);
		}
	}

	public void remover(int indice) {
		if (indice >= 0 && indice < itens.size()) {
			itens.remove(indice);
		}
	}

	public void limpar() {
		itens.clear();
	}

	public List<ItemCarrinho> getItens() {
		return Collections.unmodifiableList(itens);
	}

	public BigDecimal getTotal() {
		BigDecimal total = BigDecimal.ZERO;
		for (ItemCarrinho item : itens) {
			total = total.add(item.getSubtotal());
		}
		return total;
	}

	public int getQuantidadeTotal() {
		int qtd = 0;
		for (ItemCarrinho item : itens) {
			qtd += item.getQuantidade();
		}
		return qtd;
	}

	public boolean isVazio() {
		return itens.isEmpty();
	}

}
