package ifrn.pi.loja.models;

public enum Papel {

	CLIENTE("Cliente"),
	// funcionario: ve e atualiza os pedidos no painel, mas nao mexe em produtos, sabores nem contas
	FUNCIONARIO("Funcionário"),
	ADMIN("Administrador");

	private final String descricao;

	Papel(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
