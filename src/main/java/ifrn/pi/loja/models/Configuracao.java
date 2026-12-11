package ifrn.pi.loja.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Pequena tabela de marcadores. Serve para o programa lembrar que um passo unico
 * (como cadastrar o catalogo inicial) ja foi feito e nao repeti-lo toda vez que inicia.
 */
@Entity
public class Configuracao {

	@Id
	@Column(length = 60)
	private String chave;

	@Column(length = 255)
	private String valor;

	public String getChave() {
		return chave;
	}

	public void setChave(String chave) {
		this.chave = chave;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}

}
