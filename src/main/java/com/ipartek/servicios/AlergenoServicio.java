package com.ipartek.servicios;

import java.util.List;

import com.ipartek.modelo.Alergeno;

public interface AlergenoServicio {

	List<Alergeno> obtenerTodos();
	public Alergeno obtenerPorId(Integer id);
	public Alergeno insertar(Alergeno aler);
	public Alergeno modificar(Alergeno aler);
	public Boolean borrar(Integer id);

}