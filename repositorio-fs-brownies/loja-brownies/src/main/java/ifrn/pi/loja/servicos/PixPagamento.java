package ifrn.pi.loja.servicos;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Dados do Pix da loja (application.properties). Sem chave configurada, o site avisa que
 * a chave sera enviada pelo WhatsApp.
 */
@Component
public class PixPagamento {

	@Value("${loja.pix.chave:}")
	private String chave;

	@Value("${loja.pix.recebedor:FS Brownies}")
	private String recebedor;

	@Value("${loja.pix.cidade:}")
	private String cidade;

	public boolean configurado() {
		return chave != null && !chave.isBlank();
	}

	/** A chave Pix da loja, ou null se nao estiver configurada. */
	public String chave() {
		return configurado() ? chave.trim() : null;
	}

	/** Codigo "Pix copia e cola" ja com o valor do pedido, ou null se nao houver chave. */
	public String copiaECola(BigDecimal valor) {
		return configurado() ? PixPayload.copiaECola(chave, recebedor, cidade, valor) : null;
	}

}
