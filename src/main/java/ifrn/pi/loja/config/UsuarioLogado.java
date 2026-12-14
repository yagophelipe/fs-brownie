package ifrn.pi.loja.config;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class UsuarioLogado extends User {
	private static final long serialVersionUID = 1L;

	private final String nome;

	public UsuarioLogado(String email, String senhaHash, String nome,
			Collection<? extends GrantedAuthority> permissoes) {
		super(email, senhaHash, permissoes);
		this.nome = nome;
	}

	public String getNome() {
		return nome;
	}

}
