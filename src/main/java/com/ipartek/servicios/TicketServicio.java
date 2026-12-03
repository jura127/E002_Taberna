package com.ipartek.servicios;

import java.util.List;
import java.util.Map;
import com.ipartek.modelo.Ticket;

public interface TicketServicio {
	Ticket guardarTicketDesdeSesion(Map<Integer, Integer> lineasSesion);
	List<Ticket> obtenerTodos();
	Ticket obtenerPorId(Integer id);
	Boolean borrar(Integer id);
}