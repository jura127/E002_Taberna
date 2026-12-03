package com.ipartek.controlador;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.modelo.Categoria;
import com.ipartek.modelo.Producto;
import com.ipartek.modelo.Ticket;
import com.ipartek.servicios.CategoriaServicio;
import com.ipartek.servicios.ProductoServicio;
import com.ipartek.servicios.TicketServicio;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/tpv")
public class TpvControlador {

    private static final String CLAVE_SESION_TICKET = "ticketSesion";

    @Autowired
    private ProductoServicio productoServ;

    @Autowired
    private CategoriaServicio categoriaServ;

    @Autowired
    private TicketServicio ticketServ;

    public static class LineaVisualDto {
        private Producto producto;
        private Integer cantidad;
        private BigDecimal precioConIva;
        private BigDecimal totalLinea;

        public LineaVisualDto(Producto producto, Integer cantidad, BigDecimal precioConIva, BigDecimal totalLinea) {
            this.producto = producto;
            this.cantidad = cantidad;
            this.precioConIva = precioConIva;
            this.totalLinea = totalLinea;
        }

        public Producto getProducto() { return producto; }
        public Integer getCantidad() { return cantidad; }
        public BigDecimal getPrecioConIva() { return precioConIva; }
        public BigDecimal getTotalLinea() { return totalLinea; }
    }

    public static class DesgloseIvaItem {
        private BigDecimal porcentajeIva;
        private BigDecimal baseImponibleTotal;

        public DesgloseIvaItem(BigDecimal porcentajeIva, BigDecimal baseImponibleTotal) {
            this.porcentajeIva = porcentajeIva;
            this.baseImponibleTotal = baseImponibleTotal;
        }

        public BigDecimal getPorcentajeIva() { return porcentajeIva; }
        public BigDecimal getBaseImponibleTotal() { return baseImponibleTotal; }
    }

    @GetMapping
    public String verTpv(
            @RequestParam(name = "categoriaId", required = false) Integer categoriaId,
            HttpSession session, 
            Model model) {

        model.addAttribute("seccion", "TPV");

        List<Categoria> listaCategorias = categoriaServ.obtenerTodos();
        if (listaCategorias == null) {
            listaCategorias = new ArrayList<>();
        }
        model.addAttribute("listaCategorias", listaCategorias);

        if (categoriaId == null && !listaCategorias.isEmpty()) {
            categoriaId = listaCategorias.get(0).getId();
        }
        model.addAttribute("categoriaSeleccionadaId", categoriaId);

        // Usamos el método optimizado por categoría
        List<Producto> productosCategoriaActiva = (categoriaId != null) 
                ? productoServ.obtenerPorCategoria(categoriaId) 
                : new ArrayList<>();
        model.addAttribute("productosCategoriaActiva", productosCategoriaActiva);

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> ticketSesion = (Map<Integer, Integer>) session.getAttribute(CLAVE_SESION_TICKET);
        if (ticketSesion == null) {
            ticketSesion = new HashMap<>();
            session.setAttribute(CLAVE_SESION_TICKET, ticketSesion);
        }

        List<LineaVisualDto> lineasVisuales = new ArrayList<>();
        BigDecimal totalGeneralTicket = BigDecimal.ZERO;
        Map<BigDecimal, BigDecimal> desgloseIvasMap = new HashMap<>();

        for (Map.Entry<Integer, Integer> entrada : ticketSesion.entrySet()) {
            if (entrada.getKey() == null || entrada.getValue() == null || entrada.getValue() <= 0) {
                continue;
            }

            Producto prod = productoServ.obtenerPorId(entrada.getKey());
            if (prod == null || prod.getId() == null) {
                continue;
            }

            int cant = entrada.getValue();
            BigDecimal precioConIva = prod.getPrecioConIva() != null ? prod.getPrecioConIva() : BigDecimal.ZERO;
            BigDecimal precioBase = prod.getPrecio() != null ? prod.getPrecio() : BigDecimal.ZERO;

            BigDecimal totalLinea = precioConIva.multiply(BigDecimal.valueOf(cant));
            totalGeneralTicket = totalGeneralTicket.add(totalLinea);

            lineasVisuales.add(new LineaVisualDto(prod, cant, precioConIva, totalLinea));

            BigDecimal pctIva = BigDecimal.ZERO;
            if (prod.getIvaFK() != null && prod.getIvaFK().getPorcentaje() != null) {
                pctIva = prod.getIvaFK().getPorcentaje();
            }

            BigDecimal baseSinIvaLinea = precioBase.multiply(BigDecimal.valueOf(cant));
            desgloseIvasMap.put(pctIva, desgloseIvasMap.getOrDefault(pctIva, BigDecimal.ZERO).add(baseSinIvaLinea));
        }

        List<DesgloseIvaItem> listaDesgloses = new ArrayList<>();
        for (Map.Entry<BigDecimal, BigDecimal> entry : desgloseIvasMap.entrySet()) {
            listaDesgloses.add(new DesgloseIvaItem(entry.getKey(), entry.getValue()));
        }

        model.addAttribute("lineasTicket", lineasVisuales);
        model.addAttribute("totalTicket", totalGeneralTicket);
        model.addAttribute("listaDesgloses", listaDesgloses);

        return "tpv";
    }

    @PostMapping("/agregar")
    public String agregarProducto(
            @RequestParam("productoId") Integer productoId,
            @RequestParam(name = "cantidad", defaultValue = "1") Integer cantidad,
            @RequestParam(name = "categoriaId", required = false) Integer categoriaId,
            HttpSession session) {

        if (productoId != null && cantidad != null && cantidad > 0) {
            @SuppressWarnings("unchecked")
            Map<Integer, Integer> ticketSesion = (Map<Integer, Integer>) session.getAttribute(CLAVE_SESION_TICKET);
            if (ticketSesion == null) {
                ticketSesion = new HashMap<>();
            }
            ticketSesion.put(productoId, ticketSesion.getOrDefault(productoId, 0) + cantidad);
            session.setAttribute(CLAVE_SESION_TICKET, ticketSesion);
        }

        if (categoriaId != null) {
            return "redirect:/tpv?categoriaId=" + categoriaId;
        }
        return "redirect:/tpv";
    }

    @GetMapping("/eliminar/{productoId}")
    public String eliminarLinea(
            @PathVariable("productoId") Integer productoId,
            @RequestParam(name = "categoriaId", required = false) Integer categoriaId,
            HttpSession session) {

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> ticketSesion = (Map<Integer, Integer>) session.getAttribute(CLAVE_SESION_TICKET);
        if (ticketSesion != null) {
            ticketSesion.remove(productoId);
            session.setAttribute(CLAVE_SESION_TICKET, ticketSesion);
        }

        if (categoriaId != null) {
            return "redirect:/tpv?categoriaId=" + categoriaId;
        }
        return "redirect:/tpv";
    }

    @GetMapping("/cancelar")
    public String cancelarTicket(
            @RequestParam(name = "categoriaId", required = false) Integer categoriaId,
            HttpSession session) {

        session.removeAttribute(CLAVE_SESION_TICKET);

        if (categoriaId != null) {
            return "redirect:/tpv?categoriaId=" + categoriaId;
        }
        return "redirect:/tpv";
    }

    @PostMapping("/guardar")
    public String guardarTicket(
            @RequestParam(name = "categoriaId", required = false) Integer categoriaId,
            HttpSession session, 
            RedirectAttributes flash) {

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> ticketSesion = (Map<Integer, Integer>) session.getAttribute(CLAVE_SESION_TICKET);

        if (ticketSesion == null || ticketSesion.isEmpty()) {
            flash.addFlashAttribute("f_mensaje", "El ticket está vacío.");
            return (categoriaId != null) ? "redirect:/tpv?categoriaId=" + categoriaId : "redirect:/tpv";
        }

        Ticket ticketGuardado = ticketServ.guardarTicketDesdeSesion(ticketSesion);
        if (ticketGuardado != null) {
            session.removeAttribute(CLAVE_SESION_TICKET);
            flash.addFlashAttribute("f_mensaje", "Ticket #" + ticketGuardado.getId() + " registrado y cobrado con éxito.");
        } else {
            flash.addFlashAttribute("f_mensaje", "Error al registrar el ticket en el sistema.");
        }

        return (categoriaId != null) ? "redirect:/tpv?categoriaId=" + categoriaId : "redirect:/tpv";
    }
}