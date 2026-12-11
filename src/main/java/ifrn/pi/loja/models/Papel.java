package ifrn.pi.loja.models;

public enum Papel {

	CLIENTE("Cliente"),
	ADMIN("Administrador");

	private final String descricao;

	Papel(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
