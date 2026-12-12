package ifrn.pi.loja.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ifrn.pi.loja.models.Carrinho;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.repositories.ProdutoRepository;

@Controller
@RequestMapping("/carrinho")
public class CarrinhoController {

	@Autowired
	private ProdutoRepository produtoRepo;

	@Autowired
	private Carrinho carrinho;

	@GetMapping
	public ModelAndView ver() {

		ModelAndView mv = new ModelAndView("carrinho/ver");
		mv.addObject("itens", carrinho.getItens());
		mv.addObject("total", carrinho.getTotal());
		return mv;

	}

	@PostMapping("/adicionar/{idProduto}")
	public String adicionar(@PathVariable Long idProduto, @RequestParam(defaultValue = "1") int quantidade,
			@RequestParam(required = false) String sabor, @RequestParam(required = false) String personalizacao,
			RedirectAttributes redirect) {

		Optional<Produto> opt = produtoRepo.findById(idProduto);

		if (opt.isEmpty() || !opt.get().isDisponivel()) {
			return "redirect:/loja";
		}

		Produto produto = opt.get();

		// cestas nao tem preco no site: o pedido e feito pelo WhatsApp (a pagina do produto tem o botao)
		if (produto.getCategoria() != null && produto.getCategoria().isPrecoSobConsulta()) {
			return "redirect:/loja/" + idProduto;
		}

		String texto = personalizacao == null ? "" : personalizacao.trim();
		// o banco guarda ate 1000 letras na personalizacao (o sabor tambem entra nela)
		if (texto.length() > 800) {
			texto = texto.substring(0, 800);
		}
		String nomeNoAviso = produto.getNome();

		// produto com sabores: o cliente precisa escolher um dos sabores cadastrados
		List<String> sabores = produto.getListaSabores();
		if (!sabores.isEmpty()) {
			if (sabor == null || !sabores.contains(sabor)) {
				redirect.addFlashAttribute("erroSabor", true);
				return "redirect:/loja/" + idProduto;
			}
			// o sabor segue com o item (carrinho, pedido e painel). Sabores diferentes viram linhas separadas.
			texto = "Sabor: " + sabor + (texto.isEmpty() ? "" : "\n" + texto);
			nomeNoAviso = produto.getNome() + " (" + sabor + ")";
		}

		carrinho.adicionar(produto, limitar(quantidade), texto);

		// volta para a loja para o cliente continuar escolhendo, com um aviso (aparece uma vez so)
		redirect.addFlashAttribute("adicionadoNome", nomeNoAviso);

		return "redirect:/loja";
	}

	@PostMapping("/atualizar/{indice}")
	public String atualizar(@PathVariable int indice, @RequestParam(defaultValue = "1") int quantidade) {

		// chamado sozinho sempre que o cliente muda a quantidade; menor que 1 remove a linha
		carrinho.atualizar(indice, quantidade > 99 ? 99 : quantidade);

		return "redirect:/carrinho";
	}

	@PostMapping("/remover/{indice}")
	public String remover(@PathVariable int indice) {

		carrinho.remover(indice);

		return "redirect:/carrinho";
	}

	@PostMapping("/limpar")
	public String limpar() {

		carrinho.limpar();

		return "redirect:/carrinho";
	}

	private int limitar(int quantidade) {
		if (quantidade < 1) {
			return 1;
		}
		return Math.min(quantidade, 99);
	}

}
