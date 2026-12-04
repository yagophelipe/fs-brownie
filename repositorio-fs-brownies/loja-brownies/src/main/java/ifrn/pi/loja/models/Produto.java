package ifrn.pi.loja.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class Produto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nome;

	@Column(length = 1000)
	private String descricao;

	private BigDecimal preco;

	// varchar de proposito: assim novas categorias podem ser criadas sem mexer na tabela
	@Enumerated(EnumType.STRING)
	@Column(length = 30, columnDefinition = "varchar(30)")
	private Categoria categoria;

	// sabores deste produto (cada um com a sua foto). Cadastrados em /admin/produtos/{id}/sabores.
	// "mappedBy": quem manda no banco e o Sabor, entao salvar o produto NUNCA apaga sabores.
	@OneToMany(mappedBy = "produto", fetch = FetchType.EAGER)
	@OrderBy("nome")
	private List<Sabor> sabores = new ArrayList<>();

	// caminho da foto (ex.: /img/produtos/cesta.jpg) ou endereco https://...; vazio = mostra um icone
	private String imagem;

	// true = o cliente pode escrever como quer o produto (itens, cartao)
	private boolean permitePersonalizacao;

	// false = produto escondido da loja (mas continua no historico dos pedidos)
	private boolean disponivel = true;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public void setPreco(BigDecimal preco) {
		this.preco = preco;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public List<Sabor> getSabores() {
		return sabores;
	}

	public void setSabores(List<Sabor> sabores) {
		this.sabores = sabores;
	}

	// nao vira coluna: so os nomes dos sabores (vazio = produto sem sabores)
	public List<String> getListaSabores() {
		List<String> nomes = new ArrayList<>();
		if (sabores != null) {
			for (Sabor sabor : sabores) {
				nomes.add(sabor.getNome());
			}
		}
		return nomes;
	}

	public String getImagem() {
		return imagem;
	}

	public void setImagem(String imagem) {
		this.imagem = imagem;
	}

	public boolean isPermitePersonalizacao() {
		return permitePersonalizacao;
	}

	public void setPermitePersonalizacao(boolean permitePersonalizacao) {
		this.permitePersonalizacao = permitePersonalizacao;
	}

	public boolean isDisponivel() {
		return disponivel;
	}

	public void setDisponivel(boolean disponivel) {
		this.disponivel = disponivel;
	}

	@Override
	public String toString() {
		return "Produto [id=" + id + ", nome=" + nome + ", preco=" + preco + ", categoria=" + categoria
				+ ", disponivel=" + disponivel + "]";
	}

}
