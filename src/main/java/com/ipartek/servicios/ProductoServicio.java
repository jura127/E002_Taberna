package com.ipartek.servicios;

import java.math.BigDecimal;
import java.util.List;

import com.ipartek.modelo.Producto;

public interface ProductoServicio {

	List<Producto> obtenerTodos();
	public Producto obtenerPorId(Integer id); 
	public Producto insertar(Producto prod);
	public Producto modificar(Producto prod);
	public Boolean borrar(Integer id);
	public Boolean borrarMulitple(Integer[] ids);
	List<Producto> filtrar(String nombre, Integer categoriaId, BigDecimal precioMin, BigDecimal precioMax);
	List<Producto> obtenerPorCategoria(Integer categoriaId);

}