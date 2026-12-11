package ifrn.pi.loja.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import ifrn.pi.loja.servicos.Telefones;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Pedido {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nomeCliente;
	private String telefone;

	// ---- endereco de entrega, um campo para cada informacao ----
	@Column(length = 9)
	private String cep; // 00000-000

	@Column(length = 150)
	private String rua;

	@Column(length = 20)
	private String numero;

	@Column(length = 100)
	private String bairro;

	@Column(length = 100)
	private String cidade;

	// apartamento, casa de esquina, ponto de referencia (opcional)
	@Column(length = 200)
	private String complemento;

	// dia em que o cliente quer receber (campo <input type="date"> envia yyyy-MM-dd)
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dataEntrega;

	@Column(length = 1000)
	private String observacoes;

	private LocalDateTime dataHora;

	// varchar de proposito: assim novos status podem ser criados sem mexer na tabela
	@Enumerated(EnumType.STRING)
	@Column(length = 30, columnDefinition = "varchar(30)")
	private StatusPedido status;

	private BigDecimal total;

	// ---- pagamento (feito na entrega, ou por Pix) ----
	@Enumerated(EnumType.STRING)
	@Column(length = 30, columnDefinition = "varchar(30)")
	private FormaPagamento formaPagamento;

	// so para pagamento em dinheiro: o cliente precisa de troco?
	private Boolean precisaTroco;

	// ... e para qual nota? (ex.: 100.00). Maior que o total do pedido.
	private BigDecimal trocoPara;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNomeCliente() {
		return nomeCliente;
	}

	public void setNomeCliente(String nomeCliente) {
		this.nomeCliente = nomeCliente;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getCep() {
		return cep;
	}

	public void setCep(String cep) {
		this.cep = cep;
	}

	public String getRua() {
		return rua;
	}

	public void setRua(String rua) {
		this.rua = rua;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public String getBairro() {
		return bairro;
	}

	public void setBairro(String bairro) {
		this.bairro = bairro;
	}

	public String getCidade() {
		return cidade;
	}

	public void setCidade(String cidade) {
		this.cidade = cidade;
	}

	public String getComplemento() {
		return complemento;
	}

	public void setComplemento(String complemento) {
		this.complemento = complemento;
	}

	public LocalDate getDataEntrega() {
		return dataEntrega;
	}

	public void setDataEntrega(LocalDate dataEntrega) {
		this.dataEntrega = dataEntrega;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public StatusPedido getStatus() {
		return status;
	}

	public void setStatus(StatusPedido status) {
		this.status = status;
	}

	public BigDecimal getTotal() {
		return total;
	}

	public void setTotal(BigDecimal total) {
		this.total = total;
	}

	public FormaPagamento getFormaPagamento() {
		return formaPagamento;
	}

	public void setFormaPagamento(FormaPagamento formaPagamento) {
		this.formaPagamento = formaPagamento;
	}

	public Boolean getPrecisaTroco() {
		return precisaTroco;
	}

	public void setPrecisaTroco(Boolean precisaTroco) {
		this.precisaTroco = precisaTroco;
	}

	public BigDecimal getTrocoPara() {
		return trocoPara;
	}

	public void setTrocoPara(BigDecimal trocoPara) {
		this.trocoPara = trocoPara;
	}

	// nao vira coluna: quanto de troco o entregador precisa levar (null = nao precisa)
	public BigDecimal getValorTroco() {
		if (trocoPara != null && total != null && trocoPara.compareTo(total) > 0) {
			return trocoPara.subtract(total);
		}
		return null;
	}

	// nao vira coluna: telefone do cliente no formato do WhatsApp (5584999111144), ou null se invalido
	public String getWhatsappNumero() {
		return Telefones.paraWhatsapp(telefone);
	}

	// nao vira coluna: junta o endereco para exibir em uma linha so
	public String getEnderecoCompleto() {
		String texto = texto(rua) + ", " + texto(numero) + " - " + texto(bairro);
		if (cidade != null && !cidade.isBlank()) {
			texto += ", " + cidade.trim();
		}
		if (cep != null && !cep.isBlank()) {
			texto += " - CEP " + cep.trim();
		}
		if (complemento != null && !complemento.isBlank()) {
			texto += " (" + complemento.trim() + ")";
		}
		return texto;
	}

	private String texto(String valor) {
		return valor == null ? "" : valor.trim();
	}

	@Override
	public String toString() {
		return "Pedido [id=" + id + ", nomeCliente=" + nomeCliente + ", dataEntrega=" + dataEntrega + ", status="
				+ status + ", total=" + total + "]";
	}

}
