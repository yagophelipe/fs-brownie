package ifrn.pi.loja.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.models.Sabor;
import ifrn.pi.loja.repositories.ProdutoRepository;
import ifrn.pi.loja.repositories.SaborRepository;
import ifrn.pi.loja.servicos.ImagemService;

/**
 * Painel da loja: sabores de um produto, cada um com a sua foto.
 * Na loja, o cliente escolhe o sabor numa caixinha e a foto do produto troca.
 */
@Controller
@RequestMapping("/admin/produtos/{idProduto}/sabores")
public class AdminSaboresController {

	@Autowired
	private ProdutoRepository produtoRepo;

	@Autowired
	private SaborRepository saborRepo;

	@Autowired
	private ImagemService imagens;

	@GetMapping
	public ModelAndView listar(@PathVariable Long idProduto) {

		Optional<Produto> opt = produtoRepo.findById(idProduto);

		if (opt.isEmpty()) {
			return new ModelAndView("redirect:/admin/produtos");
		}

		ModelAndView mv = new ModelAndView("admin/sabores/lista");
		mv.addObject("produto", opt.get());
		mv.addObject("sabores", saborRepo.findByProdutoOrderByNome(opt.get()));
		return mv;
	}

	@PostMapping
	public String adicionar(@PathVariable Long idProduto, @RequestParam String nome,
			@RequestParam(required = false) MultipartFile arquivo, @RequestParam(required = false) String linkImagem,
			RedirectAttributes redirect) {

		Optional<Produto> opt = produtoRepo.findById(idProduto);
		if (opt.isEmpty()) {
			return "redirect:/admin/produtos";
		}
		Produto produto = opt.get();

		String limpo = nome.trim();
		if (limpo.isEmpty() || limpo.length() > 100) {
			redirect.addFlashAttribute("erro", "Digite o nome do sabor (até 100 letras).");
			return voltar(idProduto);
		}
		if (saborRepo.existsByProdutoAndNomeIgnoreCase(produto, limpo)) {
			redirect.addFlashAttribute("erro", "Este sabor já existe neste produto.");
			return voltar(idProduto);
		}

		String imagem;
		try {
			imagem = imagens.escolher(null, arquivo, linkImagem, false);
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
			return voltar(idProduto);
		}

		Sabor sabor = new Sabor();
		sabor.setProduto(produto);
		sabor.setNome(limpo);
		sabor.setImagem(imagem);
		saborRepo.save(sabor);

		redirect.addFlashAttribute("ok", "Sabor \"" + limpo + "\" adicionado.");
		return voltar(idProduto);
	}

	@PostMapping("/{idSabor}/foto")
	public String trocarFoto(@PathVariable Long idProduto, @PathVariable Long idSabor,
			@RequestParam(required = false) MultipartFile arquivo, @RequestParam(required = false) String linkImagem,
			@RequestParam(required = false) String removerImagem, RedirectAttributes redirect) {

		Optional<Produto> optProduto = produtoRepo.findById(idProduto);
		if (optProduto.isEmpty()) {
			return "redirect:/admin/produtos";
		}

		// so mexe em sabor que pertence a este produto
		Optional<Sabor> opt = saborRepo.findByIdAndProduto(idSabor, optProduto.get());
		if (opt.isEmpty()) {
			return voltar(idProduto);
		}
		Sabor sabor = opt.get();

		String anterior = sabor.getImagem();
		String nova;
		try {
			nova = imagens.escolher(anterior, arquivo, linkImagem, removerImagem != null);
		} catch (IllegalArgumentException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
			return voltar(idProduto);
		}

		sabor.setImagem(nova);
		saborRepo.save(sabor);

		if (anterior != null && !anterior.equals(nova)) {
			imagens.apagarArquivoEnviado(anterior);
		}

		redirect.addFlashAttribute("ok", "Foto de \"" + sabor.getNome() + "\" atualizada.");
		return voltar(idProduto);
	}

	@PostMapping("/{idSabor}/remover")
	public String remover(@PathVariable Long idProduto, @PathVariable Long idSabor, RedirectAttributes redirect) {

		Optional<Produto> optProduto = produtoRepo.findById(idProduto);
		if (optProduto.isEmpty()) {
			return "redirect:/admin/produtos";
		}

		Optional<Sabor> opt = saborRepo.findByIdAndProduto(idSabor, optProduto.get());
		if (opt.isPresent()) {
			Sabor sabor = opt.get();
			saborRepo.delete(sabor);
			imagens.apagarArquivoEnviado(sabor.getImagem());
			redirect.addFlashAttribute("ok", "Sabor \"" + sabor.getNome() + "\" removido.");
		}

		return voltar(idProduto);
	}

	// foto maior que o limite do application.properties
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public String arquivoGrandeDemais() {
		return "redirect:/admin/produtos?imagemGrande";
	}

	private String voltar(Long idProduto) {
		return "redirect:/admin/produtos/" + idProduto + "/sabores";
	}

}
