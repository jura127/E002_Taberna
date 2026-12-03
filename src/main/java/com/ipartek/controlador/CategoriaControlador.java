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

import com.ipartek.modelo.Categoria;
import com.ipartek.servicios.CategoriaServicio;

@Controller
@RequestMapping("/categorias")
public class CategoriaControlador {

    @Autowired
    private CategoriaServicio categoriaServ;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("categoria")) {
            model.addAttribute("categoria", new Categoria());
        }
        model.addAttribute("listaCategorias", categoriaServ.obtenerTodos());
        return "categorias";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("categoria") Categoria categoria, RedirectAttributes flash) {
        if (categoria.getId() == null) {
            Categoria insertada = categoriaServ.insertar(categoria);
            if (insertada != null) {
                flash.addFlashAttribute("f_mensaje", "Categoría creada con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al crear la categoría (comprueba que no esté duplicada).");
            }
        } else {
            Categoria modificada = categoriaServ.modificar(categoria);
            if (modificada != null) {
                flash.addFlashAttribute("f_mensaje", "Categoría modificada con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "Error al modificar la categoría.");
            }
        }
        return "redirect:/categorias";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable("id") Integer id, Model model) {
        Categoria cat = categoriaServ.obtenerPorId(id);
        model.addAttribute("categoria", cat);
        model.addAttribute("listaCategorias", categoriaServ.obtenerTodos());
        return "categorias";
    }

    @GetMapping("/borrar/{id}")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Boolean borrado = categoriaServ.borrar(id);
        if (borrado != null && borrado) {
            flash.addFlashAttribute("f_mensaje", "Categoría eliminada con éxito.");
        } else {
            flash.addFlashAttribute("f_mensaje", "No se puede eliminar la categoría porque tiene productos asignados.");
        }
        return "redirect:/categorias";
    }
}