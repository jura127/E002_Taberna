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

import com.ipartek.modelo.Alergeno;
import com.ipartek.servicios.AlergenoServicio;

@Controller
@RequestMapping("/alergenos")
public class AlergenoControlador {

    @Autowired
    private AlergenoServicio alergenoServ;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("alergeno")) {
            model.addAttribute("alergeno", new Alergeno());
        }
        model.addAttribute("listaAlergenos", alergenoServ.obtenerTodos());
        return "alergenos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("alergeno") Alergeno alergeno, RedirectAttributes flash) {
        if (alergeno.getId() == null) {
            Alergeno insertado = alergenoServ.insertar(alergeno);
            if (insertado != null) {
                flash.addFlashAttribute("f_mensaje", "Alérgeno registrado con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al registrar el alérgeno (comprueba que no esté duplicado).");
            }
        } else {
            Alergeno modificado = alergenoServ.modificar(alergeno);
            if (modificado != null) {
                flash.addFlashAttribute("f_mensaje", "Alérgeno modificado con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al actualizar el alérgeno.");
            }
        }
        return "redirect:/alergenos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable("id") Integer id, Model model) {
        Alergeno item = alergenoServ.obtenerPorId(id);
        model.addAttribute("alergeno", item);
        model.addAttribute("listaAlergenos", alergenoServ.obtenerTodos());
        return "alergenos";
    }

    @GetMapping("/borrar/{id}")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Boolean borrado = alergenoServ.borrar(id);
        if (borrado != null && borrado) {
            flash.addFlashAttribute("f_mensaje", "Alérgeno eliminado con éxito.");
        } else {
            flash.addFlashAttribute("f_mensaje", "No se pudo eliminar el alérgeno.");
        }
        return "redirect:/alergenos";
    }
}