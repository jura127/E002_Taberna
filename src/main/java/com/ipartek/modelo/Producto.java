package com.ipartek.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "productos")
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(length = 120, nullable = false)
	private String nombre;
	
	@Column(precision = 8, scale = 2, nullable = false)
	private BigDecimal precio;
	
	@Column(length = 255, nullable = true)
	private String foto;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "categoria_fk", nullable = false)
	private Categoria categoriaFK;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "iva_fk", nullable = false)
	private Iva ivaFK;
	
	@ManyToMany
	@JoinTable(
		name = "productos_alergenos",
		joinColumns = @JoinColumn(name = "producto_id"),
		inverseJoinColumns = @JoinColumn(name = "alergeno_id")
	)
	private List<Alergeno> listaAlergenos = new ArrayList<>();
	
	public BigDecimal getPrecioConIva() { 
		if (precio == null) {
			return BigDecimal.ZERO;
		}
		if (ivaFK == null || ivaFK.getPorcentaje() == null) {
			return precio;
		}
		BigDecimal cien = new BigDecimal("100");
		BigDecimal factorIva = BigDecimal.ONE.add(ivaFK.getPorcentaje().divide(cien, 4, RoundingMode.HALF_UP));
		return precio.multiply(factorIva).setScale(2, RoundingMode.HALF_UP);
	}
	
}