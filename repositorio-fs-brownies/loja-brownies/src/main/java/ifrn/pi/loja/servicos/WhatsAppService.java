package ifrn.pi.loja.servicos;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import ifrn.pi.loja.models.Pedido;

/**
 * Envia mensagens de WhatsApp pelo WhatsApp Business Platform (API oficial da Meta).
 * Mensagem iniciada pela loja tem que usar um MODELO (template) aprovado pela Meta.
 * Sem token e sem o id do numero no application.properties, este servico fica desligado
 * e nao faz nada (o painel continua tendo o botao para avisar o cliente manualmente).
 */
@Service
public class WhatsAppService {

	private static final Logger LOG = LoggerFactory.getLogger(WhatsAppService.class);

	@Value("${loja.whatsapp-api.token:}")
	private String token;

	@Value("${loja.whatsapp-api.numero-id:}")
	private String numeroId;

	@Value("${loja.whatsapp-api.template:pedido_recebido}")
	private String template;

	@Value("${loja.whatsapp-api.idioma:pt_BR}")
	private String idioma;

	@Value("${loja.whatsapp-api.versao:v25.0}")
	private String versao;

	private final RestClient http;

	public WhatsAppService() {
		SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
		fabrica.setConnectTimeout(5000);
		fabrica.setReadTimeout(10000);
		this.http = RestClient.builder().requestFactory(fabrica).build();
	}

	public boolean ativo() {
		return token != null && !token.isBlank() && numeroId != null && !numeroId.isBlank();
	}

	/**
	 * Modelo esperado (crie em business.facebook.com > Gerenciador do WhatsApp > Modelos de mensagem):
	 * "Olá, {{1}}! Recebemos o seu pedido na FS Brownies. Total: {{2}}. Pagamento: {{3}}.
	 *  Em breve entraremos em contato para confirmar a entrega. Obrigada pela preferência!"
	 */
	public void avisarPedidoRecebido(Pedido pedido) {

		if (!ativo()) {
			return;
		}

		String numero = pedido.getWhatsappNumero();
		if (numero == null) {
			LOG.warn("Pedido {}: telefone '{}' invalido, WhatsApp nao enviado.", pedido.getId(), pedido.getTelefone());
			return;
		}

		String total = pedido.getTotal() == null ? ""
				: String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", pedido.getTotal());
		String forma = pedido.getFormaPagamento() == null ? "a combinar" : pedido.getFormaPagamento().getDescricao();

		Map<String, Object> corpo = Map.of(
				"messaging_product", "whatsapp",
				"to", numero,
				"type", "template",
				"template", Map.of(
						"name", template,
						"language", Map.of("code", idioma),
						"components", List.of(Map.of(
								"type", "body",
								"parameters", List.of(
										parametro(primeiroNome(pedido.getNomeCliente())),
										parametro(total),
										parametro(forma))))));

		try {
			http.post()
					.uri("https://graph.facebook.com/{versao}/{numeroId}/messages", versao, numeroId)
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.body(corpo)
					.retrieve()
					.toBodilessEntity();

			LOG.info("WhatsApp de confirmacao enviado para o cliente do pedido {}.", pedido.getId());

		} catch (RestClientResponseException e) {
			// a Meta explica o motivo no corpo da resposta (token vencido, modelo nao aprovado...)
			LOG.warn("WhatsApp do pedido {} recusado ({}): {}", pedido.getId(), e.getStatusCode().value(),
					e.getResponseBodyAsString());
		} catch (RestClientException e) {
			LOG.warn("Nao foi possivel enviar o WhatsApp do pedido {}: {}", pedido.getId(), e.getMessage());
		}
	}

	private Map<String, String> parametro(String texto) {
		// a Meta nao aceita quebra de linha, tabulacao nem muitos espacos seguidos num parametro
		String limpo = texto == null ? "" : texto.replaceAll("[\\r\\n\\t]+", " ").replaceAll(" {2,}", " ").trim();
		if (limpo.isEmpty()) {
			limpo = "-";
		}
		if (limpo.length() > 60) {
			limpo = limpo.substring(0, 60);
		}
		return Map.of("type", "text", "text", limpo);
	}

	private String primeiroNome(String nome) {
		if (nome == null || nome.isBlank()) {
			return "cliente";
		}
		return nome.trim().split("\\s+")[0];
	}

}
