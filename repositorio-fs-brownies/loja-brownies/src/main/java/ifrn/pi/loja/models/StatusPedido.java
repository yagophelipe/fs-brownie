package ifrn.pi.loja.models;

public enum StatusPedido {

	PENDENTE("Pendente"),
	EM_PREPARO("Em preparo"),
	SAIU_PARA_ENTREGA("Saiu para entrega"),
	ENTREGUE("Entregue"),
	CANCELADO("Cancelado");

	private final String descricao;

	StatusPedido(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
