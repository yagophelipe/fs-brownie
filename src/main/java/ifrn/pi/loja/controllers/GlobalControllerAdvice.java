package ifrn.pi.loja.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import ifrn.pi.loja.config.UsuarioLogado;
import ifrn.pi.loja.models.Carrinho;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Dados que o menu e o rodape precisam em TODAS as paginas.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

	@Autowired
	private Carrinho carrinho;

	// valores definidos no application.properties
	@Value("${loja.whatsapp}")
	private String whatsapp;

	@Value("${loja.whatsapp-exibicao}")
	private String whatsappExibicao;

	@Value("${loja.instagram}")
	private String instagram;

	@ModelAttribute("qtdCarrinho")
	public int quantidadeNoCarrinho() {
		return carrinho.getQuantidadeTotal();
	}

	// endereco da pagina aberta (ex.: /loja/3), usado para destacar o item atual do menu
	@ModelAttribute("caminhoAtual")
	public String caminhoAtual(HttpServletRequest request) {
		return request.getRequestURI();
	}

	// primeiro nome de quem esta logado (null = visitante sem cadastro)
	@ModelAttribute("usuarioNome")
	public String usuarioNome() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (!logado(auth) || !(auth.getPrincipal() instanceof UsuarioLogado usuario)) {
			return null;
		}
		String nome = usuario.getNome() == null ? "" : usuario.getNome().trim();
		return nome.isEmpty() ? "você" : nome.split("\\s+")[0];
	}

	@ModelAttribute("ehAdmin")
	public boolean ehAdmin() {
		return temPapel("ROLE_ADMIN");
	}

	// endereco do painel no menu: a administradora abre nos produtos; o funcionario, nos pedidos;
	// clientes e visitantes nao veem o link (null)
	@ModelAttribute("linkPainel")
	public String linkPainel() {
		if (temPapel("ROLE_ADMIN")) {
			return "/admin/produtos";
		}
		if (temPapel("ROLE_FUNCIONARIO")) {
			return "/admin/pedidos";
		}
		return null;
	}

	private boolean temPapel(String papel) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return logado(auth) && auth.getAuthorities().stream().anyMatch(p -> p.getAuthority().equals(papel));
	}

	@ModelAttribute("lojaWhatsapp")
	public String lojaWhatsapp() {
		return whatsapp;
	}

	@ModelAttribute("lojaWhatsappExibicao")
	public String lojaWhatsappExibicao() {
		return whatsappExibicao;
	}

	@ModelAttribute("lojaInstagram")
	public String lojaInstagram() {
		return instagram;
	}

	private boolean logado(Authentication auth) {
		return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
	}

}
