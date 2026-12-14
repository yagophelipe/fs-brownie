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

import ifrn.pi.loja.models.Papel;
import ifrn.pi.loja.models.Usuario;
import ifrn.pi.loja.repositories.UsuarioRepository;

/**
 * Painel da loja: contas cadastradas. Aqui a administradora define quem e funcionario.
 * So a administradora acessa (regra /admin/** no SegurancaConfig).
 */
@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuariosController {

	// perfis que podem ser escolhidos na tela; a conta de administradora nao e criada nem alterada aqui
	private static final List<Papel> PAPEIS_EDITAVEIS = List.of(Papel.CLIENTE, Papel.FUNCIONARIO);

	@Autowired
	private UsuarioRepository usuarioRepo;

	@GetMapping
	public ModelAndView listar() {

		ModelAndView mv = new ModelAndView("admin/usuarios/lista");
		mv.addObject("usuarios", usuarioRepo.findAllByOrderByNomeAsc());
		mv.addObject("papeis", PAPEIS_EDITAVEIS);
		return mv;

	}

	@PostMapping("/{id}/papel")
	public String alterarPapel(@PathVariable Long id, @RequestParam Papel papel) {

		Optional<Usuario> opt = usuarioRepo.findById(id);

		if (opt.isEmpty() || !PAPEIS_EDITAVEIS.contains(papel)) {
			return "redirect:/admin/usuarios?erro";
		}

		Usuario usuario = opt.get();

		// a conta de administradora fica protegida: ninguem perde o acesso ao painel por engano
		if (usuario.getPapel() == Papel.ADMIN) {
			return "redirect:/admin/usuarios?erro";
		}

		usuario.setPapel(papel);
		usuarioRepo.save(usuario);
		return "redirect:/admin/usuarios?alterado";
	}

}
