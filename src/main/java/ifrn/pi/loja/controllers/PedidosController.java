package ifrn.pi.loja.controllers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.config.UsuarioLogado;
import ifrn.pi.loja.models.Carrinho;
import ifrn.pi.loja.models.FormaPagamento;
import ifrn.pi.loja.models.ItemCarrinho;
import ifrn.pi.loja.models.ItemPedido;
import ifrn.pi.loja.models.Pedido;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.models.StatusPedido;
import ifrn.pi.loja.repositories.ItemPedidoRepository;
import ifrn.pi.loja.repositories.PedidoRepository;
import ifrn.pi.loja.repositories.ProdutoRepository;
import ifrn.pi.loja.servicos.PedidoRecebido;
import ifrn.pi.loja.servicos.PixPagamento;
import ifrn.pi.loja.servicos.Telefones;
import ifrn.pi.loja.servicos.WhatsAppService;
import jakarta.servlet.http.HttpSession;

/**
 * Finalizacao da compra: entrega e pagamento, gravacao do pedido e confirmacao.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidosController {

	// sugestoes que aparecem quando o cliente digita o bairro (o cliente pode escrever outro)
	private static final List<String> BAIRROS_SUGERIDOS = List.of("Centro", "Alto da Beleza", "Boi Esperança");

	@Autowired
	private ProdutoRepository produtoRepo;

	@Autowired
	private PedidoRepository pedidoRepo;

	@Autowired
	private ItemPedidoRepository itemRepo;

	@Autowired
	private Carrinho carrinho;

	@Autowired
	private ApplicationEventPublisher eventos;

	@Autowired
	private PixPagamento pix;

	@Autowired
	private WhatsAppService whatsApp;

	// chave publica do Google Maps (application.properties). Vazia = busca do Google desligada
	@Value("${loja.google-maps-api-key:}")
	private String googleMapsKey;

	@GetMapping("/finalizar")
	public ModelAndView finalizar(Pedido pedido, HttpSession session) {

		if (carrinho.isVazio()) {
			return new ModelAndView("redirect:/carrinho");
		}

		// Antes de enviar o pedido: entrar, criar conta ou continuar sem cadastro
		UsuarioLogado usuario = usuarioLogado();
		if (usuario == null && !escolheuSemCadastro(session)) {
			return new ModelAndView("redirect:/login?pedido");
		}

		// quem tem conta ja ve o nome preenchido
		if (usuario != null && vazio(pedido.getNomeCliente())) {
			pedido.setNomeCliente(usuario.getNome());
		}

		return checkout(pedido, null);
	}

	// "Continuar sem cadastro": lembra a escolha nesta sessao e segue para a entrega
	@GetMapping("/convidado")
	public String continuarSemCadastro(HttpSession session) {
		session.setAttribute("convidado", true);
		return "redirect:/pedidos/finalizar";
	}

	@PostMapping
	@Transactional
	public ModelAndView salvar(Pedido pedido, HttpSession session) {

		if (carrinho.isVazio()) {
			return new ModelAndView("redirect:/carrinho");
		}

		// o servidor tambem confere: sem conta e sem ter escolhido "sem cadastro", nao envia
		if (usuarioLogado() == null && !escolheuSemCadastro(session)) {
			return new ModelAndView("redirect:/login?pedido");
		}

		// Monta os itens a partir do banco: o preco vem do cadastro, nunca do navegador
		List<ItemPedido> itens = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;

		for (ItemCarrinho ic : carrinho.getItens()) {
			Optional<Produto> opt = produtoRepo.findById(ic.getProdutoId());
			if (opt.isEmpty() || !opt.get().isDisponivel()) {
				continue; // produto saiu da loja enquanto estava no carrinho
			}

			Produto produto = opt.get();
			ItemPedido item = new ItemPedido();
			item.setProduto(produto);
			item.setQuantidade(ic.getQuantidade());
			item.setPrecoUnitario(produto.getPreco());
			item.setPersonalizacao(ic.getPersonalizacao());

			itens.add(item);
			total = total.add(item.getSubtotal());
		}

		if (itens.isEmpty()) {
			carrinho.limpar();
			return new ModelAndView("redirect:/carrinho");
		}

		// entrega e pagamento: se algo estiver errado, volta ao formulario com a mensagem e os dados preenchidos
		String erro = validar(pedido, total);
		if (erro != null) {
			return checkout(pedido, erro);
		}

		// Campos controlados pelo servidor (o formulario nao pode alterar)
		pedido.setId(null);
		pedido.setDataHora(LocalDateTime.now());
		pedido.setStatus(StatusPedido.PENDENTE);
		pedido.setTotal(total);
		pedidoRepo.save(pedido);

		for (ItemPedido item : itens) {
			item.setPedido(pedido);
		}
		itemRepo.saveAll(itens);

		carrinho.limpar();

		// so quem acabou de fazer o pedido consegue abrir a confirmacao
		session.setAttribute("ultimoPedido", pedido.getId());

		// avisa o cliente no WhatsApp (depois que o pedido estiver salvo, em segundo plano)
		eventos.publishEvent(new PedidoRecebido(pedido.getId()));

		return new ModelAndView("redirect:/pedidos/" + pedido.getId() + "/confirmacao");
	}

	@GetMapping("/{id}/confirmacao")
	public ModelAndView confirmacao(@PathVariable Long id, HttpSession session) {

		Optional<Pedido> opt = pedidoRepo.findById(id);

		if (opt.isEmpty() || !id.equals(session.getAttribute("ultimoPedido"))) {
			return new ModelAndView("redirect:/inicio");
		}

		Pedido pedido = opt.get();

		ModelAndView mv = new ModelAndView("pedidos/confirmacao");
		mv.addObject("pedido", pedido);
		mv.addObject("itens", itemRepo.findByPedido(pedido));

		// Pix: chave da loja e codigo "copia e cola" ja com o valor do pedido (null = nao configurado)
		mv.addObject("pixChave", pix.chave());
		mv.addObject("pixCopiaECola",
				pedido.getFormaPagamento() == FormaPagamento.PIX ? pix.copiaECola(pedido.getTotal()) : null);

		// texto que ja vem escrito quando o cliente abre o WhatsApp da loja
		String nome = pedido.getNomeCliente();
		mv.addObject("mensagemWhatsapp", pedido.getFormaPagamento() == FormaPagamento.PIX
				? "Olá! Sou " + nome + " e fiz um pedido pelo site. Segue o comprovante do Pix."
				: "Olá! Sou " + nome + " e acabei de fazer um pedido no site.");

		// true quando o envio automatico de WhatsApp esta configurado
		mv.addObject("avisoAutomatico", whatsApp.ativo());
		return mv;
	}

	// ---------------------------------------------------------------- apoio

	private ModelAndView checkout(Pedido pedido, String erro) {

		BigDecimal total = carrinho.getTotal();

		ModelAndView mv = new ModelAndView("pedidos/checkout");
		mv.addObject("pedido", pedido);
		mv.addObject("itens", carrinho.getItens());
		mv.addObject("total", total);
		mv.addObject("trocoMinimo", total.add(new BigDecimal("0.01")));
		mv.addObject("bairros", BAIRROS_SUGERIDOS);
		mv.addObject("googleMapsKey", googleMapsKey);
		mv.addObject("formasPagamento", FormaPagamento.values());
		if (erro != null) {
			mv.addObject("erro", erro);
		}
		return mv;
	}

	/** Devolve a mensagem de erro (ou null se esta tudo certo) e ajusta CEP e troco no proprio pedido. */
	private String validar(Pedido pedido, BigDecimal total) {

		if (vazio(pedido.getNomeCliente()) || vazio(pedido.getTelefone()) || vazio(pedido.getRua())
				|| vazio(pedido.getNumero()) || vazio(pedido.getBairro()) || pedido.getDataEntrega() == null) {
			return "Preencha o seu nome, o WhatsApp, a rua, o número, o bairro e o dia da entrega.";
		}

		// o servidor tambem confere o tamanho (o limite do formulario pode ser burlado)
		if (longo(pedido.getNomeCliente(), 120) || longo(pedido.getTelefone(), 30) || longo(pedido.getRua(), 150)
				|| longo(pedido.getNumero(), 20) || longo(pedido.getBairro(), 100) || longo(pedido.getCidade(), 100)
				|| longo(pedido.getComplemento(), 200) || longo(pedido.getObservacoes(), 1000)) {
			return "Algum campo ficou grande demais. Confira o endereço e as observações.";
		}

		// o dia da entrega tem que ser de hoje ate 2 anos para frente
		LocalDate hoje = LocalDate.now();
		if (pedido.getDataEntrega().isBefore(hoje) || pedido.getDataEntrega().isAfter(hoje.plusYears(2))) {
			return "Escolha um dia de entrega a partir de hoje.";
		}

		// o aviso de confirmacao vai para este numero
		if (Telefones.paraWhatsapp(pedido.getTelefone()) == null) {
			return "Digite o WhatsApp com DDD, por exemplo (84) 99999-9999.";
		}

		// CEP: so numeros, 8 digitos; guarda no formato 00000-000
		String cep = pedido.getCep() == null ? "" : pedido.getCep().replaceAll("\\D", "");
		if (cep.length() != 8) {
			return "Digite um CEP com 8 números.";
		}
		pedido.setCep(cep.substring(0, 5) + "-" + cep.substring(5));

		// pagamento
		FormaPagamento forma = pedido.getFormaPagamento();
		if (forma == null) {
			return "Escolha a forma de pagamento.";
		}

		if (forma == FormaPagamento.DINHEIRO) {
			if (pedido.getPrecisaTroco() == null) {
				return "Diga se você precisa de troco.";
			}
			if (pedido.getPrecisaTroco()) {
				BigDecimal para = pedido.getTrocoPara();
				if (para == null || para.compareTo(total) <= 0) {
					return "O valor para o troco precisa ser maior que o total do pedido ("
							+ String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", total) + ").";
				}
				if (para.compareTo(new BigDecimal("10000")) > 0) {
					return "Confira o valor para o troco: ele está alto demais.";
				}
				pedido.setTrocoPara(para.setScale(2, RoundingMode.HALF_UP));
			} else {
				pedido.setTrocoPara(null);
			}
		} else {
			// troco so existe no pagamento em dinheiro
			pedido.setPrecisaTroco(null);
			pedido.setTrocoPara(null);
		}

		return null;
	}

	private UsuarioLogado usuarioLogado() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
				&& auth.getPrincipal() instanceof UsuarioLogado usuario) {
			return usuario;
		}
		return null;
	}

	private boolean escolheuSemCadastro(HttpSession session) {
		return Boolean.TRUE.equals(session.getAttribute("convidado"));
	}

	private boolean vazio(String texto) {
		return texto == null || texto.isBlank();
	}

	private boolean longo(String texto, int maximo) {
		return texto != null && texto.length() > maximo;
	}

}
