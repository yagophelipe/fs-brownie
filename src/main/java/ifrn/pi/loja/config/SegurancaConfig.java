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

@Configuration
@EnableWebSecurity
public class SegurancaConfig {
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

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
				.requestMatchers("/admin/pedidos", "/admin/pedidos/**").hasAnyRole("ADMIN", "FUNCIONARIO")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				.anyRequest().permitAll())

			.formLogin(login -> login
				.loginPage("/login")
				.usernameParameter("email")
				.passwordParameter("senha")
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
