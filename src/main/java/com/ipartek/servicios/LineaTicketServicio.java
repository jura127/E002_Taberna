package com.ipartek.servicios;

import java.util.List;

import com.ipartek.modelo.LineaTicket;

public interface LineaTicketServicio {

	List<LineaTicket> obtenerTodos();
	public LineaTicket obtenerPorId(Integer id);
	public LineaTicket insertar(LineaTicket lineaTicket);
	public LineaTicket modificar(LineaTicket lineaTicket);
	public Boolean borrar(Integer id);
	List<LineaTicket> obtenerPorTicketId(Integer ticketId);

}