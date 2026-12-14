package ifrn.pi.loja.servicos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImagemService {
	public static final String PREFIXO_UPLOADS = "/uploads/produtos/";

	@Value("${loja.uploads.pasta}")
	private String pastaUploads;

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

	public String salvarArquivo(MultipartFile arquivo) {
		try {
			byte[] bytes = arquivo.getBytes();

			String extensao = detectarExtensao(bytes);
			if (extensao == null) {
				throw new IllegalArgumentException("Envie uma imagem JPG, PNG, WEBP ou GIF.");
			}

			Path pasta = Paths.get(pastaUploads, "produtos").toAbsolutePath().normalize();
			Files.createDirectories(pasta);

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
		}
	}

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
