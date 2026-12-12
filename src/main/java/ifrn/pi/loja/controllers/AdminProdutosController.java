package ifrn.pi.loja.controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.models.Categoria;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.models.Sabor;
import ifrn.pi.loja.repositories.ItemPedidoRepository;
import ifrn.pi.loja.repositories.ProdutoRepository;
import ifrn.pi.loja.repositories.SaborRepository;
import ifrn.pi.loja.servicos.ImagemService;

/**
 * Painel da loja: cadastro de brownies, copos e cestas.
 * So a conta de administradora entra aqui (veja SegurancaConfig).
 */
@Controller
@RequestMapping("/admin/produtos")
public class AdminProdutosController {

	@Autowired
	private ProdutoRepository produtoRepo;

	@Autowired
	private ItemPedidoRepository itemRepo;

	@Autowired
	private SaborRepository saborRepo;

	@Autowired
	private ImagemService imagens;

	// disponivel em todas as paginas deste controller (usado no <select> do formulario)
	@ModelAttribute("categorias")
	public Categoria[] categorias() {
		return Categoria.values();
	}

	@GetMapping
	public ModelAndView listar() {

		List<Produto> produtos = produtoRepo.findAll(Sort.by("nome"));

		ModelAndView mv = new ModelAndView("admin/produtos/lista");
		mv.addObject("produtos", produtos);
		// produtos do catalogo inicial que ainda estao com o nome provisorio (aparecem num aviso no topo)
		mv.addObject("nomesProvisorios", produtos.stream()
				.filter(p -> p.getNome() != null && p.getNome().contains("(nome a definir)")).toList());
		return mv;

	}

	@GetMapping("/form")
	public String form(Produto produto) {
		return "admin/produtos/form";
	}

	/**
	 * Salva o produto. A foto pode vir de tres jeitos (nesta ordem de prioridade):
	 * 1) arquivo enviado do computador, 2) link da internet, 3) "remover foto".
	 * Sem nenhum deles, a foto que o produto ja tinha continua.
	 */
	@PostMapping
	public ModelAndView salvar(Produto produto, @RequestParam(required = false) MultipartFile arquivo,
			@RequestParam(required = false) String linkImagem,
			@RequestParam(required = false) String removerImagem) {

		// a foto atual vem do banco, nao do formulario
		String imagemAnterior = null;
		if (produto.getId() != null) {
			imagemAnterior = produtoRepo.findById(produto.getId()).map(Produto::getImagem).orElse(null);
		}
		produto.setImagem(imagemAnterior);

		// cestas nao tem preco no site (o valor e combinado pelo WhatsApp): o campo pode ficar vazio
		boolean semPrecoNoSite = produto.getCategoria() != null && produto.getCategoria().isPrecoSobConsulta();
		if (semPrecoNoSite && (produto.getPreco() == null || produto.getPreco().signum() < 0)) {
			produto.setPreco(BigDecimal.ZERO);
		}

		boolean semNome = produto.getNome() == null || produto.getNome().isBlank();
		boolean semPreco = !semPrecoNoSite && (produto.getPreco() == null || produto.getPreco().signum() <= 0);

		if (semNome || semPreco || produto.getCategoria() == null) {
			return formComErro(produto,
					"Preencha o nome, a categoria e um preço maior que zero (as cestas não precisam de preço).");
		}

		// o banco guarda no maximo 255 letras no nome e 1000 na descricao
		produto.setNome(produto.getNome().trim());
		if (produto.getNome().length() > 255) {
			return formComErro(produto, "O nome do produto pode ter no máximo 255 letras.");
		}
		if (produto.getDescricao() != null && produto.getDescricao().length() > 1000) {
			return formComErro(produto, "A descrição pode ter no máximo 1000 letras.");
		}
		if (produto.getPreco() != null && produto.getPreco().compareTo(new BigDecimal("100000")) >= 0) {
			return formComErro(produto, "Confira o preço: ele está alto demais.");
		}

		String novaImagem;
		try {
			novaImagem = imagens.escolher(imagemAnterior, arquivo, linkImagem, removerImagem != null);
		} catch (IllegalArgumentException e) {
			return formComErro(produto, e.getMessage());
		}
		produto.setImagem(novaImagem);

		if (produto.getId() != null && !produtoRepo.existsById(produto.getId())) {
			produto.setId(null);
		}

		produtoRepo.save(produto);

		// a foto antiga enviada pelo painel nao e mais usada: apaga o arquivo
		if (imagemAnterior != null && !imagemAnterior.equals(novaImagem)) {
			imagens.apagarArquivoEnviado(imagemAnterior);
		}

		return new ModelAndView("redirect:/admin/produtos");
	}

	@GetMapping("/{id}/selecionar")
	public ModelAndView selecionar(@PathVariable Long id) {

		Optional<Produto> opt = produtoRepo.findById(id);

		if (opt.isEmpty()) {
			return new ModelAndView("redirect:/admin/produtos");
		}

		ModelAndView mv = new ModelAndView("admin/produtos/form");
		mv.addObject("produto", opt.get());
		return mv;

	}

	// Mostra ou esconde o produto da loja sem apagar nada
	@PostMapping("/{id}/alternar")
	public String alternarDisponibilidade(@PathVariable Long id) {

		Optional<Produto> opt = produtoRepo.findById(id);

		if (opt.isPresent()) {
			Produto produto = opt.get();
			produto.setDisponivel(!produto.isDisponivel());
			produtoRepo.save(produto);
		}

		return "redirect:/admin/produtos";
	}

	@PostMapping("/{id}/remover")
	public String remover(@PathVariable Long id) {

		Optional<Produto> opt = produtoRepo.findById(id);

		if (opt.isPresent()) {
			Produto produto = opt.get();

			if (itemRepo.existsByProduto(produto)) {
				// ja foi vendido: so esconde, para nao quebrar o historico dos pedidos
				produto.setDisponivel(false);
				produtoRepo.save(produto);
			} else {
				// os sabores (e as fotos deles) vao junto com o produto
				List<Sabor> sabores = saborRepo.findByProdutoOrderByNome(produto);
				for (Sabor sabor : sabores) {
					imagens.apagarArquivoEnviado(sabor.getImagem());
				}
				saborRepo.deleteAll(sabores);

				produtoRepo.delete(produto);
				imagens.apagarArquivoEnviado(produto.getImagem());
			}
		}

		return "redirect:/admin/produtos";
	}

	// arquivo maior que o limite do application.properties (spring.servlet.multipart.max-file-size)
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ModelAndView arquivoGrandeDemais() {

		ModelAndView mv = new ModelAndView("admin/produtos/form");
		mv.addObject("produto", new Produto());
		mv.addObject("categorias", Categoria.values());
		mv.addObject("erro", "A imagem é grande demais. Escolha uma de até 10 MB e preencha o produto de novo.");
		return mv;
	}

	private ModelAndView formComErro(Produto produto, String erro) {
		ModelAndView mv = new ModelAndView("admin/produtos/form");
		mv.addObject("produto", produto);
		mv.addObject("erro", erro);
		return mv;
	}

}
