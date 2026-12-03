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
@RequestMapping("/tickets")
public class TicketControlador {

    @Autowired
    private TicketServicio ticketServ;

    @GetMapping
    public String listarTickets(Model model) {
        List<Ticket> listaTickets = ticketServ.obtenerTodos();
        model.addAttribute("listaTickets", listaTickets);
        model.addAttribute("seccion", "Histórico de ventas");
        return "historico";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalleTicket(@PathVariable("id") Integer id, Model model, RedirectAttributes flash) {
        Ticket ticket = ticketServ.obtenerPorId(id);
        if (ticket == null) {
            flash.addFlashAttribute("f_mensaje", "El ticket solicitado no existe.");
            return "redirect:/tickets";
        }
        model.addAttribute("ticket", ticket);
        return "detalle-ticket";
    }

    @GetMapping("/borrar/{id}")
    public String borrarTicket(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Boolean borrado = ticketServ.borrar(id);
        if (borrado != null && borrado) {
            flash.addFlashAttribute("f_mensaje", "Ticket #" + id + " eliminado con éxito.");
        } else {
            flash.addFlashAttribute("f_mensaje", "Error al intentar eliminar el ticket.");
        }
        return "redirect:/tickets";
    }
}