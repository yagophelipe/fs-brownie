package ifrn.pi.loja.controllers;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.models.Papel;
import ifrn.pi.loja.models.Usuario;
import ifrn.pi.loja.repositories.UsuarioRepository;

@Controller
public class ContaController {
	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	@Autowired
	private UsuarioRepository usuarioRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@GetMapping("/login")
	public ModelAndView login(@RequestParam(required = false) String pedido) {
		boolean noPedido = pedido != null;

		if (jaLogado()) {
			return new ModelAndView(noPedido ? "redirect:/pedidos/finalizar" : "redirect:/inicio");
		}

		ModelAndView mv = new ModelAndView("conta/login");
		mv.addObject("noPedido", noPedido);
		return mv;
	}

	@GetMapping("/cadastro")
	public ModelAndView formularioCadastro(@RequestParam(required = false) String pedido) {
		boolean noPedido = pedido != null;

		if (jaLogado()) {
			return new ModelAndView(noPedido ? "redirect:/pedidos/finalizar" : "redirect:/inicio");
		}

		ModelAndView mv = new ModelAndView("conta/cadastro");
		mv.addObject("noPedido", noPedido);
		return mv;
	}

	@PostMapping("/cadastro")
	public ModelAndView cadastrar(@RequestParam String nome, @RequestParam String email,
			@RequestParam String senha, @RequestParam String confirmarSenha,
			@RequestParam(required = false) String destino) {
		boolean noPedido = "pedido".equals(destino);
		String nomeLimpo = nome.trim();
		String emailLimpo = email.trim().toLowerCase();

		String erro = validar(nomeLimpo, emailLimpo, senha, confirmarSenha);

		if (erro == null) {
			Usuario usuario = new Usuario();
			usuario.setNome(nomeLimpo);
			usuario.setEmail(emailLimpo);
			usuario.setSenha(passwordEncoder.encode(senha));
			usuario.setPapel(Papel.CLIENTE);

			try {
				usuarioRepo.save(usuario);
				return new ModelAndView("redirect:/login?cadastrado" + (noPedido ? "&pedido" : ""));
			} catch (DataIntegrityViolationException e) {
				erro = "Já existe uma conta com este e-mail. Tente entrar.";
			}
		}

		ModelAndView mv = new ModelAndView("conta/cadastro");
		mv.addObject("noPedido", noPedido);
		mv.addObject("erro", erro);
		mv.addObject("nome", nomeLimpo);
		mv.addObject("email", emailLimpo);
		return mv;
	}

	@RequestMapping("/acesso-negado")
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public String acessoNegado() {
		return "conta/acesso-negado";
	}

	private String validar(String nome, String email, String senha, String confirmarSenha) {
		if (nome.isEmpty() || nome.length() > 100) {
			return "Digite o seu nome.";
		}
		if (email.length() > 150 || !EMAIL.matcher(email).matches()) {
			return "Digite um e-mail válido.";
		}
		if (senha.length() < 8) {
			return "A senha precisa ter pelo menos 8 caracteres.";
		}
		if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
			return "A senha é muito longa. Use no máximo 72 caracteres.";
		}
		if (!senha.equals(confirmarSenha)) {
			return "As duas senhas não são iguais.";
		}
		if (usuarioRepo.existsByEmail(email)) {
			return "Já existe uma conta com este e-mail. Tente entrar.";
		}
		return null;
	}

	private boolean jaLogado() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
	}

}
