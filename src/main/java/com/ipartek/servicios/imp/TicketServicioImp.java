package com.ipartek.servicios.imp;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ipartek.modelo.LineaTicket;
import com.ipartek.modelo.Producto;
import com.ipartek.modelo.Ticket;
import com.ipartek.repositorio.ProductoRepositorio;
import com.ipartek.repositorio.TicketRepositorio;
import com.ipartek.servicios.TicketServicio;

@Service
public class TicketServicioImp implements TicketServicio {

	@Autowired
	private TicketRepositorio ticketRepo;

	@Autowired
	private ProductoRepositorio productoRepo;

	@Override
	@Transactional
	public Ticket guardarTicketDesdeSesion(Map<Integer, Integer> lineasSesion) {
		if (lineasSesion == null || lineasSesion.isEmpty()) {
			return null;
		}

		try {
			Ticket nuevoTicket = new Ticket();
			nuevoTicket.setFecha(LocalDate.now());
			nuevoTicket.setHora(LocalTime.now().withNano(0));
			nuevoTicket.setListaLineas(new ArrayList<>());

			for (Map.Entry<Integer, Integer> entrada : lineasSesion.entrySet()) {
				Integer prodId = entrada.getKey();
				Integer cant = entrada.getValue();

				if (cant != null && cant > 0) {
					Producto prod = productoRepo.findById(prodId).orElse(null);
					if (prod != null) {
						LineaTicket linea = new LineaTicket();
						linea.setProductoFK(prod);
						linea.setCantidad(cant);
						linea.setTicketFK(nuevoTicket);
						nuevoTicket.getListaLineas().add(linea);
					}
				}
			}

			if (nuevoTicket.getListaLineas().isEmpty()) {
				return null;
			}

			return ticketRepo.save(nuevoTicket);
		} catch (Exception e) {
			System.err.println("Error al guardar ticket desde sesión: " + e.getMessage());
			return null;
		}
	}

	@Override
	public List<Ticket> obtenerTodos() {
		try {
			return ticketRepo.findAllByOrderByFechaDescHoraDesc();
		} catch (Exception e) {
			return new ArrayList<>();
		}
	}

	@Override
	public Ticket obtenerPorId(Integer id) {
		if (id == null) return null;
		try {
			return ticketRepo.findById(id).orElse(null);
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	@Transactional
	public Boolean borrar(Integer id) {
		if (id == null) return false;
		try {
			if (ticketRepo.existsById(id)) {
				ticketRepo.deleteById(id);
				return true;
			}
			return false;
		} catch (Exception e) {
			return false;
		}
	}
}