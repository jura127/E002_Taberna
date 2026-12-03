package com.ipartek.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "lineas_tickets")
public class LineaTicket {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "producto_fk")
	private Producto productoFK;
	
	@Column(nullable = false)
	private Integer cantidad;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "ticket_fk")
	@ToString.Exclude
	private Ticket ticketFK;
	
	// Total con IVA (PrecioConIva * cantidad)
	public BigDecimal getTotalLinea() {
		if (productoFK == null || cantidad == null || productoFK.getPrecioConIva() == null) {
			return BigDecimal.ZERO;	
		}
		return productoFK.getPrecioConIva().multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
	}

	// 1. Total sin IVA (PrecioBase * cantidad) requerido por el enunciado
	public BigDecimal getTotalSinIva() {
		if (productoFK == null || cantidad == null || productoFK.getPrecio() == null) {
			return BigDecimal.ZERO;
		}
		return productoFK.getPrecio().multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
	}

	// 2. Total de IVA de cada producto requerido por el enunciado
	public BigDecimal getTotalIva() {
		return getTotalLinea().subtract(getTotalSinIva()).setScale(2, RoundingMode.HALF_UP);
	}
	
}