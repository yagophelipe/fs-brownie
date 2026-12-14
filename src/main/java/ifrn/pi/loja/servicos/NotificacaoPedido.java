package ifrn.pi.loja.servicos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import ifrn.pi.loja.repositories.PedidoRepository;

@Component
public class NotificacaoPedido {
	@Autowired
	private PedidoRepository pedidoRepo;

	@Autowired
	private WhatsAppService whatsApp;

	@Async
	@TransactionalEventListener(fallbackExecution = true)
	public void aoReceberPedido(PedidoRecebido evento) {
		pedidoRepo.findById(evento.pedidoId()).ifPresent(whatsApp::avisarPedidoRecebido);
	}

}
