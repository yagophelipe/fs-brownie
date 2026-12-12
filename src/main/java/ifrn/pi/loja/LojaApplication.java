package ifrn.pi.loja;

import java.math.BigDecimal;
import java.util.List;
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

	// marcador de "o catalogo inicial ja foi cadastrado": o passo abaixo roda uma unica vez
	private static final String MARCADOR_CATALOGO = "catalogo-inicial-v2";
	// segundo passo unico: brownie de cocada de maracuja e brownie com cobertura viram produtos separados
	private static final String MARCADOR_BROWNIES_SEPARADOS = "brownies-separados-v3";

	// produtos de exemplo de versoes anteriores: na primeira vez sao ESCONDIDOS (nunca apagados)
	private static final List<String> EXEMPLOS_ANTIGOS = List.of("Brownie tradicional",
			"Brownie de Ninho com Nutella", "Brownie de doce de leite com nozes", "Caixa com 6 brownies",
			"Brownie artesanal", "Cesta mini presente", "Cesta café da manhã", "Cesta aniversário premium");

	public static void main(String[] args) {
		// "hoje" (data de entrega) e a hora dos pedidos seguem o fuso da loja, mesmo num servidor em UTC
		String fuso = System.getenv().getOrDefault("LOJA_FUSO", "America/Fortaleza");
		TimeZone.setDefault(TimeZone.getTimeZone(fuso));
		SpringApplication.run(LojaApplication.class, args);
	}

	/**
	 * Garante a conta da administradora (dona da loja). Os dados vêm do application.properties
	 * e são conferidos a cada início: para trocar o e-mail ou a senha do admin, mude lá e reinicie.
	 */
	@Bean
	CommandLineRunner garantirAdministradora(UsuarioRepository usuarioRepo, PasswordEncoder encoder,
			@Value("${loja.admin.nome}") String nome, @Value("${loja.admin.email}") String email,
			@Value("${loja.admin.senha}") String senha, @Value("${loja.producao:false}") boolean producao) {
		return args -> {
			// na hospedagem o site nao inicia com a senha padrao (ela esta publica no GitHub)
			if (producao && (SENHA_PADRAO.equals(senha) || senha.length() < 8)) {
				throw new IllegalStateException(
						"Defina a variavel de ambiente ADMIN_SENHA com uma senha forte (8 ou mais caracteres) antes de publicar o site.");
			}

			String emailLimpo = email.trim().toLowerCase();

			Usuario admin = usuarioRepo.findByEmail(emailLimpo).orElseGet(Usuario::new);
			admin.setNome(nome);
			admin.setEmail(emailLimpo);
			admin.setSenha(encoder.encode(senha)); // no banco fica so o hash
			admin.setPapel(Papel.ADMIN);
			usuarioRepo.save(admin);

			if (SENHA_PADRAO.equals(senha)) {
				LOG.warn("A senha do administrador ainda é a padrão. Troque loja.admin.senha no application.properties!");
			}
		};
	}

	/**
	 * Prepara o catalogo da loja.
	 * Os PRECOS dos brownies e dos copos sao so de exemplo: ajuste em /admin/produtos.
	 * As cestas nao tem preco no site (o valor e combinado pelo WhatsApp).
	 */
	@Bean
	CommandLineRunner prepararCatalogo(ProdutoRepository produtoRepo, SaborRepository saborRepo,
			ConfiguracaoRepository configRepo, JdbcTemplate jdbc) {
		return args -> {

			// A categoria "Docinhos de festa" foi removida. Se alguem tinha produtos nela, eles ficam
			// escondidos (em Brownies) para voce decidir o que fazer no painel.
			try {
				jdbc.update("update produto set categoria = 'BROWNIE', disponivel = false "
						+ "where categoria = 'DOCINHO_DE_FESTA'");
			} catch (Exception e) {
				LOG.warn("Não foi possível conferir produtos da antiga categoria Docinhos de festa: {}", e.getMessage());
			}

			if (!configRepo.existsById(MARCADOR_CATALOGO)) {
				catalogoInicial(produtoRepo, saborRepo);
				marcar(configRepo, MARCADOR_CATALOGO);
				LOG.info("Catálogo inicial cadastrado.");
			}

			if (!configRepo.existsById(MARCADOR_BROWNIES_SEPARADOS)) {
				separaBrownies(produtoRepo, saborRepo);
				marcar(configRepo, MARCADOR_BROWNIES_SEPARADOS);
				LOG.info("Brownie de cocada de maracujá e brownie com cobertura separados.");
			}
		};
	}

	private static void catalogoInicial(ProdutoRepository produtoRepo, SaborRepository saborRepo) {

			// ---- esconde os exemplos antigos ----
			for (String nome : EXEMPLOS_ANTIGOS) {
				produtoRepo.findFirstByNome(nome).ifPresent(p -> {
					p.setDisponivel(false);
					produtoRepo.save(p);
				});
			}

			// ---- Brownies: UM produto, varios sabores, cada sabor com a sua foto ----
			Produto brownie = cadastrar(produtoRepo, "Brownie", "Escolha o seu sabor favorito ao abrir o produto.",
					"10.00", Categoria.BROWNIE, false, "/img/produtos/brownie-variados.jpg");

			String[][] sabores = { { "Brigadeiro", "brigadeiro" }, { "Dois Amores", "dois-amores" },
					{ "Ferrero Rocher", "ferrero-rocher" }, { "Kit Kat", "kit-kat" },
					{ "Ninho", "ninho" }, { "Ninho + Nutella", "ninho-nutella" },
					{ "Ninho Crocante", "ninho-crocante" }, { "Oreo", "oreo" }, { "Ovomaltine", "ovomaltine" },
					{ "Recheado de chocolate", "recheado-chocolate" },
					{ "Recheado de doce de leite", "recheado-doce-de-leite" } };
			for (String[] s : sabores) {
				sabor(saborRepo, brownie, s[0], "/img/sabores/" + s[1] + ".jpg");
			}

			// ---- Copos da felicidade ----
			cadastrar(produtoRepo, "Copo da felicidade de nozes caramelizadas",
					"Brownie em camadas com brigadeiro cremoso, finalizado com nozes caramelizadas.", "12.00",
					Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-nozes.jpg");
			cadastrar(produtoRepo, "Copo da felicidade de uva",
					"Camadas de brownie, creme e brigadeiro, com uva verde por cima.", "12.00",
					Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-uva.jpg");
			cadastrar(produtoRepo, "Copo da felicidade de morango",
					"Brownie em camadas com creme de chocolate e morango fresco por cima.", "12.00",
					Categoria.COPO_DA_FELICIDADE, false, "/img/produtos/copo-morango.jpg");

			// copos novos: troque os NOMES (e confira os preços) em /admin/produtos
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

			// ---- Cestas personalizadas (sem preco: o valor varia e e combinado pelo WhatsApp) ----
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

	/**
	 * O brownie de cocada de maracuja e o brownie com cobertura de chocolates por cima deixam de ser
	 * sabores/foto do produto "Brownie" e viram produtos proprios na categoria Brownies.
	 */
	private static void separaBrownies(ProdutoRepository produtoRepo, SaborRepository saborRepo) {

		produtoRepo.findFirstByNome("Brownie").ifPresent(brownie -> {
			for (Sabor s : saborRepo.findByProdutoOrderByNome(brownie)) {
				if (s.getNome() != null && s.getNome().toLowerCase().startsWith("maracuj")) {
					saborRepo.delete(s);
				}
			}
			// a foto da bandeja com chocolates passa a ser do produto novo: o Brownie usa a foto de um sabor
			produtoRepo.findById(brownie.getId()).ifPresent(b -> {
				if ("/img/produtos/brownie-variados.jpg".equals(b.getImagem())) {
					b.setImagem("/img/sabores/brigadeiro.jpg");
					produtoRepo.save(b);
				}
			});
		});

		cadastrar(produtoRepo, "Brownie de cocada de maracujá",
				"Brownie de chocolate com cobertura de cocada cremosa de maracujá.", "10.00", Categoria.BROWNIE,
				false, "/img/produtos/brownie-cocada-maracuja.jpg");

		cadastrar(produtoRepo, "Brownie com cobertura de chocolates",
				"Brownie com pedaços de chocolates e confeitos coloridos só por cima.", "10.00", Categoria.BROWNIE,
				false, "/img/produtos/brownie-variados.jpg");
	}

	private static void marcar(ConfiguracaoRepository configRepo, String chave) {
		Configuracao marcador = new Configuracao();
		marcador.setChave(chave);
		marcador.setValor("ok");
		configRepo.save(marcador);
	}

	/** Cria o produto se ainda nao existir um com esse nome; devolve o produto (novo ou ja existente). */
	private static Produto cadastrar(ProdutoRepository repo, String nome, String descricao, String preco,
			Categoria categoria, boolean permitePersonalizacao, String imagem) {

		Optional<Produto> existente = repo.findFirstByNome(nome);
		if (existente.isPresent()) {
			Produto p = existente.get();
			// uma cesta que ja existia de versoes anteriores passa a ficar sem preco no site
			if (categoria.isPrecoSobConsulta()) {
				p.setPreco(BigDecimal.ZERO);
				p.setDisponivel(true);
				repo.save(p);
			}
			return p;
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
