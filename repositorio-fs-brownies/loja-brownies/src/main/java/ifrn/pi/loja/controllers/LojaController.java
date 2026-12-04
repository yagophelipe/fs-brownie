package ifrn.pi.loja.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.models.Categoria;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.repositories.ProdutoRepository;

/**
 * A loja: todos os produtos a venda (com preco) e a pagina de cada produto.
 */
@Controller
@RequestMapping("/loja")
public class LojaController {

	@Autowired
	private ProdutoRepository produtoRepo;

	// /loja  (todos)  ou  /loja?categoria=CESTA  (so uma categoria)
	@GetMapping
	public ModelAndView listar(@RequestParam(required = false) Categoria categoria) {

		// um grupo por categoria; categorias sem produto nao aparecem
		Map<Categoria, List<Produto>> secoes = new LinkedHashMap<>();

		for (Categoria c : Categoria.values()) {
			if (categoria != null && c != categoria) {
				continue;
			}
			List<Produto> produtos = produtoRepo.findByCategoriaAndDisponivelTrueOrderByNome(c);
			if (!produtos.isEmpty()) {
				secoes.put(c, produtos);
			}
		}

		ModelAndView mv = new ModelAndView("loja/lista");
		mv.addObject("secoes", secoes);
		mv.addObject("categorias", Categoria.values());
		mv.addObject("categoriaSelecionada", categoria);
		return mv;

	}

	@GetMapping("/{id}")
	public ModelAndView detalhar(@PathVariable Long id) {

		Optional<Produto> opt = produtoRepo.findById(id);

		if (opt.isEmpty() || !opt.get().isDisponivel()) {
			return new ModelAndView("redirect:/loja");
		}

		ModelAndView mv = new ModelAndView("loja/detalhes");
		mv.addObject("produto", opt.get());
		return mv;

	}

}
