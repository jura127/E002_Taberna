package com.ipartek.servicios;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ipartek.modelo.Alergeno;
import com.ipartek.modelo.Categoria;
import com.ipartek.modelo.Iva;
import com.ipartek.modelo.Producto;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

@Service
public class InicioCargarServicio {

	@Autowired
	private IvaServicio ivaServ;

	@Autowired
	private CategoriaServicio categoriaServ;

	@Autowired
	private AlergenoServicio alergenoServ;

	@Autowired
	private ProductoServicio productoServ;

	@PostConstruct
	@Transactional
	public void cargarInicio() {

		// 1. Cargar tipos de IVA si la tabla está vacía (4, 10 y 21)
		if (ivaServ.obtenerTodos() == null || ivaServ.obtenerTodos().isEmpty()) {
			ivaServ.insertar(new Iva(null, new BigDecimal("4.00")));
			ivaServ.insertar(new Iva(null, new BigDecimal("10.00")));
			ivaServ.insertar(new Iva(null, new BigDecimal("21.00")));
		}

		// 2. Cargar Categorías si la tabla está vacía
		if (categoriaServ.obtenerTodos() == null || categoriaServ.obtenerTodos().isEmpty()) {
			categoriaServ.insertar(new Categoria(null, "Bocadillos"));
			categoriaServ.insertar(new Categoria(null, "Sándwiches"));
			categoriaServ.insertar(new Categoria(null, "Tortillas"));
			categoriaServ.insertar(new Categoria(null, "Refrescos"));
			categoriaServ.insertar(new Categoria(null, "Cafés"));
			categoriaServ.insertar(new Categoria(null, "Bebidas alcohólicas"));
		}

		// 3. Cargar Alérgenos si la tabla está vacía (14 oficiales)
		if (alergenoServ.obtenerTodos() == null || alergenoServ.obtenerTodos().isEmpty()) {
			alergenoServ.insertar(new Alergeno(null, "Gluten"));
			alergenoServ.insertar(new Alergeno(null, "Crustáceos"));
			alergenoServ.insertar(new Alergeno(null, "Huevos"));
			alergenoServ.insertar(new Alergeno(null, "Pescado"));
			alergenoServ.insertar(new Alergeno(null, "Cacahuetes"));
			alergenoServ.insertar(new Alergeno(null, "Soja"));
			alergenoServ.insertar(new Alergeno(null, "Leche"));
			alergenoServ.insertar(new Alergeno(null, "Frutos secos"));
			alergenoServ.insertar(new Alergeno(null, "Apio"));
			alergenoServ.insertar(new Alergeno(null, "Mostaza"));
			alergenoServ.insertar(new Alergeno(null, "Sésamo"));
			alergenoServ.insertar(new Alergeno(null, "Sulfitos"));
			alergenoServ.insertar(new Alergeno(null, "Altramuces"));
			alergenoServ.insertar(new Alergeno(null, "Moluscos"));
		}

		// 4. Cargar Productos si la tabla está vacía
		if (productoServ.obtenerTodos() == null || productoServ.obtenerTodos().isEmpty()) {

			List<Iva> listaIvas = ivaServ.obtenerTodos();
			List<Categoria> listaCat = categoriaServ.obtenerTodos();
			List<Alergeno> listaAle = alergenoServ.obtenerTodos();

			// Mapeo de tipos de IVA (incluyendo el 4%)
			Iva iva4 = null;
			Iva iva10 = null;
			Iva iva21 = null;
			for (Iva i : listaIvas) {
				if (i.getPorcentaje().compareTo(new BigDecimal("4.00")) == 0) iva4 = i;
				if (i.getPorcentaje().compareTo(new BigDecimal("10.00")) == 0) iva10 = i;
				if (i.getPorcentaje().compareTo(new BigDecimal("21.00")) == 0) iva21 = i;
			}

			// Mapeo de Categorías
			Categoria catBocadillos = null;
			Categoria catSandwiches = null;
			Categoria catTortillas = null;
			Categoria catRefrescos = null;
			Categoria catCafes = null;
			Categoria catAlcohol = null;
			for (Categoria c : listaCat) {
				if ("Bocadillos".equalsIgnoreCase(c.getNombre())) catBocadillos = c;
				if ("Sándwiches".equalsIgnoreCase(c.getNombre())) catSandwiches = c;
				if ("Tortillas".equalsIgnoreCase(c.getNombre())) catTortillas = c;
				if ("Refrescos".equalsIgnoreCase(c.getNombre())) catRefrescos = c;
				if ("Cafés".equalsIgnoreCase(c.getNombre())) catCafes = c;
				if ("Bebidas alcohólicas".equalsIgnoreCase(c.getNombre())) catAlcohol = c;
			}

			// Mapeo de Alérgenos
			Alergeno gluten = null;
			Alergeno huevos = null;
			Alergeno pescado = null;
			Alergeno leche = null;
			Alergeno moluscos = null;
			Alergeno sulfitos = null;
			for (Alergeno a : listaAle) {
				if ("Gluten".equalsIgnoreCase(a.getNombre())) gluten = a;
				if ("Huevos".equalsIgnoreCase(a.getNombre())) huevos = a;
				if ("Pescado".equalsIgnoreCase(a.getNombre())) pescado = a;
				if ("Leche".equalsIgnoreCase(a.getNombre())) leche = a;
				if ("Moluscos".equalsIgnoreCase(a.getNombre())) moluscos = a;
				if ("Sulfitos".equalsIgnoreCase(a.getNombre())) sulfitos = a;
			}

			// --- TORTILLAS (IVA 10%) ---
			List<Alergeno> alTortillaPatata = new ArrayList<>();
			if (huevos != null) alTortillaPatata.add(huevos);
			productoServ.insertar(new Producto(null, "Pintxo Tortilla Patata", new BigDecimal("2.20"), "producto_1.jpg", catTortillas, iva10, alTortillaPatata));

			List<Alergeno> alTortillaRellena = new ArrayList<>();
			if (huevos != null) alTortillaRellena.add(huevos);
			if (leche != null) alTortillaRellena.add(leche);
			productoServ.insertar(new Producto(null, "Tortilla Rellena de Jamón y Queso", new BigDecimal("3.00"), "producto_2.jpg", catTortillas, iva10, alTortillaRellena));

			// --- BOCADILLOS (IVA 10%) ---
			List<Alergeno> alBocataLomo = new ArrayList<>();
			if (gluten != null) alBocataLomo.add(gluten);
			if (leche != null) alBocataLomo.add(leche);
			productoServ.insertar(new Producto(null, "Bocadillo de Lomo y Queso", new BigDecimal("5.50"), "producto_3.jpg", catBocadillos, iva10, alBocataLomo));

			List<Alergeno> alBocataCalamares = new ArrayList<>();
			if (gluten != null) alBocataCalamares.add(gluten);
			if (huevos != null) alBocataCalamares.add(huevos);
			if (moluscos != null) alBocataCalamares.add(moluscos);
			productoServ.insertar(new Producto(null, "Bocadillo de Calamares con Alioli", new BigDecimal("6.00"), "producto_4.jpg", catBocadillos, iva10, alBocataCalamares));

			// --- SÁNDWICHES (IVA 10%) ---
			List<Alergeno> alMixto = new ArrayList<>();
			if (gluten != null) alMixto.add(gluten);
			if (leche != null) alMixto.add(leche);
			productoServ.insertar(new Producto(null, "Sándwich Mixto", new BigDecimal("3.50"), "producto_5.jpg", catSandwiches, iva10, alMixto));

			List<Alergeno> alVegetal = new ArrayList<>();
			if (gluten != null) alVegetal.add(gluten);
			if (huevos != null) alVegetal.add(huevos);
			if (pescado != null) alVegetal.add(pescado);
			productoServ.insertar(new Producto(null, "Sándwich Vegetal con Atún", new BigDecimal("4.20"), "producto_6.jpg", catSandwiches, iva10, alVegetal));

			// --- CAFÉS (IVA 10%) ---
			List<Alergeno> alCafeLeche = new ArrayList<>();
			if (leche != null) alCafeLeche.add(leche);
			productoServ.insertar(new Producto(null, "Café con Leche", new BigDecimal("1.60"), "producto_7.jpg", catCafes, iva10, alCafeLeche));

			productoServ.insertar(new Producto(null, "Café Solo", new BigDecimal("1.40"), "producto_8.jpg", catCafes, iva10, new ArrayList<>()));

			// --- REFRESCOS (IVA 21% y 10%) ---
			productoServ.insertar(new Producto(null, "Coca-Cola 33cl", new BigDecimal("2.20"), "producto_9.jpg", catRefrescos, iva21, new ArrayList<>()));
			productoServ.insertar(new Producto(null, "Agua Mineral 50cl", new BigDecimal("1.50"), "producto_10.jpg", catRefrescos, iva10, new ArrayList<>()));

			// --- BEBIDAS ALCOHÓLICAS (IVA 21%) ---
			List<Alergeno> alCerveza = new ArrayList<>();
			if (gluten != null) alCerveza.add(gluten);
			productoServ.insertar(new Producto(null, "Caña de Cerveza", new BigDecimal("2.30"), "producto_11.jpg", catAlcohol, iva21, alCerveza));

			List<Alergeno> alVino = new ArrayList<>();
			if (sulfitos != null) alVino.add(sulfitos);
			productoServ.insertar(new Producto(null, "Copa de Vino Tinto Crianza", new BigDecimal("2.80"), "producto_12.jpg", catAlcohol, iva21, alVino));

			// --- PRODUCTOS CON IVA SUPERREDUCIDO (4%) ---
			List<Alergeno> alPan = new ArrayList<>();
			if (gluten != null) alPan.add(gluten);
			productoServ.insertar(new Producto(null, "Barra de Pan Artesano", new BigDecimal("1.10"), "producto_13.jpg", catBocadillos, iva4, alPan));

			List<Alergeno> alLecheEnv = new ArrayList<>();
			if (leche != null) alLecheEnv.add(leche);
			productoServ.insertar(new Producto(null, "Cartón de Leche Entera (1L)", new BigDecimal("1.25"), "producto_14.jpg", catCafes, iva4, alLecheEnv));
		}

	}
}