package com.ipartek.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.modelo.Iva;
import com.ipartek.servicios.IvaServicio;

@Controller
@RequestMapping("/ivas")
public class IvaControlador {

    @Autowired
    private IvaServicio ivaServ;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("iva")) {
            model.addAttribute("iva", new Iva());
        }
        model.addAttribute("listaIvas", ivaServ.obtenerTodos());
        return "ivas";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("iva") Iva iva, RedirectAttributes flash) {
        if (iva.getId() == null) {
            Iva insertado = ivaServ.insertar(iva);
            if (insertado != null) {
                flash.addFlashAttribute("f_mensaje", "Tipo de IVA añadido con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al guardar el tipo de IVA.");
            }
        } else {
            Iva modificado = ivaServ.modificar(iva);
            if (modificado != null) {
                flash.addFlashAttribute("f_mensaje", "Tipo de IVA actualizado.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al actualizar el tipo de IVA.");
            }
        }
        return "redirect:/ivas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable("id") Integer id, Model model) {
        Iva item = ivaServ.obtenerPorId(id);
        model.addAttribute("iva", item);
        model.addAttribute("listaIvas", ivaServ.obtenerTodos());
        return "ivas";
    }

    @GetMapping("/borrar/{id}")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Boolean borrado = ivaServ.borrar(id);
        if (borrado != null && borrado) {
            flash.addFlashAttribute("f_mensaje", "IVA eliminado correctamente.");
        } else {
            flash.addFlashAttribute("f_mensaje", "No se puede eliminar el IVA porque hay productos que lo están usando.");
        }
        return "redirect:/ivas";
    }
}