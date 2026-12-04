package ifrn.pi.loja.models;

public enum FormaPagamento {

	PIX("Pix", "💠", "Depois de enviar o pedido você recebe a chave Pix e o código para copiar e colar no app do seu banco."),
	DINHEIRO("Dinheiro", "💵", "Pagamento em dinheiro na entrega. Diga abaixo se precisa de troco."),
	CARTAO_CREDITO("Cartão de crédito", "💳", "Pagamento na entrega, pela maquininha."),
	CARTAO_DEBITO("Cartão de débito", "💳", "Pagamento na entrega, pela maquininha.");

	private final String descricao;
	private final String icone;
	private final String instrucao;

	FormaPagamento(String descricao, String icone, String instrucao) {
		this.descricao = descricao;
		this.icone = icone;
		this.instrucao = instrucao;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getIcone() {
		return icone;
	}

	public String getInstrucao() {
		return instrucao;
	}

}
