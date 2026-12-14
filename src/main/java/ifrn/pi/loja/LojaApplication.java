package ifrn.pi.loja;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import ifrn.pi.loja.models.Categoria;
import ifrn.pi.loja.models.Configuracao;
import ifrn.pi.loja.models.Papel;
import ifrn.pi.loja.models.Produto;
import ifrn.pi.loja.models.Sabor;
import ifrn.pi.loja.models.Usuario;
import ifrn.pi.loja.repositories.ConfiguracaoRepository;
import ifrn.pi.loja.repositories.ProdutoRepository;
import ifrn.pi.loja.repositories.SaborRepository;
import ifrn.pi.loja.repositories.UsuarioRepository;

@SpringBootApplication
public class LojaApplication {
	private static final Logger LOG = LoggerFactory.getLogger(LojaApplication.class);
	private static final String SENHA_PADRAO = "trocar-esta-senha";
	private static final String SENHA_PADRAO_FUNCIONARIO = "funcionario123";

	private static final String MARCADOR_CATALOGO = "brownies-separados-v3";

	public static void main(String[] args) {
		String fuso = System.getenv().getOrDefault("LOJA_FUSO", "America/Fortaleza");
		TimeZone.setDefault(TimeZone.getTimeZone(fuso));
		SpringApplication.run(LojaApplication.class, args);
	}

	@Bean
	CommandLineRunner garantirAdministradora(UsuarioRepository usuarioRepo, PasswordEncoder encoder,
			@Value("${loja.admin.nome}") String nome, @Value("${loja.admin.email}") String email,
			@Value("${loja.admin.senha}") String senha, @Value("${loja.producao:false}") boolean producao) {
		return args -> {
			if (producao && (SENHA_PADRAO.equals(senha) || senha.length() < 8)) {
				throw new IllegalStateException(
						"Defina a variavel de ambiente ADMIN_SENHA com uma senha forte (8 ou mais caracteres) antes de publicar o site.");
			}

			String emailLimpo = email.trim().toLowerCase();

			Usuario admin = usuarioRepo.findByEmail(emailLimpo).orElseGet(Usuario::new);
			admin.setNome(nome);
			admin.setEmail(emailLimpo);
			admin.setSenha(encoder.encode(senha));
			admin.setPapel(Papel.ADMIN);
			usuarioRepo.save(admin);

			if (SENHA_PADRAO.equals(senha)) {
				LOG.warn("A senha do administrador ainda é a padrão. Troque loja.admin.senha no application.properties!");
			}
		};
	}

	@Bean
	CommandLineRunner prepararCatalogo(ProdutoRepository produtoRepo, SaborRepository saborRepo,
			ConfiguracaoRepository configRepo, JdbcTemplate jdbc, UsuarioRepository usuarioRepo,
			PasswordEncoder encoder, @Value("${loja.funcionario.nome}") String nomeFuncionario,
			@Value("${loja.funcionario.email}") String emailFuncionario,
			@Value("${loja.funcionario.senha}") String senhaFuncionario,
			@Value("${loja.producao:false}") boolean producao) {
		return args -> {
			try {
				int convertidos = jdbc.update("update pedido set forma_pagamento = 'CARTAO' "
						+ "where forma_pagamento in ('CARTAO_CREDITO', 'CARTAO_DEBITO')");
				if (convertidos > 0) {
					LOG.info("{} pedido(s) antigos com cartão de crédito/débito agora aparecem como Cartão.", convertidos);
				}
			} catch (Exception e) {
				LOG.warn("Não foi possível conferir a forma de pagamento dos pedidos antigos: {}", e.getMessage());
			}

			try {
				jdbc.execute("alter table usuario modify papel varchar(20)");
			} catch (Exception e) {
				LOG.warn("Não foi possível conferir a coluna de perfil dos usuários: {}", e.getMessage());
			}

			String emailFunc = emailFuncionario.trim().toLowerCase();
			if (!usuarioRepo.existsByEmail(emailFunc)) {
				boolean senhaFraca = SENHA_PADRAO_FUNCIONARIO.equals(senhaFuncionario) || senhaFuncionario.length() < 8;
				if (producao && senhaFraca) {
					LOG.warn("Funcionário de exemplo não criado: defina FUNC_SENHA (8 ou mais caracteres) para criá-lo.");
				} else {
					Usuario funcionario = new Usuario();
					funcionario.setNome(nomeFuncionario);
					funcionario.setEmail(emailFunc);
					funcionario.setSenha(encoder.encode(senhaFuncionario));
					funcionario.setPapel(Papel.FUNCIONARIO);
					usuarioRepo.save(funcionario);
					LOG.info("Conta de funcionário de exemplo criada: {}", emailFunc);
				}
			}

			if (!configRepo.existsById(MARCADOR_CATALOGO)) {
				catalogoInicial(produtoRepo, saborRepo);
				marcar(configRepo, MARCADOR_CATALOGO);
				LOG.info("Catálogo inicial cadastrado.");
			}
		};
	}

	private static void catalogoInicial(ProdutoRepository produtoRepo, SaborRepository saborRepo) {
		Produto brownie = cadastrar(produtoRepo, "Brownie", "Escolha o seu sabor favorito ao abrir o produto.",
				"10.00", Categoria.BROWNIE, false, "/img/sabores/brigadeiro.jpg");

		String[][] sabores = { { "Brigadeiro", "brigadeiro" }, { "Dois Amores", "dois-amores" },
				{ "Ferrero Rocher", "ferrero-rocher" }, { "Kit Kat", "kit-kat" },
				{ "Ninho", "ninho" }, { "Ninho + Nutella", "ninho-nutella" },
				{ "Ninho Crocante", "ninho-crocante" }, { "Oreo", "oreo" }, { "Ovomaltine", "ovomaltine" },
				{ "Recheado de chocolate", "recheado-chocolate" },
				{ "Recheado de doce de leite", "recheado-doce-de-leite" } };
		for (String[] s : sabores) {
			sabor(saborRepo, brownie, s[0], "/img/sabores/" + s[1] + ".jpg");
		}

		cadastrar(produtoRepo, "Brownie de cocada de maracujá",
				"Brownie de chocolate com cobertura de cocada cremosa de maracujá.", "10.00", Categoria.BROWNIE,
				false, "/img/produtos/brownie-cocada-maracuja.jpg");
		cadastrar(produtoRepo, "Brownie com cobertura de chocolates",
				"Brownie com pedaços de chocolates e confeitos coloridos só por cima.", "10.00", Categoria.BROWNIE,
				false, "/img/produtos/brownie-variados.jpg");

		cadastrar(produtoRepo, "Copo da felicidade de nozes caramelizadas",
				"Brownie em camadas com brigadeiro cremoso, finalizado com nozes caramelizadas.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-nozes.jpg");
		cadastrar(produtoRepo, "Copo da felicidade de uva",
				"Camadas de brownie, creme e brigadeiro, com uva verde por cima.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-uva.jpg");
		cadastrar(produtoRepo, "Copo da felicidade de morango",
				"Brownie em camadas com creme de chocolate e morango fresco por cima.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-morango.jpg");

		cadastrar(produtoRepo, "Copo da felicidade (nome a definir 1)",
				"Brownie em camadas com creme, calda de frutas vermelhas e morango.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-calda-morango.jpg");
		cadastrar(produtoRepo, "Copo da felicidade (nome a definir 2)",
				"Brownie em camadas com creme, Nutella, morango e pedaço de brownie.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-morango-nutella.jpg");
		cadastrar(produtoRepo, "Copo da felicidade (nome a definir 3)",
				"Copo da felicidade na embalagem com a etiqueta da FS Brownies.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-embalagem-etiqueta.jpg");
		cadastrar(produtoRepo, "Copo da felicidade (nome a definir 4)",
				"Brownie em camadas com creme e cobertura de Nutella.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-nutella.jpg");
		cadastrar(produtoRepo, "Copo da felicidade (nome a definir 5)",
				"Brownie em camadas com creme e morango.", "12.00",
				Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-morango-camadas.jpg");

		cadastrar(produtoRepo, "Cesta Parabéns com balão",
				"Cesta com brownies, biscoitos, geleia e mimos, laço de cetim e um balão com a mensagem que você escolher.",
				"0.00", Categoria.CESTA, true, "/img/produtos/cesta-parabens.jpg");
		cadastrar(produtoRepo, "Cesta Feliz Aniversário Coração",
				"Cesta personalizada com balão de coração, laços de cetim e brownies. Os itens são combinados com você.",
				"0.00", Categoria.CESTA, true, "/img/produtos/cesta-coracao.jpg");
		cadastrar(produtoRepo, "Cesta Feliz Aniversário Preta e Dourada",
				"Cesta personalizada com balão de aniversário, laços em lilás e dourado, brownies e mimos.",
				"0.00", Categoria.CESTA, true, "/img/produtos/cesta-preta-dourada.jpg");
		cadastrar(produtoRepo, "Cesta Parabéns Azul",
				"Cesta personalizada com balão azul \"Parabéns!\", laço branco, brownies e petiscos.",
				"0.00", Categoria.CESTA, true, "/img/produtos/cesta-azul-parabens.jpg");
		cadastrar(produtoRepo, "Cesta Parabéns Azul com Estrela",
				"Cesta personalizada com dois balões azuis, laços azul e amarelo, brownies, biscoitos e mimos.",
				"0.00", Categoria.CESTA, true, "/img/produtos/cesta-azul-baloes.jpg");
	}

	private static void marcar(ConfiguracaoRepository configRepo, String chave) {
		Configuracao marcador = new Configuracao();
		marcador.setChave(chave);
		marcador.setValor("ok");
		configRepo.save(marcador);
	}

	private static Produto cadastrar(ProdutoRepository repo, String nome, String descricao, String preco,
			Categoria categoria, boolean permitePersonalizacao, String imagem) {
		Optional<Produto> existente = repo.findFirstByNome(nome);
		if (existente.isPresent()) {
			return existente.get();
		}

		Produto p = new Produto();
		p.setNome(nome);
		p.setDescricao(descricao);
		p.setPreco(new BigDecimal(preco));
		p.setCategoria(categoria);
		p.setPermitePersonalizacao(permitePersonalizacao);
		p.setImagem(imagem);
		p.setDisponivel(true);
		return repo.save(p);
	}

	private static void sabor(SaborRepository repo, Produto produto, String nome, String imagem) {
		if (repo.existsByProdutoAndNomeIgnoreCase(produto, nome)) {
			return;
		}
		Sabor sabor = new Sabor();
		sabor.setProduto(produto);
		sabor.setNome(nome);
		sabor.setImagem(imagem);
		repo.save(sabor);
	}

}
