package com.ipartek.servicios;

import java.util.List;

import com.ipartek.modelo.Categoria;

public interface CategoriaServicio {

	List<Categoria> obtenerTodos();
	public Categoria obtenerPorId(Integer id);
	public Categoria insertar(Categoria cat);
	public Categoria modificar(Categoria cat);
	public Boolean borrar(Integer id);

}