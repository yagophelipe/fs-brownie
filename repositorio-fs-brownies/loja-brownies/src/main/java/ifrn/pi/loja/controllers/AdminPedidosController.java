package ifrn.pi.loja.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import ifrn.pi.loja.models.Pedido;
import ifrn.pi.loja.models.StatusPedido;
import ifrn.pi.loja.repositories.ItemPedidoRepository;
import ifrn.pi.loja.repositories.PedidoRepository;

/**
 * Painel da loja: acompanhamento dos pedidos.
 */
@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidosController {

	@Autowired
	private PedidoRepository pedidoRepo;

	@Autowired
	private ItemPedidoRepository itemRepo;

	@GetMapping
	public ModelAndView listar() {

		ModelAndView mv = new ModelAndView("admin/pedidos/lista");
		mv.addObject("pedidos", pedidoRepo.findAllByOrderByDataHoraDesc());
		return mv;

	}

	@GetMapping("/{id}")
	public ModelAndView detalhar(@PathVariable Long id) {

		Optional<Pedido> opt = pedidoRepo.findById(id);

		if (opt.isEmpty()) {
			return new ModelAndView("redirect:/admin/pedidos");
		}

		Pedido pedido = opt.get();

		ModelAndView mv = new ModelAndView("admin/pedidos/detalhes");
		mv.addObject("pedido", pedido);
		mv.addObject("itens", itemRepo.findByPedido(pedido));
		mv.addObject("todosStatus", StatusPedido.values());
		return mv;

	}

	@PostMapping("/{id}/status")
	public String alterarStatus(@PathVariable Long id, @RequestParam StatusPedido status) {

		Optional<Pedido> opt = pedidoRepo.findById(id);

		if (opt.isPresent()) {
			Pedido pedido = opt.get();
			pedido.setStatus(status);
			pedidoRepo.save(pedido);
		}

		return "redirect:/admin/pedidos/" + id;
	}

}
