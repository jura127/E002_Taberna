package com.ipartek.controlador;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.modelo.Ticket;
import com.ipartek.servicios.TicketServicio;

@Controller
@RequestMapping("/historico")
public class HistoricoControlador {

	@Autowired
	private TicketServicio ticketServ;

	@GetMapping
	public String verHistorico(Model model) {
		List<Ticket> listaTickets = ticketServ.obtenerTodos();
		model.addAttribute("listaTickets", listaTickets);
		
		// Esta línea activa la pestaña correcta en la plantilla del menú:
		model.addAttribute("seccion", "Histórico de ventas");
		
		return "historico";
	}

	@GetMapping("/borrar/{id}")
	public String borrar(@PathVariable("id") Integer id, RedirectAttributes flash) {
		Boolean borrado = ticketServ.borrar(id);
		if (borrado != null && borrado) {
			flash.addFlashAttribute("f_mensaje", "Ticket #" + id + " eliminado con éxito.");
		} else {
			flash.addFlashAttribute("f_mensaje", "No se pudo eliminar el ticket.");
		}
		return "redirect:/historico";
	}
}