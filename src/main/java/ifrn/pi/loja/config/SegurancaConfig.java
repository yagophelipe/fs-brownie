package ifrn.pi.loja.config;

import java.util.Collection;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import ifrn.pi.loja.models.Usuario;
import ifrn.pi.loja.repositories.UsuarioRepository;

/**
 * Regras de acesso do site:
 *  - qualquer pessoa pode navegar e montar carrinho; na hora de ENVIAR o pedido ela entra,
 *    cria uma conta ou continua sem cadastro (veja PedidosController);
 *  - /admin/** so abre para quem tem a conta de administrador.
 */
@Configuration
@EnableWebSecurity
public class SegurancaConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ensina o Spring a procurar o usuario pelo e-mail no banco
	@Bean
	public UserDetailsService userDetailsService(UsuarioRepository usuarioRepo) {
		return email -> {
			Usuario usuario = usuarioRepo.findByEmail(email.trim().toLowerCase())
					.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

			return new UsuarioLogado(usuario.getEmail(), usuario.getSenha(), usuario.getNome(),
					List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPapel().name())));
		};
	}

	@Bean
	public SecurityFilterChain filtros(HttpSecurity http) throws Exception {

		http
			.authorizeHttpRequests(regras -> regras
				// a ordem importa: a regra mais especifica vem primeiro
				.requestMatchers("/admin/pedidos", "/admin/pedidos/**").hasAnyRole("ADMIN", "FUNCIONARIO")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.anyRequest().permitAll())

			.formLogin(login -> login
				.loginPage("/login")
				.usernameParameter("email")
				.passwordParameter("senha")
				// quem veio do carrinho (campo escondido destino=pedido) volta para a entrega;
				// a administradora vai para o painel; o funcionario para os pedidos; clientes para a pagina inicial
				.successHandler((request, response, autenticacao) -> {
					String destino;
					if ("pedido".equals(request.getParameter("destino"))) {
						destino = "/pedidos/finalizar";
					} else {
						if (tem(autenticacao.getAuthorities(), "ROLE_ADMIN")) {
							destino = "/admin/produtos";
						} else if (tem(autenticacao.getAuthorities(), "ROLE_FUNCIONARIO")) {
							destino = "/admin/pedidos";
						} else {
							destino = "/inicio";
						}
					}
					response.sendRedirect(request.getContextPath() + destino);
				})
				// senha errada: volta ao login mantendo o "modo pedido", se for o caso
				.failureHandler((request, response, excecao) -> {
					boolean noPedido = "pedido".equals(request.getParameter("destino"));
					response.sendRedirect(request.getContextPath() + "/login?erro" + (noPedido ? "&pedido" : ""));
				})
				.permitAll())

			.logout(logout -> logout
				.logoutUrl("/logout")
				.logoutSuccessUrl("/inicio")
				.permitAll())

			.exceptionHandling(erro -> erro.accessDeniedPage("/acesso-negado"));

		return http.build();
	}

	private static boolean tem(Collection<? extends GrantedAuthority> permissoes, String papel) {
		return permissoes.stream().anyMatch(p -> p.getAuthority().equals(papel));
	}

}
