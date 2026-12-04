package ifrn.pi.loja.models;

public enum Categoria {

	BROWNIE("Brownies", "Brownies", "🍫", false),
	COPO_DA_FELICIDADE("Copos da felicidade", "Copos da felicidade", "🍨", false),
	// cestas: o cliente monta do jeito que quiser, entao o preco varia e e combinado pelo WhatsApp
	CESTA("Cestas personalizadas", "Cestas", "🧺", true);

	private final String descricao;
	private final String nomeCurto; // usado nos filtros da loja
	private final String icone; // aparece quando o produto ainda nao tem foto
	private final boolean precoSobConsulta; // true = sem preco no site, pedido pelo WhatsApp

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
