package ifrn.pi.loja.models;

public enum Categoria {
	BROWNIE("Brownies", "Brownies", "🍫", false),
	COPO_DA_FELICIDADE("Copos da felicidade", "Copos da felicidade", "🍨", false),
	CESTA("Cestas personalizadas", "Cestas", "🧺", true);

	private final String descricao;
	private final String nomeCurto;
	private final String icone;
	private final boolean precoSobConsulta;

	Categoria(String descricao, String nomeCurto, String icone, boolean precoSobConsulta) {
		this.descricao = descricao;
		this.nomeCurto = nomeCurto;
		this.icone = icone;
		this.precoSobConsulta = precoSobConsulta;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getNomeCurto() {
		return nomeCurto;
	}

	public String getIcone() {
		return icone;
	}

	public boolean isPrecoSobConsulta() {
		return precoSobConsulta;
	}

}
