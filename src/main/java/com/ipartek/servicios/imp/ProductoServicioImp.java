package com.ipartek.servicios.imp;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ipartek.modelo.Producto;
import com.ipartek.repositorio.LineaTicketRepositorio;
import com.ipartek.repositorio.ProductoRepositorio;
import com.ipartek.servicios.ProductoServicio;

@Service
public class ProductoServicioImp implements ProductoServicio {

	@Autowired
	private ProductoRepositorio productoRepo;

	@Autowired
	private LineaTicketRepositorio lineaTicketRepo;

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<Producto> obtenerTodos() {
		try {
			return productoRepo.findAll();
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Producto obtenerPorId(Integer id) {
		try {
			return productoRepo.findById(id).orElse(new Producto());
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Producto insertar(Producto prod) {
		try {
			if (prod != null && prod.getId() == null) {
				return productoRepo.save(prod);
			} else {
				return null;
			}
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Producto modificar(Producto prod) {
		try {
			if (prod != null && prod.getId() != null && productoRepo.existsById(prod.getId())) {
				return productoRepo.save(prod);
			} else {
				return null;
			}
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	@Transactional
	public Boolean borrar(Integer id) {
		try {
			if (id == null) {
				return false;
			}
			
			// Limpiamos rastro en tickets para forzar el borrado sin bloqueos de integridad
			entityManager.createNativeQuery("DELETE FROM lineas_tickets WHERE producto_fk = ?")
			             .setParameter(1, id)
			             .executeUpdate();

			if (productoRepo.existsById(id)) {
				productoRepo.deleteById(id);
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	@Transactional
	public Boolean borrarMulitple(Integer[] ids) {
		try {
			if (ids == null || ids.length == 0) {
				System.out.println("--> [DEBUG] El array de IDs llegó nulo o vacío desde la vista.");
				return false;
			}
			
			System.out.println("--> [DEBUG] Intentando borrar " + ids.length + " productos en lote.");
			boolean alMenosUnoBorrado = false;
			
			for (Integer elem : ids) {
				if (elem != null) {
					try {
						// 1. Limpiamos cualquier rastro en los tickets para este ID
						entityManager.createNativeQuery("DELETE FROM lineas_tickets WHERE producto_fk = ?")
						             .setParameter(1, elem)
						             .executeUpdate();

						// 2. Borramos el producto si existe
						if (productoRepo.existsById(elem)) {
							productoRepo.deleteById(elem);
							System.out.println("--> [DEBUG] Producto ID " + elem + " -> Borrado múltiple con éxito.");
							alMenosUnoBorrado = true;
						}
					} catch (Exception itemEx) {
						System.err.println("--> [ERROR] No se pudo borrar el producto ID " + elem + ": " + itemEx.getMessage());
					}
				}
			}
			
			return alMenosUnoBorrado;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public List<Producto> filtrar(String nombre, Integer categoriaId, BigDecimal precioMin, BigDecimal precioMax) {
		try {
			return productoRepo.findAll();
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public List<Producto> obtenerPorCategoria(Integer categoriaId) {
		try {
			return productoRepo.findByCategoriaFK_Id(categoriaId);
		} catch (Exception e) {
			return null;
		}
	}
}