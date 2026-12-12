package ifrn.pi.loja.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.models.Categoria;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.repositories.ProdutoRepository;

@Controller
public class IndexController {

	@Autowired
	private ProdutoRepository produtoRepo;

	// e-mail de contato da loja (opcional) mostrado na Politica de Privacidade
	@Value("${loja.email-contato:}")
	private String emailContato;

	// Primeira pagina: mostra a logo antes de abrir a loja
	@GetMapping("/")
	public String abertura() {
		return "splash";
	}

	// Sobre nos: a historia da loja
	@GetMapping("/sobre")
	public String sobre() {
		return "sobre";
	}

	// Politica de Privacidade (LGPD): quais dados a loja guarda, para que e como pedir acesso ou exclusao
	@GetMapping("/privacidade")
	public ModelAndView privacidade() {
		ModelAndView mv = new ModelAndView("privacidade");
		mv.addObject("emailContato", emailContato == null || emailContato.isBlank() ? null : emailContato.trim());
		return mv;
	}

	// Pagina inicial da loja: apresenta os produtos (sem preco), uma vitrine por categoria
	@GetMapping("/inicio")
	public ModelAndView inicio() {

		Map<Categoria, List<Produto>> secoes = new LinkedHashMap<>();

		for (Categoria categoria : Categoria.values()) {
			List<Produto> produtos = produtoRepo.findByCategoriaAndDisponivelTrueOrderByNome(categoria).stream()
					.limit(4).toList();
			if (!produtos.isEmpty()) {
				secoes.put(categoria, produtos);
			}
		}

		ModelAndView mv = new ModelAndView("home");
		mv.addObject("secoes", secoes);
		return mv;

	}

}
