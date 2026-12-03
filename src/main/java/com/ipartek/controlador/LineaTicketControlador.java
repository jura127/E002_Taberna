package com.ipartek.controlador;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.modelo.LineaTicket;
import com.ipartek.servicios.LineaTicketServicio;

@Controller
@RequestMapping("/lineas-ticket")
public class LineaTicketControlador {

    @Autowired
    private LineaTicketServicio lineaTicketServ;

    @GetMapping
    public String listarTodas(Model model) {
        List<LineaTicket> listaLineas = lineaTicketServ.obtenerTodos();
        model.addAttribute("listaLineas", listaLineas);
        return "lineas-ticket";
    }

    @GetMapping("/por-ticket/{ticketId}")
    public String listarPorTicket(@PathVariable("ticketId") Integer ticketId, Model model) {
        List<LineaTicket> lineas = lineaTicketServ.obtenerPorTicketId(ticketId);
        model.addAttribute("listaLineas", lineas);
        model.addAttribute("ticketId", ticketId);
        return "lineas-ticket";
    }

    @GetMapping("/borrar/{id}")
    public String borrarLinea(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Boolean borrado = lineaTicketServ.borrar(id);
        if (borrado != null && borrado) {
            flash.addFlashAttribute("f_mensaje", "Línea de ticket eliminada con éxito.");
        } else {
            flash.addFlashAttribute("f_mensaje", "Error al intentar eliminar la línea de ticket.");
        }
        return "redirect:/lineas-ticket";
    }
}