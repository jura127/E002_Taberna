package com.ipartek.servicios;

import java.util.List;

import com.ipartek.modelo.Iva;

public interface IvaServicio {

	List<Iva> obtenerTodos();
	public Iva obtenerPorId(Integer id);
	public Iva insertar(Iva iva);
	public Iva modificar(Iva iva);
	public Boolean borrar(Integer id);

}