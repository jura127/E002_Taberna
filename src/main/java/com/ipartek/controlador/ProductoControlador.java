package com.ipartek.controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.modelo.Alergeno;
import com.ipartek.modelo.Categoria;
import com.ipartek.modelo.Iva;
import com.ipartek.modelo.Producto;
import com.ipartek.servicios.AlergenoServicio;
import com.ipartek.servicios.CategoriaServicio;
import com.ipartek.servicios.IvaServicio;
import com.ipartek.servicios.ProductoServicio;

@Controller
@RequestMapping("/productos")
public class ProductoControlador {

    private static final String UPLOAD_DIR_SRC = "src/main/resources/static/img";
    private static final String UPLOAD_DIR_TARGET = "target/classes/static/img";

    @Autowired
    private ProductoServicio productoServ;

    @Autowired
    private CategoriaServicio categoriaServ;

    @Autowired
    private IvaServicio ivaServ;

    @Autowired
    private AlergenoServicio alergenoServ;

    @ModelAttribute("listaCategorias")
    public List<Categoria> cargarCategorias() {
        return categoriaServ.obtenerTodos();
    }

    @ModelAttribute("listaIvas")
    public List<Iva> cargarIvas() {
        return ivaServ.obtenerTodos();
    }

    @ModelAttribute("listaAlergenos")
    public List<Alergeno> cargarAlergenos() {
        return alergenoServ.obtenerTodos();
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            Model model) {

        if (!model.containsAttribute("producto")) {
            model.addAttribute("producto", new Producto());
        }

        model.addAttribute("listaProductos", productoServ.filtrar(nombre, categoriaId, precioMin, precioMax));
        model.addAttribute("filtroNombre", nombre);
        model.addAttribute("filtroCategoriaId", categoriaId);
        model.addAttribute("filtroPrecioMin", precioMin);
        model.addAttribute("filtroPrecioMax", precioMax);

        return "home";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Producto producto,
            @RequestParam("ficheroFoto") MultipartFile ficheroFoto,
            RedirectAttributes flash) {

        // 1. Guardar primero el producto para asegurar su ID en la BD
        Producto productoGuardado;
        if (producto.getId() == null) {
            productoGuardado = productoServ.insertar(producto);
        } else {
            productoGuardado = productoServ.modificar(producto);
        }

        if (productoGuardado == null) {
            flash.addFlashAttribute("f_mensaje", "Error al guardar el producto.");
            return "redirect:/productos";
        }

        // 2. Procesar la imagen vinculándola directamente al ID del producto
        if (ficheroFoto != null && !ficheroFoto.isEmpty()) {
            try {
                String extension = ".jpg";
                String nombreOriginal = ficheroFoto.getOriginalFilename();
                if (nombreOriginal != null && nombreOriginal.contains(".")) {
                    extension = nombreOriginal.substring(nombreOriginal.lastIndexOf(".")).toLowerCase();
                }

                // Generar nombre por ID: producto_1.jpg, producto_2.png
                String nombreFicheroId = "producto_" + productoGuardado.getId() + extension;

                Path pathSrc = Paths.get(UPLOAD_DIR_SRC).resolve(nombreFicheroId).toAbsolutePath().normalize();
                Path pathTarget = Paths.get(UPLOAD_DIR_TARGET).resolve(nombreFicheroId).toAbsolutePath().normalize();

                if (pathSrc.getParent() != null && !Files.exists(pathSrc.getParent())) {
                    Files.createDirectories(pathSrc.getParent());
                }
                if (pathTarget.getParent() != null && !Files.exists(pathTarget.getParent())) {
                    Files.createDirectories(pathTarget.getParent());
                }

                Files.copy(ficheroFoto.getInputStream(), pathSrc, StandardCopyOption.REPLACE_EXISTING);
                Files.copy(ficheroFoto.getInputStream(), pathTarget, StandardCopyOption.REPLACE_EXISTING);

                productoGuardado.setFoto(nombreFicheroId);
                productoServ.modificar(productoGuardado);

            } catch (IOException e) {
                flash.addFlashAttribute("f_mensaje", "Error al guardar la foto en disco: " + e.getMessage());
                return "redirect:/productos";
            }
        }

        flash.addFlashAttribute("f_mensaje", "Producto guardado con éxito (#" + productoGuardado.getId() + ")");
        return "redirect:/productos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoServ.obtenerPorId(id));
        model.addAttribute("listaProductos", productoServ.obtenerTodos());
        return "home";
    }

    @GetMapping("/borrar/{id}")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes flash) {
        Producto prod = productoServ.obtenerPorId(id);

        if (prod != null && prod.getId() != null) {
            String fotoABorrar = prod.getFoto();
            Boolean borrado = productoServ.borrar(id);

            if (borrado != null && borrado) {
                borrarFicheroImagen(fotoABorrar);
                flash.addFlashAttribute("f_mensaje", "Producto y su imagen eliminados con éxito.");
            } else {
                flash.addFlashAttribute("f_mensaje", "No se pudo eliminar el producto.");
            }
        } else {
            flash.addFlashAttribute("f_mensaje", "El producto no existe.");
        }

        return "redirect:/productos";
    }

    @PostMapping("/borrar-multiple")
    public String borrarMultiple(
            @RequestParam(required = false) Integer[] idsSeleccionados,
            RedirectAttributes flash) {

        if (idsSeleccionados == null || idsSeleccionados.length == 0) {
            flash.addFlashAttribute("f_mensaje", "⚠️ No has seleccionado ningún producto para eliminar.");
            return "redirect:/productos";
        }

        int eliminados = 0;
        for (Integer id : idsSeleccionados) {
            if (id != null) {
                Producto prod = productoServ.obtenerPorId(id);
                if (prod != null && prod.getId() != null) {
                    String foto = prod.getFoto();
                    Boolean borrado = productoServ.borrar(id);
                    if (borrado != null && borrado) {
                        borrarFicheroImagen(foto);
                        eliminados++;
                    }
                }
            }
        }

        flash.addFlashAttribute("f_mensaje", (eliminados > 0)
                ? "Se han eliminado " + eliminados + " productos y sus imágenes asociadas."
                : "No se pudo eliminar ningún producto.");

        return "redirect:/productos";
    }

    // Método auxiliar para eliminar físicamente el fichero de imagen del disco
    private void borrarFicheroImagen(String nombreFoto) {
        if (nombreFoto != null && !nombreFoto.trim().isEmpty()) {
            try {
                Path rutaSrc = Paths.get(UPLOAD_DIR_SRC).resolve(nombreFoto).toAbsolutePath().normalize();
                Path rutaTarget = Paths.get(UPLOAD_DIR_TARGET).resolve(nombreFoto).toAbsolutePath().normalize();

                Files.deleteIfExists(rutaSrc);
                Files.deleteIfExists(rutaTarget);
            } catch (IOException e) {
                System.err.println("No se pudo eliminar el fichero de imagen: " + nombreFoto + " - " + e.getMessage());
            }
        }
    }
}