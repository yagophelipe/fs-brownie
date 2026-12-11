package ifrn.pi.loja.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Liga os metodos @Async (usado para enviar o WhatsApp sem fazer o cliente esperar). */
@Configuration
@EnableAsync
public class AsyncConfig {

}
