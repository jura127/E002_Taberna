package com.ipartek.servicios.imp;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ipartek.modelo.Iva;
import com.ipartek.repositorio.IvaRepositorio;
import com.ipartek.servicios.IvaServicio;

@Service
public class IvaServicioImp implements IvaServicio {

	@Autowired
	private IvaRepositorio ivaRepo;

	@Override
	public List<Iva> obtenerTodos() {
		try {
			return ivaRepo.findAll();
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Iva obtenerPorId(Integer id) {
		try {
			return ivaRepo.findById(id).orElse(new Iva());
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Iva insertar(Iva iva) {
		try {
			if (iva != null && iva.getId() == null) {
				return ivaRepo.save(iva);
			} else {
				return null;
			}
		} catch (Exception e) {
			return null;
		}
	} 

	@Override
	public Iva modificar(Iva iva) {
		try {
			if (iva != null && iva.getId() != null && ivaRepo.existsById(iva.getId())) {
				return ivaRepo.save(iva);
			} else {
				return null;
			}
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Boolean borrar(Integer id) {
		try {
			if (ivaRepo.existsById(id)) {
				ivaRepo.deleteById(id);
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
	}
}