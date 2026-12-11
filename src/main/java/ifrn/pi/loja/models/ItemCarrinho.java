package ifrn.pi.loja.models;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Linha do carrinho. Guarda so os dados necessarios (nao a entidade Produto),
 * porque o carrinho vive na sessao HTTP e nao no banco.
 */
public class ItemCarrinho implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long produtoId;
	private String nome;
	private BigDecimal precoUnitario;
	private int quantidade;
	private String personalizacao;

	public ItemCarrinho(Long produtoId, String nome, BigDecimal precoUnitario, int quantidade,
			String personalizacao) {
		this.produtoId = produtoId;
		this.nome = nome;
		this.precoUnitario = precoUnitario;
		this.quantidade = quantidade;
		this.personalizacao = personalizacao;
	}

	public Long getProdutoId() {
		return produtoId;
	}

	public String getNome() {
		return nome;
	}

	public BigDecimal getPrecoUnitario() {
		return precoUnitario;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) {
		this.quantidade = quantidade;
	}

	public String getPersonalizacao() {
		return personalizacao;
	}

	public BigDecimal getSubtotal() {
		return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
	}

}
