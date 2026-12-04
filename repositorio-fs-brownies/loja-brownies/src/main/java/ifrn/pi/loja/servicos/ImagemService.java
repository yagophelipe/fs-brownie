package ifrn.pi.loja.servicos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Guarda e valida as fotos enviadas pelo painel (de produtos e de sabores).
 * As fotos ficam na pasta de uploads e sao entregues em /uploads/produtos/...
 */
@Service
public class ImagemService {

	public static final String PREFIXO_UPLOADS = "/uploads/produtos/";

	@Value("${loja.uploads.pasta}")
	private String pastaUploads;

	/**
	 * Decide qual sera a foto depois do formulario. Prioridade:
	 * 1) arquivo enviado, 2) link da internet, 3) "remover foto", 4) continua a foto atual.
	 * Lanca IllegalArgumentException com uma mensagem amigavel se algo estiver errado.
	 */
	public String escolher(String atual, MultipartFile arquivo, String link, boolean remover) {
		if (arquivo != null && !arquivo.isEmpty()) {
			return salvarArquivo(arquivo);
		}
		if (link != null && !link.isBlank()) {
			return validarLink(link.trim());
		}
		if (remover) {
			return null;
		}
		return atual;
	}

	/** Grava a foto na pasta de uploads com um nome novo e devolve o endereco para guardar. */
	public String salvarArquivo(MultipartFile arquivo) {
		try {
			byte[] bytes = arquivo.getBytes();

			// confere o conteudo de verdade (nao confia no nome nem no tipo que o navegador informou)
			String extensao = detectarExtensao(bytes);
			if (extensao == null) {
				throw new IllegalArgumentException("Envie uma imagem JPG, PNG, WEBP ou GIF.");
			}

			Path pasta = Paths.get(pastaUploads, "produtos").toAbsolutePath().normalize();
			Files.createDirectories(pasta);

			// nome gerado pelo servidor: evita nomes repetidos e caminhos maliciosos
			String nome = UUID.randomUUID() + "." + extensao;
			Files.write(pasta.resolve(nome), bytes);

			return PREFIXO_UPLOADS + nome;

		} catch (IOException e) {
			throw new IllegalArgumentException("Não foi possível salvar a imagem. Tente de novo.");
		}
	}

	public String validarLink(String link) {
		String minusculo = link.toLowerCase();

		if (!minusculo.startsWith("http://") && !minusculo.startsWith("https://")) {
			throw new IllegalArgumentException("O link da imagem precisa começar com http:// ou https://");
		}
		if (link.length() > 255) {
			throw new IllegalArgumentException(
					"O link da imagem é muito longo (máximo de 255 caracteres). Use o link direto da imagem.");
		}
		return link;
	}

	/** So apaga arquivos que foram enviados pelo painel (/uploads/produtos/...), nunca as fotos do projeto. */
	public void apagarArquivoEnviado(String caminho) {
		if (caminho == null || !caminho.startsWith(PREFIXO_UPLOADS)) {
			return;
		}
		try {
			Path pasta = Paths.get(pastaUploads, "produtos").toAbsolutePath().normalize();
			Path arquivo = pasta.resolve(Paths.get(caminho).getFileName().toString()).normalize();
			if (arquivo.startsWith(pasta)) {
				Files.deleteIfExists(arquivo);
			}
		} catch (IOException e) {
			// nao e grave: o arquivo so continua na pasta
		}
	}

	// reconhece o tipo pelos primeiros bytes do arquivo
	static String detectarExtensao(byte[] b) {
		if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
			return "jpg";
		}
		if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
			return "png";
		}
		if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
			return "gif";
		}
		if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F' && b[8] == 'W'
				&& b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
			return "webp";
		}
		return null;
	}

}
