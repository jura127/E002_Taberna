package com.ipartek.servicios.imp;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ipartek.modelo.Alergeno;
import com.ipartek.repositorio.AlergenoRepositorio;
import com.ipartek.servicios.AlergenoServicio;

@Service
public class AlergenoServicioImp implements AlergenoServicio {

	@Autowired
	private AlergenoRepositorio alergenoRepo;

	@Override
	public List<Alergeno> obtenerTodos() {
		try {
			return alergenoRepo.findAll();
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Alergeno obtenerPorId(Integer id) {
		try {
			return alergenoRepo.findById(id).orElse(new Alergeno());
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Alergeno insertar(Alergeno aler) {
		try {
			if (aler != null && aler.getId() == null) {
				return alergenoRepo.save(aler);
			} else {
				return null;
			}
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public Alergeno modificar(Alergeno aler) {
		try {
			if (aler != null && aler.getId() != null && alergenoRepo.existsById(aler.getId())) {
				return alergenoRepo.save(aler);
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
			if (alergenoRepo.existsById(id)) {
				alergenoRepo.deleteById(id);
				return true;
			} else {
				return false;
			}
		} catch (Exception e) {
			return false;
		}
	}
}