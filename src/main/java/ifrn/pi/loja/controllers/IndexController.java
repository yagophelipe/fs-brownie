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

	@Value("${loja.email-contato:}")
	private String emailContato;

	@GetMapping("/")
	public String abertura() {
		return "splash";
	}

	@GetMapping("/sobre")
	public String sobre() {
		return "sobre";
	}

	@GetMapping("/privacidade")
	public ModelAndView privacidade() {
		ModelAndView mv = new ModelAndView("privacidade");
		mv.addObject("emailContato", emailContato == null || emailContato.isBlank() ? null : emailContato.trim());
		return mv;
	}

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
