package com.ipartek.repositorio;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ipartek.modelo.Producto;

@Repository
public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

	// Metodo directo para cargar la familia seleccionada en el TPV
	List<Producto> findByCategoriaFK_Id(Integer categoriaId);;
	
	@Query("SELECT p FROM Producto p WHERE "
			+ "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND "
			+ "(:categoriaId IS NULL OR p.categoriaFK.id = :categoriaId) AND "
			+ "(:precioMin IS NULL OR p.precio >= :precioMin) AND "
			+ "(:precioMax IS NULL OR p.precio <= :precioMax)")
	List<Producto> filtrar(
			@Param("nombre") String nombre,
			@Param("categoriaId") Integer categoriaId,
			@Param("precioMin") BigDecimal precioMin,
			@Param("precioMax") BigDecimal precioMax);

}