package ifrn.pi.loja.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * As fotos enviadas pelo painel ficam numa pasta FORA do projeto compilado (por padrao ./uploads)
 * e sao entregues ao navegador no endereco /uploads/...
 */
@Configuration
public class UploadConfig implements WebMvcConfigurer {

	@Value("${loja.uploads.pasta}")
	private String pastaUploads;

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		Path pasta = Paths.get(pastaUploads).toAbsolutePath().normalize();

		try {
			Files.createDirectories(pasta);
		} catch (IOException e) {
			throw new IllegalStateException("Não foi possível criar a pasta de uploads: " + pasta, e);
		}

		registry.addResourceHandler("/uploads/**").addResourceLocations(pasta.toUri().toString());
	}

}
