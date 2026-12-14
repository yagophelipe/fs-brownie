package ifrn.pi.loja.servicos;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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

	public String chave() {
		return configurado() ? chave.trim() : null;
	}

	public String copiaECola(BigDecimal valor) {
		return configurado() ? PixPayload.copiaECola(chave, recebedor, cidade, valor) : null;
	}

}
